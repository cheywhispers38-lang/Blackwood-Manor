package com.example.domain

enum class GameDifficulty(
    val displayName: String,
    val subtitle: String,
    val lanternRadiusFraction: Float,
    val darknessAlpha: Float,
    val maxHintsPerChapter: Int,
    val hintPenaltySeconds: Int,
    val threeStarMaxSeconds: Int,
    val twoStarMaxSeconds: Int
) {
    STORYTELLER(
        displayName = "Storyteller",
        subtitle = "Wide warm lantern • Unlimited hints",
        lanternRadiusFraction = 0.44f,
        darknessAlpha = 0.84f,
        maxHintsPerChapter = 99,
        hintPenaltySeconds = 5,
        threeStarMaxSeconds = 180,
        twoStarMaxSeconds = 360
    ),
    INVESTIGATOR(
        displayName = "Investigator",
        subtitle = "Flickering beam • 3 hints per wing",
        lanternRadiusFraction = 0.31f,
        darknessAlpha = 0.93f,
        maxHintsPerChapter = 3,
        hintPenaltySeconds = 15,
        threeStarMaxSeconds = 120,
        twoStarMaxSeconds = 240
    ),
    NIGHTMARE(
        displayName = "Nightmare",
        subtitle = "Narrow ember • 1 hint • Fierce darkness",
        lanternRadiusFraction = 0.22f,
        darknessAlpha = 0.97f,
        maxHintsPerChapter = 1,
        hintPenaltySeconds = 30,
        threeStarMaxSeconds = 90,
        twoStarMaxSeconds = 180
    );

    companion object {
        fun fromRaw(raw: String?): GameDifficulty =
            entries.firstOrNull { it.name == raw } ?: INVESTIGATOR
    }
}
