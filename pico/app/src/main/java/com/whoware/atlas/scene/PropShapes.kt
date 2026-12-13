package com.whoware.atlas.scene

import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3

/**
 * Procedural prop shapes — Kotlin port of
 * apps/default/components/who-ware/scene-3d/prop-shapes.ts.
 *
 * Each prop kind maps to a primitive composition (boxes, cylinders,
 * spheres) so the memory room renders without GLB assets. The web
 * version plans to swap hero props for Tripo-generated models; this
 * port keeps the same primitive fallback.
 */

/** One primitive piece of a prop, in prop-local meters. */
data class PropPart(
    val mesh: MeshSpec,
    val offset: Vector3,
    val color: Int,
    val emissiveColor: Int? = null,
    val emissiveIntensity: Float = 0f,
)

sealed interface MeshSpec {
    data class Box(val size: Vector3, val cornerRadius: Float = 0f) : MeshSpec
    data class Sphere(val radius: Float) : MeshSpec
    data class Cylinder(val height: Float, val radius: Float) : MeshSpec
    data class Cone(val height: Float, val radius: Float) : MeshSpec
    data class Capsule(val height: Float, val radius: Float) : MeshSpec
    data class Torus(val outerRadius: Float, val innerRadius: Float) : MeshSpec
    data class Plane(val width: Float, val height: Float) : MeshSpec
}

/** A built prop: primitive parts + bounding-box half extents for hit tests. */
class PropShape(
    val kind: String,
    val parts: List<PropPart>,
    val halfExtents: Vector3,
)

private const val WOOD = 0x6B3A1D
private const val DARK_WOOD = 0x3A1F0E
private const val METAL = 0x6B6B6B
private const val BRASS = 0xC9A227
private const val PAPER = 0xE8D6A8
private const val CLOTH = 0x6A5A3A
private const val STONE = 0x8A8A8A
private const val EMBER = 0xFFD66B

fun hexColor(hex: Int): Color4 = Color4(
    red = ((hex shr 16) and 0xFF) / 255f,
    green = ((hex shr 8) and 0xFF) / 255f,
    blue = (hex and 0xFF) / 255f,
    alpha = 1f,
)

/** PBR material parameters matching the web MeshStandardMaterial defaults. */
const val PROP_ROUGHNESS = 0.8f
const val PROP_METALLIC = 0.1f

private class PropBuilder(private val scale: Float) {
    val parts = mutableListOf<PropPart>()

    fun box(w: Float, h: Float, d: Float, color: Int, offset: Vector3 = Vector3.ZERO) {
        parts += PropPart(
            MeshSpec.Box(Vector3(w * scale, h * scale, d * scale)),
            offset.times(scale),
            color,
        )
    }

    fun cylinder(radius: Float, height: Float, color: Int, offset: Vector3 = Vector3.ZERO) {
        parts += PropPart(
            MeshSpec.Cylinder(height * scale, radius * scale),
            offset.times(scale),
            color,
        )
    }

    fun sphere(radius: Float, color: Int, offset: Vector3 = Vector3.ZERO,
        emissive: Int? = null, emissiveIntensity: Float = 0f) {
        parts += PropPart(
            MeshSpec.Sphere(radius * scale),
            offset.times(scale),
            color,
            emissive,
            emissiveIntensity,
        )
    }

    fun cone(height: Float, radius: Float, color: Int, offset: Vector3 = Vector3.ZERO) {
        parts += PropPart(
            MeshSpec.Cone(height * scale, radius * scale),
            offset.times(scale),
            color,
        )
    }

    fun capsule(height: Float, radius: Float, color: Int, offset: Vector3 = Vector3.ZERO) {
        parts += PropPart(
            MeshSpec.Capsule(height * scale, radius * scale),
            offset.times(scale),
            color,
        )
    }

    fun torus(outer: Float, inner: Float, color: Int, offset: Vector3 = Vector3.ZERO) {
        parts += PropPart(
            MeshSpec.Torus(outer * scale, inner * scale),
            offset.times(scale),
            color,
        )
    }

