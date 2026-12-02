package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GothicSoundEngine
import com.example.data.MansionRepository
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.PlayerPreferencesEntity
import com.example.data.local.PuzzleCheckpointEntity
import com.example.data.remote.LeaderboardEntry
import com.example.domain.GameDifficulty
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class SyncStatus(
    val isSyncing: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

data class ManorHubState(
    val difficulty: GameDifficulty = GameDifficulty.INVESTIGATOR,
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val progressList: List<ChapterProgressEntity> = emptyList(),
    val allProgress: List<ChapterProgressEntity> = emptyList()
)

class ManorViewModel(
    private val repository: MansionRepository,
    val soundEngine: GothicSoundEngine,
    private val currentUserId: String,
    val playerDisplayName: String
) : ViewModel() {

    private val _syncStatus = MutableStateFlow(SyncStatus())
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    val preferencesFlow: StateFlow<PlayerPreferencesEntity?> =
        repository.observePreferences(currentUserId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = null
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val hubState: StateFlow<ManorHubState> = preferencesFlow
        .map { prefs -> GameDifficulty.fromRaw(prefs?.selectedDifficulty) }
        .distinctUntilChanged()
        .flatMapLatest { difficulty ->
            combine(
                repository.observeLocalProgress(currentUserId, difficulty),
                repository.observeAllLocalProgress(currentUserId),
                preferencesFlow
            ) { diffProgress, allProgress, prefs ->
                ManorHubState(
                    difficulty = difficulty,
                    soundEnabled = prefs?.soundEnabled ?: true,
                    notificationsEnabled = prefs?.notificationsEnabled ?: false,
                    lastSyncedEpochMs = prefs?.lastSyncedEpochMs ?: 0L,
                    progressList = diffProgress,
                    allProgress = allProgress
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ManorHubState()
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeGlobalLeaderboard()
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { entries ->
                UiState.Success(entries)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing global leaderboard", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load global rankings."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            repository.ensureLocalSeeded(currentUserId)
            val prefs = repository.observePreferences(currentUserId)
            launch {
                prefs.collect { p ->
                    if (p != null) {
                        soundEngine.setEnabled(p.soundEnabled)
                    }
                }
            }
            syncNow(silent = true)
        }
    }

    fun selectDifficulty(difficulty: GameDifficulty) {
        viewModelScope.launch {
            val current = preferencesFlow.value ?: PlayerPreferencesEntity(
                userId = currentUserId,
                selectedDifficulty = difficulty.name,
                soundEnabled = true,
                notificationsEnabled = false,
                reminderHour = 21,
                reminderMinute = 0,
                lastSyncedEpochMs = 0L
            )
            repository.updatePreferences(current.copy(selectedDifficulty = difficulty.name))
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEngine.setEnabled(enabled)
        viewModelScope.launch {
            val current = preferencesFlow.value ?: return@launch
            repository.updatePreferences(current.copy(soundEnabled = enabled))
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val current = preferencesFlow.value ?: return@launch
            repository.updatePreferences(current.copy(notificationsEnabled = enabled))
        }
    }

    fun syncNow(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                _syncStatus.value = SyncStatus(isSyncing = true, message = "Synchronizing with Manor Cloud…")
            } else {
                _syncStatus.value = SyncStatus(isSyncing = true)
            }
            val difficulty = GameDifficulty.fromRaw(preferencesFlow.value?.selectedDifficulty)
            val result = repository.syncProgressWithCloud(currentUserId, playerDisplayName, difficulty)
            _syncStatus.value = result.fold(
                onSuccess = { count ->
                    SyncStatus(
                        isSyncing = false,
                        message = if (silent) null else "Cloud sync complete ($count updates merged).",
                        isError = false
                    )
                },
                onFailure = { err ->
                    SyncStatus(
                        isSyncing = false,
                        message = if (silent) null else "Saved locally; cloud sync deferred (${err.localizedMessage ?: "offline"}).",
                        isError = !silent
                    )
                }
            )
        }
    }

    fun clearSyncBanner() {
        _syncStatus.value = _syncStatus.value.copy(message = null, isError = false)
    }

    suspend fun loadCheckpoint(chapterId: Int, difficulty: GameDifficulty): PuzzleCheckpointEntity? =
        repository.getCheckpoint(currentUserId, chapterId, difficulty)

    fun saveCheckpoint(
        chapterId: Int,
        difficulty: GameDifficulty,
        stage: Int,
        elapsedSeconds: Long,
        hintsUsed: Int
    ) {
        viewModelScope.launch {
            repository.saveCheckpoint(currentUserId, chapterId, difficulty, stage, elapsedSeconds, hintsUsed)
        }
    }

    suspend fun completeChapter(
        chapterId: Int,
        difficulty: GameDifficulty,
        elapsedSeconds: Long,
        hintsUsed: Int
    ): Result<ChapterProgressEntity> {
        return repository.recordChapterEscape(
            userId = currentUserId,
            playerName = playerDisplayName,
            chapterId = chapterId,
            difficulty = difficulty,
            elapsedSeconds = elapsedSeconds,
            hintsUsed = hintsUsed
        )
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stopAmbientDrone()
    }

    private companion object {
        const val TAG = "ManorViewModel"
    }
}
