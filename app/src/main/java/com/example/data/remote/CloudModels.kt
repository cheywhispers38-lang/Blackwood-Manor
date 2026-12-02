package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val selectedDifficulty: String = "INVESTIGATOR",
    val totalStars: Long = 0L,
    val completedChaptersCount: Long = 0L,
    val totalBestTimeSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudChapterProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapterId: Long = 1L,
    val difficulty: String = "INVESTIGATOR",
    val unlocked: Boolean = false,
    val completed: Boolean = false,
    val bestTimeSeconds: Long = 0L,
    val hintsUsed: Long = 0L,
    val stars: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val difficulty: String = "INVESTIGATOR",
    val totalTimeSeconds: Long = 0L,
    val chaptersCompleted: Long = 0L,
    val hintsUsed: Long = 0L,
    val publicEntry: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