    fun plane(width: Float, height: Float, color: Int, offset: Vector3 = Vector3.ZERO) {
        parts += PropPart(
            MeshSpec.Plane(width * scale, height * scale),
            offset.times(scale),
            color,
        )
    }
}

/**
 * Build the primitive composition for [kind]. Mirrors buildPropShape()
 * in prop-shapes.ts — same part offsets, colors and half extents.
 */
fun buildPropShape(kind: String, scale: Float = 1f): PropShape {
    val b = PropBuilder(scale)
    var half = Vector3(0.5f, 0.5f, 0.5f)

    when (kind) {
        "floor" -> {
            b.box(40f, 0.1f, 40f, STONE, Vector3(0f, -1.5f, 0f))
            half = Vector3(20f, 0.05f, 20f)
        }
        "wall" -> {
            b.box(20f, 8f, 0.2f, DARK_WOOD, Vector3(0f, 2f, -5f))
            half = Vector3(10f, 4f, 0.1f)
        }
        "ceiling" -> {
            b.box(40f, 0.1f, 40f, DARK_WOOD, Vector3(0f, 5f, 0f))
            half = Vector3(20f, 0.05f, 20f)
        }
        "doorway" -> {
            b.box(2f, 4f, 0.2f, DARK_WOOD, Vector3(0f, 0f, -5f))
            half = Vector3(1f, 2f, 0.1f)
        }
        "window" -> {
            b.box(1.6f, 2f, 0.2f, METAL, Vector3(0f, 1.5f, -5f))
            half = Vector3(0.8f, 1f, 0.1f)
        }
        "fireplace" -> {
            b.box(3f, 2.5f, 1.2f, STONE, Vector3(0f, -0.25f, -5f))
            half = Vector3(1.5f, 1.25f, 0.6f)
        }
        "desk" -> {
            b.box(2f, 0.1f, 1f, WOOD)
            b.box(0.1f, 0.9f, 1f, WOOD, Vector3(-0.9f, -0.5f, 0f))
            b.box(0.1f, 0.9f, 1f, WOOD, Vector3(0.9f, -0.5f, 0f))
            b.box(0.1f, 0.9f, 1f, WOOD, Vector3(0f, -0.5f, -0.45f))
            b.box(0.1f, 0.9f, 1f, WOOD, Vector3(0f, -0.5f, 0.45f))
            half = Vector3(1f, 0.5f, 0.5f)
        }
        "chair" -> {
            b.box(0.7f, 0.1f, 0.7f, WOOD)
            b.box(0.7f, 1f, 0.1f, WOOD, Vector3(0f, 0.5f, -0.3f))
            b.box(0.08f, 0.5f, 0.08f, WOOD, Vector3(-0.3f, -0.3f, -0.3f))
            b.box(0.08f, 0.5f, 0.08f, WOOD, Vector3(0.3f, -0.3f, -0.3f))
            b.box(0.08f, 0.5f, 0.08f, WOOD, Vector3(-0.3f, -0.3f, 0.3f))
            b.box(0.08f, 0.5f, 0.08f, WOOD, Vector3(0.3f, -0.3f, 0.3f))
            half = Vector3(0.35f, 0.55f, 0.35f)
        }
        "bed" -> {
            b.box(2.2f, 0.4f, 1.4f, WOOD)
            b.box(2.2f, 0.7f, 0.1f, WOOD, Vector3(0f, 0.5f, -0.7f))
            b.box(0.15f, 0.2f, 1.4f, WOOD, Vector3(-1.1f, 0.2f, 0f))
            b.box(0.15f, 0.2f, 1.4f, WOOD, Vector3(1.1f, 0.2f, 0f))
            half = Vector3(1.1f, 0.4f, 0.7f)
        }
        "table" -> {
            b.box(2f, 0.1f, 1f, WOOD)
            b.box(0.1f, 0.9f, 0.1f, WOOD, Vector3(-0.9f, -0.5f, -0.4f))
            b.box(0.1f, 0.9f, 0.1f, WOOD, Vector3(0.9f, -0.5f, -0.4f))
            b.box(0.1f, 0.9f, 0.1f, WOOD, Vector3(-0.9f, -0.5f, 0.4f))
            b.box(0.1f, 0.9f, 0.1f, WOOD, Vector3(0.9f, -0.5f, 0.4f))
            half = Vector3(1f, 0.5f, 0.5f)
        }
        "shelf" -> {
            b.box(1.5f, 0.1f, 0.4f, WOOD, Vector3(0f, 0.5f, 0f))
            b.box(1.5f, 0.1f, 0.4f, WOOD)
            b.box(0.05f, 0.6f, 0.4f, WOOD, Vector3(-0.7f, 0.25f, 0f))
            b.box(0.05f, 0.6f, 0.4f, WOOD, Vector3(0.7f, 0.25f, 0f))
            half = Vector3(0.75f, 0.5f, 0.2f)
        }
        "cabinet" -> {
            b.box(1.2f, 1.6f, 0.5f, WOOD)
            half = Vector3(0.6f, 0.8f, 0.25f)
        }
        "sofa" -> {
            b.box(2.4f, 0.5f, 1f, CLOTH)
            b.box(2.4f, 0.6f, 0.1f, CLOTH, Vector3(0f, 0.5f, -0.45f))
            b.box(0.15f, 0.4f, 1f, CLOTH, Vector3(-1.2f, 0.3f, 0f))
            b.box(0.15f, 0.4f, 1f, CLOTH, Vector3(1.2f, 0.3f, 0f))
            half = Vector3(1.2f, 0.4f, 0.5f)
        }
        "candle" -> {
            b.cylinder(0.08f, 0.3f, PAPER)
            b.sphere(0.04f, EMBER, Vector3(0f, 0.18f, 0f), EMBER, 2.0f)
            half = Vector3(0.08f, 0.2f, 0.08f)
        }
        "lantern" -> {
            b.box(0.3f, 0.4f, 0.3f, METAL)
            b.sphere(0.08f, EMBER, Vector3(0f, 0.05f, 0f), EMBER, 1.5f)
            b.cylinder(0.1f, 0.15f, BRASS, Vector3(0f, 0.25f, 0f))
            half = Vector3(0.15f, 0.25f, 0.15f)
        }
        "oil_lamp" -> {
            b.sphere(0.18f, BRASS)
            b.sphere(0.05f, EMBER, Vector3(0f, 0.25f, 0f), EMBER, 1.5f)
            b.cylinder(0.05f, 0.15f, BRASS, Vector3(0f, 0.2f, 0f))
            half = Vector3(0.18f, 0.2f, 0.18f)
        }
        "gramophone" -> {
            b.cylinder(0.3f, 0.1f, DARK_WOOD)
            b.cylinder(0.05f, 0.2f, BRASS, Vector3(0.2f, 0.15f, 0f))
            b.cylinder(0.25f, 0.02f, 0x111111, Vector3(0f, 0.06f, 0f))
            half = Vector3(0.3f, 0.2f, 0.3f)
        }
        "typewriter" -> {
            b.box(0.6f, 0.2f, 0.5f, METAL)
            b.cylinder(0.25f, 0.25f, 0x111111, Vector3(0f, 0.2f, 0.05f))
            half = Vector3(0.3f, 0.2f, 0.25f)
        }
        "telegraph" -> {
            b.box(0.4f, 0.3f, 0.3f, DARK_WOOD)
            b.cylinder(0.05f, 0.2f, BRASS, Vector3(0f, 0.2f, 0f))
            half = Vector3(0.2f, 0.2f, 0.15f)
        }
        "vintage_radio" -> {
            b.box(0.6f, 0.4f, 0.3f, WOOD)
            b.cylinder(0.05f, 0.1f, BRASS, Vector3(-0.2f, 0.2f, 0.16f))
            b.cylinder(0.05f, 0.1f, BRASS, Vector3(0f, 0.2f, 0.16f))
            b.cylinder(0.05f, 0.1f, BRASS, Vector3(0.2f, 0.2f, 0.16f))
            half = Vector3(0.3f, 0.2f, 0.15f)
        }
        "rotary_phone" -> {
            b.box(0.3f, 0.15f, 0.4f, 0x222222)
            b.cylinder(0.1f, 0.04f, 0x111111, Vector3(0f, 0.1f, 0.1f))
            half = Vector3(0.15f, 0.1f, 0.2f)
        }
        "ledger" -> {
            b.box(0.4f, 0.05f, 0.6f, DARK_WOOD)
            half = Vector3(0.2f, 0.03f, 0.3f)
        }
        "parchment" -> {
            b.box(0.4f, 0.01f, 0.6f, PAPER)
            half = Vector3(0.2f, 0.005f, 0.3f)
        }
        "scroll" -> {
            b.cylinder(0.05f, 0.5f, PAPER)
            half = Vector3(0.05f, 0.05f, 0.25f)
        }
        "globe" -> {
            b.sphere(0.3f, 0x3366CC, Vector3(0f, 0.3f, 0f))
            b.cylinder(0.05f, 0.3f, WOOD)
            half = Vector3(0.3f, 0.45f, 0.3f)
        }
        "telescope" -> {
            b.cylinder(0.1f, 1f, BRASS)
            b.cylinder(0.05f, 0.3f, WOOD, Vector3(0f, -0.5f, 0.3f))
            half = Vector3(0.1f, 0.5f, 0.5f)
        }
        "sextant" -> {
            b.cylinder(0.3f, 0.05f, BRASS)
            half = Vector3(0.3f, 0.3f, 0.05f)
        }
        "hourglass" -> {
            b.cylinder(0.15f, 0.4f, WOOD)
            b.cylinder(0.15f, 0.4f, WOOD)
            half = Vector3(0.15f, 0.2f, 0.15f)
        }
        "pocket_watch" -> {
            b.cylinder(0.1f, 0.05f, BRASS)
            half = Vector3(0.1f, 0.05f, 0.1f)
        }
        "compass" -> {
            b.cylinder(0.1f, 0.05f, BRASS)
            half = Vector3(0.1f, 0.05f, 0.1f)
        }
        "book" -> {
            b.box(0.3f, 0.1f, 0.4f, 0x4A2C17)
            half = Vector3(0.15f, 0.05f, 0.2f)
        }
        "newspaper" -> {
            b.box(0.4f, 0.01f, 0.6f, PAPER)
            half = Vector3(0.2f, 0.005f, 0.3f)
        }
        "telegram" -> {
            b.box(0.3f, 0.01f, 0.2f, PAPER)
            half = Vector3(0.15f, 0.005f, 0.1f)
        }
        "map" -> {
            b.box(0.5f, 0.01f, 0.7f, 0xC7B377)
            half = Vector3(0.25f, 0.005f, 0.35f)
        }
        "photograph" -> {
            b.box(0.3f, 0.02f, 0.4f, 0xD4C4A8)
            half = Vector3(0.15f, 0.01f, 0.2f)
        }
        "letter" -> {
            b.box(0.3f, 0.01f, 0.4f, PAPER)
            half = Vector3(0.15f, 0.005f, 0.2f)
        }
        "journal" -> {
            b.box(0.3f, 0.1f, 0.4f, DARK_WOOD)
            half = Vector3(0.15f, 0.05f, 0.2f)
        }
        "bottle" -> {
            b.cylinder(0.1f, 0.4f, 0x3A4A2A)
            half = Vector3(0.1f, 0.2f, 0.1f)
        }
        "vase" -> {
            b.cylinder(0.15f, 0.5f, 0x8A4A3A)
            half = Vector3(0.15f, 0.25f, 0.15f)
        }
        "painting" -> {
            b.box(1.5f, 1f, 0.05f, 0x7A5A3A, Vector3(0f, 1f, 0f))
            half = Vector3(0.75f, 0.5f, 0.025f)
        }
        "mirror" -> {
            b.box(0.8f, 1.2f, 0.05f, 0xAAB8C0, Vector3(0f, 1f, 0f))
            half = Vector3(0.4f, 0.6f, 0.025f)
        }
        "curtain" -> {
            b.box(1.5f, 2.5f, 0.05f, 0x6A3A4A, Vector3(0f, 1f, 0f))
            half = Vector3(0.75f, 1.25f, 0.025f)
        }
        "rug" -> {
            b.box(2f, 0.02f, 3f, 0x8A4A2A, Vector3(0f, -1.4f, 0f))
            half = Vector3(1f, 0.01f, 1.5f)
        }
        "statue" -> {
            b.cylinder(0.3f, 1.5f, STONE)
            b.sphere(0.2f, STONE, Vector3(0f, 0.85f, 0f))
            half = Vector3(0.3f, 1f, 0.3f)
        }
        "bust" -> {
            b.cylinder(0.25f, 0.4f, STONE)
            b.sphere(0.2f, STONE, Vector3(0f, 0.4f, 0f))
            half = Vector3(0.25f, 0.5f, 0.25f)
        }
        "weapon" -> {
            b.cylinder(0.02f, 1f, METAL)
            b.box(0.1f, 0.1f, 0.05f, WOOD, Vector3(0f, 0.5f, 0f))
            half = Vector3(0.1f, 0.5f, 0.05f)
        }
        "chalice" -> {
            b.cylinder(0.1f, 0.3f, BRASS)
            b.cylinder(0.05f, 0.05f, BRASS, Vector3(0f, -0.15f, 0f))
            half = Vector3(0.1f, 0.2f, 0.1f)
        }
        "weapon_rack" -> {
            b.box(1f, 1.5f, 0.1f, DARK_WOOD)
            b.cylinder(0.02f, 0.8f, METAL)
            b.cylinder(0.02f, 0.8f, METAL, Vector3(-0.3f, 0f, 0f))
            b.cylinder(0.02f, 0.8f, METAL, Vector3(0.3f, 0f, 0f))
            half = Vector3(0.5f, 0.8f, 0.05f)
        }
        "bookshelf" -> {
            b.box(2f, 3f, 0.4f, DARK_WOOD, Vector3(0f, 1f, 0f))
            b.box(1.8f, 0.05f, 0.4f, WOOD, Vector3(0f, 0.5f, 0f))
            b.box(1.8f, 0.05f, 0.4f, WOOD, Vector3(0f, 1.5f, 0f))
            b.box(1.8f, 0.05f, 0.4f, WOOD, Vector3(0f, 2.5f, 0f))
            half = Vector3(1f, 1.5f, 0.2f)
        }
        else -> {
            // Unknown prop — small grey cube so the scene still composes.
            b.box(0.4f, 0.4f, 0.4f, METAL)
            half = Vector3(0.2f, 0.2f, 0.2f)
        }
    }

    return PropShape(kind, b.parts.toList(), half.times(scale))
}

