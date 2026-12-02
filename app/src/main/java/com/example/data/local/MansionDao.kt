package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MansionDao {
    @Query("SELECT * FROM chapter_progress WHERE userId = :userId AND difficulty = :difficulty ORDER BY chapterId ASC")
    fun observeProgressForDifficulty(userId: String, difficulty: String): Flow<List<ChapterProgressEntity>>

    @Query("SELECT * FROM chapter_progress WHERE userId = :userId ORDER BY difficulty ASC, chapterId ASC")
    fun observeAllUserProgress(userId: String): Flow<List<ChapterProgressEntity>>

    @Query("SELECT * FROM chapter_progress WHERE userId = :userId")
    suspend fun getAllUserProgressOnce(userId: String): List<ChapterProgressEntity>

    @Query("SELECT * FROM chapter_progress WHERE userId = :userId AND chapterId = :chapterId AND difficulty = :difficulty LIMIT 1")
    suspend fun getChapterProgressOnce(userId: String, chapterId: Int, difficulty: String): ChapterProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterProgress(progress: ChapterProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllChapterProgress(items: List<ChapterProgressEntity>)

    @Query("SELECT * FROM player_preferences WHERE userId = :userId LIMIT 1")
    fun observePreferences(userId: String): Flow<PlayerPreferencesEntity?>

    @Query("SELECT * FROM player_preferences WHERE userId = :userId LIMIT 1")
    suspend fun getPreferencesOnce(userId: String): PlayerPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: PlayerPreferencesEntity)

    @Query("SELECT * FROM puzzle_checkpoints WHERE userId = :userId AND chapterId = :chapterId AND difficulty = :difficulty LIMIT 1")
    suspend fun getCheckpoint(userId: String, chapterId: Int, difficulty: String): PuzzleCheckpointEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheckpoint(checkpoint: PuzzleCheckpointEntity)

    @Query("DELETE FROM puzzle_checkpoints WHERE userId = :userId AND chapterId = :chapterId AND difficulty = :difficulty")
    suspend fun deleteCheckpoint(userId: String, chapterId: Int, difficulty: String)
}
