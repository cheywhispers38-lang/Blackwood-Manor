package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "chapter_progress",
    primaryKeys = ["userId", "chapterId", "difficulty"]
)
data class ChapterProgressEntity(
    val userId: String,
    val chapterId: Int,
    val difficulty: String,
    val unlocked: Boolean,
    val completed: Boolean,
    val bestTimeSeconds: Long,
    val hintsUsed: Int,
    val stars: Int,
    val lastPlayedEpochMs: Long,
    val needsCloudSync: Boolean
)

@Entity(tableName = "player_preferences")
data class PlayerPreferencesEntity(
    @PrimaryKey val userId: String,
    val selectedDifficulty: String,
    val soundEnabled: Boolean,
    val notificationsEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
    val lastSyncedEpochMs: Long
)

@Entity(
    tableName = "puzzle_checkpoints",
    primaryKeys = ["userId", "chapterId", "difficulty"]
)
data class PuzzleCheckpointEntity(
    val userId: String,
    val chapterId: Int,
    val difficulty: String,
    val currentStage: Int,
    val elapsedSeconds: Long,
    val hintsUsedThisRun: Int,
    val updatedAtEpochMs: Long
)