/** Prop categories mirror packages/backend/convex/props.ts. */
object PropCategories {
    private val ROOM = setOf("floor", "wall", "ceiling", "doorway", "window", "fireplace")
    private val FURNITURE = setOf("desk", "chair", "bed", "table", "shelf", "cabinet", "sofa")
    private val ERA = setOf(
        "candle", "lantern", "oil_lamp", "gramophone", "typewriter", "telegraph",
        "vintage_radio", "rotary_phone", "ledger", "parchment", "scroll", "globe",
        "telescope", "sextant", "hourglass", "pocket_watch", "compass",
    )
    private val DOC = setOf("book", "newspaper", "telegram", "map", "photograph", "letter", "journal")
    private val OBJECT = setOf(
        "bottle", "vase", "painting", "mirror", "curtain", "rug", "statue", "bust",
        "weapon", "chalice", "weapon_rack", "bookshelf",
    )

    val ALL_KINDS: Set<String> = ROOM + FURNITURE + ERA + DOC + OBJECT

    fun isKnown(kind: String): Boolean = kind in ALL_KINDS
    fun isRoom(kind: String): Boolean = kind in ROOM
    fun isFurniture(kind: String): Boolean = kind in FURNITURE
    fun isEra(kind: String): Boolean = kind in ERA
    fun isDoc(kind: String): Boolean = kind in DOC
    fun isObject(kind: String): Boolean = kind in OBJECT
}
