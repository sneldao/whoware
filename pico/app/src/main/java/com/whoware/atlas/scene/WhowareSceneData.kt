package com.whoware.atlas.scene

/**
 * whoware scene model — Kotlin port of the Convex `scene` schema
 * (packages/backend/convex/schema.ts) plus the fields the PICO app
 * needs for the guess loop.
 *
 * Coordinate convention (from catalog.ts scene-brief prompt):
 * the player/camera sits at the world origin looking down -z; props
 * are placed 2-8 units in front (-z) and to the sides (±x); prop
 * rotations are degrees on (x, y, z).
 */
data class SceneClue(
    val label: String,
    val detail: String,
    val figureQuote: String? = null,
)

data class SceneLighting(
    val ambient: Float = 0.4f,
    val keyColor: String = "#FFE4B5",
    val keyIntensity: Float = 1.2f,
    val fillColor: String = "#7DA3C4",
    val fillIntensity: Float = 0.5f,
)

data class SceneProp(
    val id: String,
    val kind: String,
    val position: FloatArray,
    val rotationDeg: FloatArray,
    val scale: Float = 1f,
    val clueLabel: String? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SceneProp) return false
        return id == other.id && kind == other.kind &&
            position.contentEquals(other.position) &&
            rotationDeg.contentEquals(other.rotationDeg) &&
            scale == other.scale && clueLabel == other.clueLabel
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + kind.hashCode()
        result = 31 * result + position.contentHashCode()
        result = 31 * result + rotationDeg.contentHashCode()
        result = 31 * result + scale.hashCode()
        result = 31 * result + (clueLabel?.hashCode() ?: 0)
        return result
    }
}

data class WhowareScene(
    val title: String,
    val location: String,
    val era: String,
    val ambientText: String,
    val clues: List<SceneClue>,
    val props: List<SceneProp>,
    val lighting: SceneLighting = SceneLighting(),
    val answerOptions: List<String> = emptyList(),
    val targetName: String = "",
)

/**
 * Bundled sample episode — "The Analytical Engine workshop".
 * Mirrors the shape of a Convex-generated episode scene so the same
 * [WhowareScene] model can later be fed from the live backend.
 */
object SampleScenes {
    val analyticalEngineWorkshop = WhowareScene(
        title = "The Analytical Engine workshop",
        location = "London, England",
        era = "1830s",
        ambientText =
            "Gear trains cover the bench like iron lace. The air smells of " +
                "oil and wet wool. Nobody has swept the floor in weeks — " +
                "the work is too interesting to stop for chores.",
        clues = listOf(
            SceneClue(
                label = "A stopped pocket watch",
                detail =
                    "The hands froze at 11:47 — the exact minute the " +
                        "Difference Engine demonstration was scheduled. It has " +
                        "not been wound since.",
                figureQuote =
                    "I had no time for timepieces. The machine did not care " +
                        "what hour it was; it only cared what number came next.",
            ),
            SceneClue(
                label = "An unsent telegram",
                detail =
                    "A wire to the Treasury asking for one more year of " +
                        "funding, unsigned. The reply, if it ever came, is not " +
                        "in the room.",
            ),
            SceneClue(
                label = "A carte de visite photograph",
                detail =
                    "A small photographic card of a workshop crowded with " +
                        "copper fittings and annotated gear ratios in a " +
                        "precise, looping hand. No faces.",
                figureQuote =
                    "She was the only person who ever understood the notes I " +
                        "left lying around.",
            ),
        ),
        props = listOf(
            // Room shell — prop origins sit near z=0 because each shell kind
            // bakes a -5m mesh offset (matching the web scene's wall plane).
            SceneProp("floor", "floor", floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, 0f, 0f)),
            SceneProp("wall", "wall", floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, 0f, 0f)),
            SceneProp("ceiling", "ceiling", floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, 0f, 0f)),
            SceneProp("doorway", "doorway", floatArrayOf(0f, 0f, 0.05f), floatArrayOf(0f, 0f, 0f)),
            SceneProp("window", "window", floatArrayOf(2.6f, 0f, 0.15f), floatArrayOf(0f, 180f, 0f)),
            SceneProp("fireplace", "fireplace", floatArrayOf(-3.2f, 0f, -0.2f), floatArrayOf(0f, 0f, 0f)),
            // Furniture and era objects with clue links. Y values put part
            // bottoms flush on the floor top (y = -1.45) or desk/table tops.
            SceneProp(
                "p1", "desk", floatArrayOf(-1.6f, -0.5f, -3.1f), floatArrayOf(0f, 20f, 0f),
            ),
            SceneProp(
                "p2", "chair", floatArrayOf(-0.7f, -0.9f, -2.2f), floatArrayOf(0f, -35f, 0f),
            ),
            SceneProp(
                "p3", "pocket_watch", floatArrayOf(-2.05f, -0.42f, -3.0f), floatArrayOf(0f, 15f, 0f),
                clueLabel = "A stopped pocket watch",
            ),
            SceneProp(
                "p4", "telegram", floatArrayOf(-1.1f, -0.4f, -3.35f), floatArrayOf(0f, -10f, 0f),
                clueLabel = "An unsent telegram",
            ),
            SceneProp(
                "p5", "photograph", floatArrayOf(-1.45f, -0.4f, -2.8f), floatArrayOf(0f, 40f, 0f),
                clueLabel = "A carte de visite photograph",
            ),
            SceneProp("p10", "table", floatArrayOf(1.1f, -0.5f, -3.2f), floatArrayOf(0f, 10f, 0f)),
            SceneProp("p6", "candle", floatArrayOf(1.35f, -0.35f, -3.0f), floatArrayOf(0f, 0f, 0f)),
            SceneProp("p7", "globe", floatArrayOf(2.2f, -1.45f, -3.5f), floatArrayOf(0f, -30f, 0f)),
            SceneProp("p8", "bookshelf", floatArrayOf(3.3f, -1.0f, -4.2f), floatArrayOf(0f, -90f, 0f)),
            SceneProp("p9", "typewriter", floatArrayOf(1.0f, -0.4f, -3.3f), floatArrayOf(0f, -15f, 0f)),
        ),
        lighting = SceneLighting(),
        answerOptions = listOf(
            "Ada Lovelace",
            "Charles Dickens",
            "Isambard Kingdom Brunel",
            "Florence Nightingale",
        ),
        targetName = "Ada Lovelace",
    )

    val default = analyticalEngineWorkshop
}
