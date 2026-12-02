package com.example.domain

import androidx.annotation.DrawableRes
import com.example.R

enum class PuzzleMechanism {
    CLOCK_AND_CIPHER,
    CONDUIT_CIRCUIT,
    CHALICE_ORDER,
    TOME_SORTER,
    ASTRAL_CONSTELLATION
}

data class HiddenClue(
    val id: String,
    val xFraction: Float,
    val yFraction: Float,
    val symbol: String,
    val caption: String
)

data class PuzzleStageSpec(
    val stageNumber: Int,
    val title: String,
    val prompt: String,
    val mechanism: PuzzleMechanism,
    val hiddenClues: List<HiddenClue>,
    val hints: List<String> // 3 tiers: Whisper -> Candlelight -> Solution
)

data class MansionChapter(
    val id: Int,
    val title: String,
    val subtitle: String,
    val literaryInspiration: String,
    val characterName: String,
    val characterBackstory: String,
    val roomAtmosphere: String,
    @DrawableRes val sceneDrawable: Int,
    val stage1: PuzzleStageSpec,
    val stage2: PuzzleStageSpec
)

object MansionCatalog {
    val chapters: List<MansionChapter> = listOf(
        MansionChapter(
            id = 1,
            title = "The Foyer of the Raven",
            subtitle = "Wing I • Midnight Vigil",
            literaryInspiration = "Inspired by Edgar Allan Poe's \"The Raven\" & \"The Tell-Tale Heart\"",
            characterName = "Lady Lenore Blackwood",
            characterBackstory = "For seven Decembers, Lady Lenore paced beneath the pale bust of Pallas waiting for a carriage that never returned. When the grandfather clock froze at twelve, an accusing heartbeat began to thrum beneath the oak floorboards—and only a raven remained to keep watch.",
            roomAtmosphere = "Sweep your lantern across the darkened foyer walls to uncover the hidden Roman numerals etched in soot, then align the antique foyer dial and silence the Raven's Whisper.",
            sceneDrawable = R.drawable.img_raven_foyer,
            stage1 = PuzzleStageSpec(
                stageNumber = 1,
                title = "The Tell-Tale Dial",
                prompt = "Illuminate the dark shadows of the foyer to find the 4 glowing Roman digits, then set the 4-tumbler brass lock in left-to-right order.",
                mechanism = PuzzleMechanism.CLOCK_AND_CIPHER,
                hiddenClues = listOf(
                    HiddenClue("c1_1", 0.16f, 0.34f, "4", "I • Etched by the stair"),
                    HiddenClue("c1_2", 0.44f, 0.22f, "9", "II • Beneath the arch"),
                    HiddenClue("c1_3", 0.63f, 0.56f, "2", "III • On the clock plinth"),
                    HiddenClue("c1_4", 0.84f, 0.38f, "7", "IV • Under the marble bust")
                ),
                hints = listOf(
                    "Whisper: Drag your finger across the room painting above. Four pale numbers hide in the corners and near the grandfather clock.",
                    "Candlelight: Scan from the left staircase (I), up to the Gothic window arch (II), down to the clock base (III), and right to the bust (IV).",
                    "Solution: Set the 4 brass tumblers to 4 - 9 - 2 - 7."
                )
            ),
            stage2 = PuzzleStageSpec(
                stageNumber = 2,
                title = "Echoes of Pallas",
                prompt = "The iron foyer door is bound by the Raven's omen. Reveal the 3 illuminated glyphs in the moonlight and tap the words in the exact order Lenore spoke them.",
                mechanism = PuzzleMechanism.CHALICE_ORDER,
                hiddenClues = listOf(
                    HiddenClue("c1_s2_1", 0.22f, 0.68f, "MIDNIGHT", "First Whisper"),
                    HiddenClue("c1_s2_2", 0.55f, 0.36f, "PALLAS", "Second Whisper"),
                    HiddenClue("c1_s2_3", 0.81f, 0.27f, "NEVERMORE", "Final Seal")
                ),
                hints = listOf(
                    "Whisper: Three spectral words glow faintly when your candlelight sweeps the chest, the clock face, and the raven's perch.",
                    "Candlelight: First comes the hour (chest), second the marble statue (clock/arch), and last the raven's vow.",
                    "Solution: Tap MIDNIGHT -> PALLAS -> NEVERMORE in order."
                )
            )
        ),
        MansionChapter(
            id = 2,
            title = "The Alchemist's Attic",
            subtitle = "Wing II • Galvanic Spire",
            literaryInspiration = "Inspired by Mary Shelley's \"Frankenstein\"",
            characterName = "Dr. Victor Blackwood",
            characterBackstory = "Sealed behind copper-lined rafters, Dr. Victor sought to coax breath back into motionless clay using captured stormfire. When his final experiment snapped its brass restraints during an autumn squall, he locked the attic from the outside—leaving the surge still humming.",
            roomAtmosphere = "Stormlight crackles outside the ivy arch. Route the galvanic current from the top-left coil to the bottom-right bolt, then balance the three volatile reagent flasks.",
            sceneDrawable = R.drawable.img_alchemist_attic,
            stage1 = PuzzleStageSpec(
                stageNumber = 1,
                title = "Galvanic Conduit Grid",
                prompt = "Tap the copper conduit tiles to rotate them until lightning flows unbroken from the top-left Spire [IN] to the bottom-right Door Lock [OUT].",
                mechanism = PuzzleMechanism.CONDUIT_CIRCUIT,
                hiddenClues = listOf(
                    HiddenClue("c2_1", 0.25f, 0.45f, "VOLT", "Arc left-to-right"),
                    HiddenClue("c2_2", 0.52f, 0.62f, "COIL", "Bridge center downward"),
                    HiddenClue("c2_3", 0.78f, 0.42f, "SPARK", "Ground to bottom-right")
                ),
                hints = listOf(
                    "Whisper: Start at the top-left tile marked IN. Each tap rotates a pipe segment by 90 degrees.",
                    "Candlelight: Guide the golden current across the top row or straight down the middle, making sure every adjacent pipe edge connects seamlessly.",
                    "Solution: Align each lit amber pipe segment until the entire path from [IN] to [OUT] glows golden and tap Energize."
                )
            ),
            stage2 = PuzzleStageSpec(
                stageNumber = 2,
                title = "Reagent Equilibrium",
                prompt = "Search Victor's dark attic with your lantern to read the exact drams for Amber, Emerald, and Obsidian elixirs, then set the 3 apothecary dials.",
                mechanism = PuzzleMechanism.CLOCK_AND_CIPHER,
                hiddenClues = listOf(
                    HiddenClue("c2_s2_1", 0.18f, 0.58f, "3", "I • Amber Phial"),
                    HiddenClue("c2_s2_2", 0.48f, 0.28f, "6", "II • Copper Coil"),
                    HiddenClue("c2_s2_3", 0.68f, 0.70f, "8", "III • Emerald Flask"),
                    HiddenClue("c2_s2_4", 0.85f, 0.34f, "1", "IV • Portrait Frame")
                ),
                hints = listOf(
                    "Whisper: Victor noted four single-digit measurements hidden around the laboratory table and portrait.",
                    "Candlelight: Check the left candlestick (3), the stone arch apex (6), the green flask (8), and the portrait corner (1).",
                    "Solution: Set the apothecary tumblers to 3 - 6 - 8 - 1."
                )
            )
        ),
        MansionChapter(
            id = 3,
            title = "The Crimson Dining Hall",
            subtitle = "Wing III • Velvet Banquet",
            literaryInspiration = "Inspired by Bram Stoker's \"Dracula\"",
            characterName = "Countess Carmilla Orlov",
            characterBackstory = "Every autumn equinox, guests gathered in the Crimson Hall—yet the tall gilded mirrors reflected only flickering candles and empty velvet chairs. Countess Orlov sealed the cellar stairs behind silver chalices inscribed with ancient bloodline crests.",
            roomAtmosphere = "Crimson velvet drapes swallow the candlelight. Sweep your lantern to read the four hidden chalice titles, then arrange the ritual order and turn the Latin cryptex.",
            sceneDrawable = R.drawable.img_crypt_sanctuary,
            stage1 = PuzzleStageSpec(
                stageNumber = 1,
                title = "The Mirror Chalices",
                prompt = "Inspect the shadows for the 4 ancestral titles (1st through 4th), then tap the silver chalices in ascending bloodline order.",
                mechanism = PuzzleMechanism.CHALICE_ORDER,
                hiddenClues = listOf(
                    HiddenClue("c3_1", 0.14f, 0.32f, "ASH", "1st Crest"),
                    HiddenClue("c3_2", 0.42f, 0.48f, "ROSE", "2nd Crest"),
                    HiddenClue("c3_3", 0.66f, 0.26f, "FANG", "3rd Crest"),
                    HiddenClue("c3_4", 0.86f, 0.62f, "ECLIPSE", "4th Crest")
                ),
                hints = listOf(
                    "Whisper: Each corner of the hall conceals a numbered crest—1st through 4th.",
                    "Candlelight: Start at the stone sarcophagus on the left (1st: ASH), move to the candelabra (2nd: ROSE), then the iron arch (3rd: FANG), and finally the red curtain (4th: ECLIPSE).",
                    "Solution: Tap ASH -> ROSE -> FANG -> ECLIPSE."
                )
            ),
            stage2 = PuzzleStageSpec(
                stageNumber = 2,
                title = "The Noctis Tumbler",
                prompt = "Uncover the four cardinal numerals hidden beneath the crimson drapes and set the iron parlor dial.",
                mechanism = PuzzleMechanism.CLOCK_AND_CIPHER,
                hiddenClues = listOf(
                    HiddenClue("c3_s2_1", 0.20f, 0.74f, "7", "I • Floor Rune West"),
                    HiddenClue("c3_s2_2", 0.48f, 0.68f, "0", "II • Center Seal"),
                    HiddenClue("c3_s2_3", 0.62f, 0.42f, "5", "III • Gate Keyhole"),
                    HiddenClue("c3_s2_4", 0.82f, 0.24f, "9", "IV • Gargoyle Perch")
                ),
                hints = listOf(
                    "Whisper: Four numerals glow faintly along the floor flagstones, the gate lock, and the upper gargoyle.",
                    "Candlelight: Read left to right: floor left (7), floor center (0), gate keyhole (5), upper right gargoyle (9).",
                    "Solution: Dial 7 - 0 - 5 - 9 to unlatch the parlor door."
                )
            )
        ),
        MansionChapter(
            id = 4,
            title = "The Red Room Library",
            subtitle = "Wing IV • Shifting Stacks",
            literaryInspiration = "Inspired by Shirley Jackson's \"The Haunting of Hill House\"",
            characterName = "Eleanor Vance-Blackwood",
            characterBackstory = "Eleanor swore the library walls leaned inward by three degrees whenever nobody looked. Cold spots drifted between leather-bound folios, and at 3:00 AM hollow knocks echoed along the cedar shelves—spelling out the secret latch behind the forbidden volumes.",
            roomAtmosphere = "The air turns icy as your candle flickers. Discover the four cursed publication years in the gloom, arrange the volumes chronologically, and decipher the library hearth.",
            sceneDrawable = R.drawable.img_manor_hero,
            stage1 = PuzzleStageSpec(
                stageNumber = 1,
                title = "Cursed Folios of Hill House",
                prompt = "Use your lantern to spot the 4 folio years hidden across the manor silhouettes, then sort the 4 leather tomes from OLDEST to NEWEST.",
                mechanism = PuzzleMechanism.TOME_SORTER,
                hiddenClues = listOf(
                    HiddenClue("c4_1", 0.16f, 0.56f, "1784 • ASH", "Pine Silhouette"),
                    HiddenClue("c4_2", 0.40f, 0.22f, "1818 • SPARK", "Crescent Sky"),
                    HiddenClue("c4_3", 0.65f, 0.34f, "1845 • RAVEN", "Lit Tower"),
                    HiddenClue("c4_4", 0.84f, 0.68f, "1897 • BLOOD", "Misty Ridge")
                ),
                hints = listOf(
                    "Whisper: Four publication years appear in the mist and tower window when illuminated.",
                    "Candlelight: Compare the four years: 1784 (Ash) < 1818 (Spark) < 1845 (Raven) < 1897 (Blood).",
                    "Solution: Arrange the shelf from top to bottom as 1784 ASH, 1818 SPARK, 1845 RAVEN, 1897 BLOOD."
                )
            ),
            stage2 = PuzzleStageSpec(
                stageNumber = 2,
                title = "The Hollow Knocking",
                prompt = "Eleanor's study door responds only to the exact cadence scratched into the cedar trim. Align the 4-rune circuit so power reaches the hidden latch.",
                mechanism = PuzzleMechanism.CONDUIT_CIRCUIT,
                hiddenClues = listOf(
                    HiddenClue("c4_s2_1", 0.30f, 0.40f, "KNOCK", "Upper passage"),
                    HiddenClue("c4_s2_2", 0.64f, 0.36f, "LATCH", "Tower spire"),
                    HiddenClue("c4_s2_3", 0.72f, 0.70f, "OPEN", "Cellar stair")
                ),
                hints = listOf(
                    "Whisper: Connect the hidden brass wire conduits from the top-left [IN] to the bottom-right [OUT].",
                    "Candlelight: Tap tiles to rotate corners and straight brass bars until a continuous golden beam connects IN to OUT.",
                    "Solution: Ensure every connected tile has matching adjacent ports from top-left to bottom-right, then press Energize."
                )
            )
        ),
        MansionChapter(
            id = 5,
            title = "The Shunned Crypt",
            subtitle = "Wing V • Final Escape",
            literaryInspiration = "Inspired by H.P. Lovecraft's \"The Shunned House\" & \"The Outsider\"",
            characterName = "The Caretaker of the Pale Root",
            characterBackstory = "Deep beneath the flagstones of Blackwood Manor lies a circular vault older than the house itself. Its wrought-iron gate opens to the moonlit pine woods outside—if you can trace the astral constellation carved into the damp slate before the final candle gutters out.",
            roomAtmosphere = "Freedom lies just beyond the wrought-iron gate. Illuminate the damp stone floor to reveal the 5-star constellation order, then enter the Manor Master Cipher.",
            sceneDrawable = R.drawable.img_crypt_sanctuary,
            stage1 = PuzzleStageSpec(
                stageNumber = 1,
                title = "The Astral Floor Seal",
                prompt = "Illuminate the dark crypt floor to find the 5 numbered star-sigils (1 to 5), then connect the constellation nodes in that exact sequence.",
                mechanism = PuzzleMechanism.ASTRAL_CONSTELLATION,
                hiddenClues = listOf(
                    HiddenClue("c5_1", 0.24f, 0.74f, "1:ALTAIR", "Lower West Flagstone"),
                    HiddenClue("c5_2", 0.38f, 0.36f, "2:VEGA", "Candelabra Flame"),
                    HiddenClue("c5_3", 0.58f, 0.24f, "3:RIGEL", "Iron Arch Apex"),
                    HiddenClue("c5_4", 0.78f, 0.44f, "4:SIRIUS", "Skeleton Pillar"),
                    HiddenClue("c5_5", 0.56f, 0.78f, "5:POLARIS", "Center Floor Seal")
                ),
                hints = listOf(
                    "Whisper: Five stars are numbered 1 through 5 across the crypt stones and pillars.",
                    "Candlelight: Trace 1 (ALTAIR) -> 2 (VEGA) -> 3 (RIGEL) -> 4 (SIRIUS) -> 5 (POLARIS).",
                    "Solution: Tap the star nodes in order: ALTAIR, VEGA, RIGEL, SIRIUS, POLARIS."
                )
            ),
            stage2 = PuzzleStageSpec(
                stageNumber = 2,
                title = "The Final Iron Gate",
                prompt = "One final 4-digit padlock bars the stairs to dawn. Scan the crypt archway and flagstones for the 4 golden escape digits.",
                mechanism = PuzzleMechanism.CLOCK_AND_CIPHER,
                hiddenClues = listOf(
                    HiddenClue("c5_s2_1", 0.16f, 0.48f, "5", "I • Tomb Lid"),
                    HiddenClue("c5_s2_2", 0.40f, 0.56f, "1", "II • Brass Base"),
                    HiddenClue("c5_s2_3", 0.62f, 0.34f, "8", "III • Iron Gate"),
                    HiddenClue("c5_s2_4", 0.84f, 0.64f, "4", "IV • Outer Threshold")
                ),
                hints = listOf(
                    "Whisper: Sweep near the stone tomb on the left, the candelabra base, the iron gate bars, and the right drape.",
                    "Candlelight: The four digits from I to IV are 5, 1, 8, and 4.",
                    "Solution: Set the final gate lock to 5 - 1 - 8 - 4 to escape Blackwood Manor!"
                )
            )
        )
    )

    fun getChapter(id: Int): MansionChapter =
        chapters.firstOrNull { it.id == id } ?: chapters.first()
}
