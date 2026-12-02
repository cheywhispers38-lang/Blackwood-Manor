package com.example.data

import com.example.data.local.ChapterProgressEntity
import com.example.data.local.MansionDao
import com.example.data.local.PlayerPreferencesEntity
import com.example.data.local.PuzzleCheckpointEntity
import com.example.data.remote.CloudChapterProgress
import com.example.data.remote.CloudUserProfile
import com.example.data.remote.LeaderboardEntry
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.domain.GameDifficulty
import com.example.domain.MansionCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.min

class MansionRepository(
    private val dao: MansionDao,
    private val db: FirebaseFirestore
) {
    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing cloud data.")
    }

    suspend fun ensureLocalSeeded(userId: String) {
        val existingPrefs = dao.getPreferencesOnce(userId)
        if (existingPrefs == null) {
            dao.upsertPreferences(
                PlayerPreferencesEntity(
                    userId = userId,
                    selectedDifficulty = GameDifficulty.INVESTIGATOR.name,
                    soundEnabled = true,
                    notificationsEnabled = false,
                    reminderHour = 21,
                    reminderMinute = 0,
                    lastSyncedEpochMs = 0L
                )
            )
        }
        val existingProgress = dao.getAllUserProgressOnce(userId)
        val existingKeys = existingProgress.map { "${it.chapterId}_${it.difficulty}" }.toSet()
        val missing = mutableListOf<ChapterProgressEntity>()
        for (diff in GameDifficulty.entries) {
            for (chapter in MansionCatalog.chapters) {
                val key = "${chapter.id}_${diff.name}"
                if (key !in existingKeys) {
                    missing.add(
                        ChapterProgressEntity(
                            userId = userId,
                            chapterId = chapter.id,
                            difficulty = diff.name,
                            unlocked = (chapter.id == 1),
                            completed = false,
                            bestTimeSeconds = 0L,
                            hintsUsed = 0,
                            stars = 0,
                            lastPlayedEpochMs = 0L,
                            needsCloudSync = false
                        )
                    )
                }
            }
        }
        if (missing.isNotEmpty()) {
            dao.upsertAllChapterProgress(missing)
        }
    }

    fun observeLocalProgress(userId: String, difficulty: GameDifficulty): Flow<List<ChapterProgressEntity>> =
        dao.observeProgressForDifficulty(userId, difficulty.name)

    fun observeAllLocalProgress(userId: String): Flow<List<ChapterProgressEntity>> =
        dao.observeAllUserProgress(userId)

    fun observePreferences(userId: String): Flow<PlayerPreferencesEntity?> =
        dao.observePreferences(userId)

    suspend fun updatePreferences(prefs: PlayerPreferencesEntity) {
        dao.upsertPreferences(prefs)
    }

    suspend fun getCheckpoint(userId: String, chapterId: Int, difficulty: GameDifficulty): PuzzleCheckpointEntity? =
        dao.getCheckpoint(userId, chapterId, difficulty.name)

    suspend fun saveCheckpoint(
        userId: String,
        chapterId: Int,
        difficulty: GameDifficulty,
        currentStage: Int,
        elapsedSeconds: Long,
        hintsUsed: Int
    ) {
        dao.upsertCheckpoint(
            PuzzleCheckpointEntity(
                userId = userId,
                chapterId = chapterId,
                difficulty = difficulty.name,
                currentStage = currentStage,
                elapsedSeconds = elapsedSeconds,
                hintsUsedThisRun = hintsUsed,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearCheckpoint(userId: String, chapterId: Int, difficulty: GameDifficulty) {
        dao.deleteCheckpoint(userId, chapterId, difficulty.name)
    }

    /**
     * Records a chapter escape locally in Room first (guaranteed persistence),
     * unlocks the next chapter, and syncs to Firestore + updates the global leaderboard.
     */
    suspend fun recordChapterEscape(
        userId: String,
        playerName: String,
        chapterId: Int,
        difficulty: GameDifficulty,
        elapsedSeconds: Long,
        hintsUsed: Int
    ): Result<ChapterProgressEntity> {
        val safeElapsed = elapsedSeconds.coerceIn(1L, 86400L)
        val penaltyTotal = safeElapsed + (hintsUsed.toLong() * difficulty.hintPenaltySeconds)
        val starsEarned = when {
            penaltyTotal <= difficulty.threeStarMaxSeconds && hintsUsed <= 1 -> 3
            penaltyTotal <= difficulty.twoStarMaxSeconds -> 2
            else -> 1
        }

        val existing = dao.getChapterProgressOnce(userId, chapterId, difficulty.name)
        val bestTime = if (existing != null && existing.completed && existing.bestTimeSeconds > 0L) {
            min(existing.bestTimeSeconds, safeElapsed)
        } else {
            safeElapsed
        }
        val bestStars = maxOf(existing?.stars ?: 0, starsEarned)
        val bestHints = if (existing != null && existing.completed && existing.bestTimeSeconds <= safeElapsed) {
            existing.hintsUsed
        } else {
            hintsUsed
        }

        val updated = ChapterProgressEntity(
            userId = userId,
            chapterId = chapterId,
            difficulty = difficulty.name,
            unlocked = true,
            completed = true,
            bestTimeSeconds = bestTime,
            hintsUsed = bestHints,
            stars = bestStars,
            lastPlayedEpochMs = System.currentTimeMillis(),
            needsCloudSync = true
        )
        dao.upsertChapterProgress(updated)
        dao.deleteCheckpoint(userId, chapterId, difficulty.name)

        // Unlock next wing locally
        val nextId = chapterId + 1
        if (nextId <= MansionCatalog.chapters.size) {
            val nextExisting = dao.getChapterProgressOnce(userId, nextId, difficulty.name)
            if (nextExisting == null || !nextExisting.unlocked) {
                dao.upsertChapterProgress(
                    ChapterProgressEntity(
                        userId = userId,
                        chapterId = nextId,
                        difficulty = difficulty.name,
                        unlocked = true,
                        completed = nextExisting?.completed ?: false,
                        bestTimeSeconds = nextExisting?.bestTimeSeconds ?: 0L,
                        hintsUsed = nextExisting?.hintsUsed ?: 0,
                        stars = nextExisting?.stars ?: 0,
                        lastPlayedEpochMs = nextExisting?.lastPlayedEpochMs ?: 0L,
                        needsCloudSync = true
                    )
                )
            }
        }

        // Push to Firestore + Global Leaderboard
        val syncResult = syncProgressWithCloud(userId, playerName, difficulty)
        return if (syncResult.isSuccess) {
            Result.success(updated.copy(needsCloudSync = false))
        } else {
            Result.failure(syncResult.exceptionOrNull() ?: IllegalStateException("Cloud sync failed"))
        }
    }

    /**
     * Bidirectional sync between local Room progression and Firestore cloud documents.
     */
    suspend fun syncProgressWithCloud(
        userId: String,
        playerName: String,
        preferredDifficulty: GameDifficulty
    ): Result<Int> {
        var currentPath = "users/$userId/chapter_progress"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user sync." }
            ensureLocalSeeded(uid)

            val progressCollection = db.collection("users").document(uid).collection("chapter_progress")
            val remoteSnapshots = progressCollection.get().await()
            val remoteMap = remoteSnapshots.documents.mapNotNull { doc ->
                val model = doc.toObject(CloudChapterProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                model?.let { doc.id to it }
            }.toMap()

            val localRows = dao.getAllUserProgressOnce(uid)
            val mergedLocal = mutableListOf<ChapterProgressEntity>()
            var syncedCount = 0

            for (local in localRows) {
                val docId = "ch${local.chapterId}_${local.difficulty}"
                val remote = remoteMap[docId]
                val mergedUnlocked = local.unlocked || (remote?.unlocked == true)
                val mergedCompleted = local.completed || (remote?.completed == true)
                val mergedBestTime = when {
                    local.completed && remote?.completed == true && local.bestTimeSeconds > 0L && remote.bestTimeSeconds > 0L ->
                        min(local.bestTimeSeconds, remote.bestTimeSeconds)
                    local.completed && local.bestTimeSeconds > 0L -> local.bestTimeSeconds
                    remote?.completed == true && remote.bestTimeSeconds > 0L -> remote.bestTimeSeconds
                    else -> 0L
                }
                val mergedStars = maxOf(local.stars, remote?.stars?.toInt() ?: 0)
                val mergedHints = when {
                    local.completed && remote?.completed == true ->
                        if (local.bestTimeSeconds <= remote.bestTimeSeconds) local.hintsUsed else remote.hintsUsed.toInt()
                    local.completed -> local.hintsUsed
                    remote?.completed == true -> remote.hintsUsed.toInt()
                    else -> 0
                }

                val mergedEntity = local.copy(
                    unlocked = mergedUnlocked,
                    completed = mergedCompleted,
                    bestTimeSeconds = mergedBestTime,
                    stars = mergedStars,
                    hintsUsed = mergedHints,
                    needsCloudSync = false
                )
                mergedLocal.add(mergedEntity)

                // Only upload if unlocked or completed or differs from remote
                val shouldWriteRemote = mergedUnlocked && (
                    remote == null ||
                        remote.unlocked != mergedUnlocked ||
                        remote.completed != mergedCompleted ||
                        remote.bestTimeSeconds != mergedBestTime ||
                        remote.stars.toInt() != mergedStars
                    )

                if (shouldWriteRemote) {
                    val docRef = progressCollection.document(docId)
                    currentPath = docRef.path
                    if (remote == null) {
                        docRef.set(
                            mapOf(
                                "userId" to uid,
                                "chapterId" to local.chapterId.toLong(),
                                "difficulty" to local.difficulty,
                                "unlocked" to mergedUnlocked,
                                "completed" to mergedCompleted,
                                "bestTimeSeconds" to mergedBestTime,
                                "hintsUsed" to mergedHints.toLong(),
                                "stars" to mergedStars.toLong(),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        docRef.update(
                            mapOf(
                                "unlocked" to mergedUnlocked,
                                "completed" to mergedCompleted,
                                "bestTimeSeconds" to mergedBestTime,
                                "hintsUsed" to mergedHints.toLong(),
                                "stars" to mergedStars.toLong(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    syncedCount++
                }
            }

            // Also incorporate any remote docs missing locally (new device restore!)
            val localKeySet = localRows.map { "ch${it.chapterId}_${it.difficulty}" }.toSet()
            for ((docId, remote) in remoteMap) {
                if (docId !in localKeySet && remote.chapterId in 1L..5L) {
                    mergedLocal.add(
                        ChapterProgressEntity(
                            userId = uid,
                            chapterId = remote.chapterId.toInt(),
                            difficulty = GameDifficulty.fromRaw(remote.difficulty).name,
                            unlocked = remote.unlocked,
                            completed = remote.completed,
                            bestTimeSeconds = remote.bestTimeSeconds,
                            hintsUsed = remote.hintsUsed.toInt(),
                            stars = remote.stars.toInt().coerceIn(0, 3),
                            lastPlayedEpochMs = System.currentTimeMillis(),
                            needsCloudSync = false
                        )
                    )
                    syncedCount++
                }
            }

            dao.upsertAllChapterProgress(mergedLocal)

            // Update User Profile aggregate
            val safeName = playerName.trim().ifBlank { "Investigator" }.take(40)
            val totalStars = mergedLocal.sumOf { it.stars }.toLong().coerceIn(0L, 45L)
            val completedDistinctChapters = mergedLocal.filter { it.completed }.map { it.chapterId }.distinct().size.toLong()
            val totalBestTime = mergedLocal
                .filter { it.difficulty == preferredDifficulty.name && it.completed }
                .sumOf { it.bestTimeSeconds }
                .coerceIn(0L, 864000L)

            val userDocRef = db.collection("users").document(uid)
            currentPath = userDocRef.path
            val existingUserSnap = userDocRef.get().await()
            if (!existingUserSnap.exists()) {
                userDocRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "selectedDifficulty" to preferredDifficulty.name,
                        "totalStars" to totalStars,
                        "completedChaptersCount" to completedDistinctChapters,
                        "totalBestTimeSeconds" to totalBestTime,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userDocRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "selectedDifficulty" to preferredDifficulty.name,
                        "totalStars" to totalStars,
                        "completedChaptersCount" to completedDistinctChapters,
                        "totalBestTimeSeconds" to totalBestTime,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Update global leaderboard entries per difficulty where >= 1 chapter is completed
            for (diff in GameDifficulty.entries) {
                val completedInDiff = mergedLocal.filter { it.difficulty == diff.name && it.completed && it.bestTimeSeconds > 0L }
                if (completedInDiff.isNotEmpty()) {
                    val entryId = "${uid}_${diff.name}"
                    val entryRef = db.collection("leaderboard").document(entryId)
                    currentPath = entryRef.path
                    val sumTime = completedInDiff.sumOf { it.bestTimeSeconds }.coerceIn(1L, 864000L)
                    val sumHints = completedInDiff.sumOf { it.hintsUsed.toLong() }.coerceIn(0L, 500L)
                    val count = completedInDiff.size.toLong().coerceIn(1L, 5L)
                    val boardName = safeName.take(30)
                    val existingEntry = entryRef.get().await()
                    if (!existingEntry.exists()) {
                        entryRef.set(
                            mapOf(
                                "userId" to uid,
                                "playerName" to boardName,
                                "difficulty" to diff.name,
                                "totalTimeSeconds" to sumTime,
                                "chaptersCompleted" to count,
                                "hintsUsed" to sumHints,
                                "publicEntry" to true,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        entryRef.update(
                            mapOf(
                                "playerName" to boardName,
                                "totalTimeSeconds" to sumTime,
                                "chaptersCompleted" to count,
                                "hintsUsed" to sumHints,
                                "publicEntry" to true,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            dao.getPreferencesOnce(uid)?.let { prefs ->
                dao.upsertPreferences(prefs.copy(lastSyncedEpochMs = System.currentTimeMillis()))
            }

            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    /**
     * Real-time global completion-time leaderboard stream.
     * Filtered by publicEntry == true to match firestore.rules 1:1 with zero composite index risk.
     */
    fun observeGlobalLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("publicEntry", true)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }
}
