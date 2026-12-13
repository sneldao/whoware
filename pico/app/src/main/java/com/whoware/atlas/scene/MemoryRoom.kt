package com.whoware.atlas.scene

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.DirectionalLightComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.HoverEffectComponent
import com.pico.spatial.core.ecs.ImageBasedLightComponent
import com.pico.spatial.core.ecs.ImageBasedLightReceiverComponent
import com.pico.spatial.core.ecs.ImageBasedLightSource
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.PointLightComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

/**
 * Scene-lifetime registry for the primitive meshes and PBR materials used by
 * [MemoryRoom]. Repeated geometry/material definitions are created once.
 */
class SceneResources {
    private val meshes = HashMap<String, MeshResource>()
    private val materials = HashMap<String, Material>()

    fun meshFor(spec: MeshSpec): MeshResource {
        val key = when (spec) {
            is MeshSpec.Box -> "box|${spec.size.x}|${spec.size.y}|${spec.size.z}|${spec.cornerRadius}"
            is MeshSpec.Sphere -> "sphere|${spec.radius}"
            is MeshSpec.Cylinder -> "cyl|${spec.height}|${spec.radius}"
            is MeshSpec.Cone -> "cone|${spec.height}|${spec.radius}"
            is MeshSpec.Capsule -> "caps|${spec.height}|${spec.radius}"
            is MeshSpec.Torus -> "torus|${spec.outerRadius}|${spec.innerRadius}"
            is MeshSpec.Plane -> "plane|${spec.width}|${spec.height}"
        }
        return meshes.getOrPut(key) { createMesh(spec) }
    }

    fun materialFor(
        color: Int,
        emissiveColor: Int?,
        emissiveIntensity: Float,
    ): Material {
        val key = "$color|${emissiveColor ?: 0}|$emissiveIntensity"
        return materials.getOrPut(key) {
            PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(hexColor(color))
                setRoughness(PROP_ROUGHNESS)
                setMetallic(PROP_METALLIC)
                if (emissiveColor != null && emissiveIntensity > 0f) {
                    val e = hexColor(emissiveColor)
                    setEmissiveColor(
                        Color4(e.red * emissiveIntensity, e.green * emissiveIntensity,
                            e.blue * emissiveIntensity, 1f)
                    )
                }
            }
        }
    }

    private fun createMesh(spec: MeshSpec): MeshResource = when (spec) {
        is MeshSpec.Box -> MeshResource.createBox(spec.size, spec.cornerRadius)
        is MeshSpec.Sphere -> MeshResource.createSphere(spec.radius)
        is MeshSpec.Cylinder -> MeshResource.createCylinder(spec.height, spec.radius)
        is MeshSpec.Cone -> MeshResource.createCone(spec.height, spec.radius)
        is MeshSpec.Capsule -> MeshResource.createCapsule(spec.height, spec.radius)
        is MeshSpec.Torus -> MeshResource.createTorus(spec.outerRadius, spec.innerRadius)
        is MeshSpec.Plane -> MeshResource.createPlane(spec.width, spec.height)
    }
}

/** Approximate bounding-sphere radius (meters) for a primitive part. */
private fun MeshSpec.boundingRadius(): Float = when (this) {
    is MeshSpec.Box ->
        kotlin.math.sqrt(size.x * size.x + size.y * size.y + size.z * size.z) / 2f
    is MeshSpec.Sphere -> radius
    is MeshSpec.Cylinder -> kotlin.math.sqrt(radius * radius + (height / 2f) * (height / 2f))
    is MeshSpec.Cone -> kotlin.math.sqrt(radius * radius + (height / 2f) * (height / 2f))
    is MeshSpec.Capsule -> radius + height / 2f
    is MeshSpec.Torus -> outerRadius + innerRadius
    is MeshSpec.Plane -> kotlin.math.sqrt(width * width + height * height) / 2f
}

/**
 * A built whoware memory room: `placementOwner` (identity) ->
 * `fittedSceneRoot` -> room props + lighting rig, per the scene-builder
 * hierarchy contract. Destroy via [destroy] when the owning SpatialView
 * leaves composition.
 */
class MemoryRoom private constructor(
    private val placementOwner: Entity,
) {
    /** Maps scene prop id -> root entity, for inspection/highlight lookups. */
    val propEntities = HashMap<String, Entity>()

    fun destroy() {
        placementOwner.destroy()
    }

    companion object {
        private const val PROP_NAME_PREFIX = "prop_"
        private const val IBL_INTENSITY_EXPONENT = 4f
        private const val KEY_LIGHT_DEGREES_PER_UNIT = 1000f

        /**
         * Walks up from a gesture hit entity to the nearest ancestor named
         * `prop_<id>` and returns the scene prop id, or null for non-prop hits.
         */
        fun findPropId(entity: Entity): String? {
            var current: Entity? = entity
            while (current != null) {
                val name = current.getName()
                if (name.startsWith(PROP_NAME_PREFIX)) {
                    return name.removePrefix(PROP_NAME_PREFIX)
                }
                current = current.getParent()
            }
            return null
        }

        fun build(
            content: SpatialViewContent,
            scene: WhowareScene,
            resources: SceneResources = SceneResources(),
        ): MemoryRoom {
            val placementOwner = Entity()
            val fittedSceneRoot = Entity()
            placementOwner.addChild(fittedSceneRoot)
            content.addEntity(placementOwner)

            val room = MemoryRoom(placementOwner)

            // Image-based ambient: a generated warm equirect gradient so
            // surfaces not hit by the key/fill lights still read as a room.
            val iblEntity = Entity()
            iblEntity.components.set(
                ImageBasedLightComponent(
                    ImageBasedLightSource.Single(warmEnvironmentTexture()),
                    IBL_INTENSITY_EXPONENT,
                )
            )
            fittedSceneRoot.addChild(iblEntity)

            for (prop in scene.props) {
                val propRoot = Entity()
                propRoot.setName("$PROP_NAME_PREFIX${prop.id}")
                val transform = TransformComponent()
                transform.position = Vector3(
                    prop.position[0], prop.position[1], prop.position[2]
                )
                transform.setEulerAngles(
                    EulerAngles(prop.rotationDeg[0], prop.rotationDeg[1], prop.rotationDeg[2])
                )
                propRoot.components.set(transform)
                fittedSceneRoot.addChild(propRoot)
                room.propEntities[prop.id] = propRoot

                val shape = buildPropShape(prop.kind, prop.scale)
                val clue = prop.clueLabel?.let { label ->
                    scene.clues.firstOrNull { it.label == label }
                }

                for (part in shape.parts) {
                    val partEntity = Entity()
                    partEntity.components.set(
                        ModelComponent(
                            resources.meshFor(part.mesh),
                            resources.materialFor(part.color, part.emissiveColor,
                                part.emissiveIntensity)
                        )
                    )
                    val partTransform = TransformComponent()
                    partTransform.position = part.offset
                    partEntity.components.set(partTransform)
                    propRoot.addChild(partEntity)

                    partEntity.components.set(
                        ImageBasedLightReceiverComponent(iblEntity)
                    )

                    if (clue != null) {
                        partEntity.components.set(InteractableComponent())
                        partEntity.components.set(HoverEffectComponent())
                        partEntity.components.set(
                            CollisionComponent(
                                collisionShape = listOf(
                                    ShapeResource.createSphere(
                                        part.mesh.boundingRadius() * 1.15f
                                    )
                                ),
                                physicsMaterial = PhysicsMaterialResource(),
                            )
                        )
                    }
                }
            }

            addLighting(fittedSceneRoot, scene.lighting)
            return room
        }

        private fun addLighting(root: Entity, lighting: SceneLighting) {
            // Key light: warm key from front-right-top, matching the web
            // lighting-rig (position 5,6,4 -> origin). Direction assumed to be
            // the entity's -Z forward; tune on device if it reads backwards.
            val key = Entity()
            key.components.set(
                DirectionalLightComponent(
                    hexColor(parseHex(lighting.keyColor)),
                    lighting.keyIntensity * KEY_LIGHT_DEGREES_PER_UNIT,
                )
            )
            val keyTransform = TransformComponent()
            keyTransform.setEulerAngles(EulerAngles(-44f, 34f, 0f))
            key.components.set(keyTransform)
            root.addChild(key)

            // Fill light: cool fill from front-left.
            val fill = Entity()
            fill.components.set(
                DirectionalLightComponent(
                    hexColor(parseHex(lighting.fillColor)),
                    lighting.fillIntensity * KEY_LIGHT_DEGREES_PER_UNIT,
                )
            )
            val fillTransform = TransformComponent()
            fillTransform.setEulerAngles(EulerAngles(-18f, -48f, 0f))
            fill.components.set(fillTransform)
            root.addChild(fill)

            // Fireplace practical: warm point light low near the hearth.
            val hearth = Entity()
            hearth.components.set(
                PointLightComponent(Color4(1f, 0.55f, 0.25f, 1f), 150f, 5f)
            )
            val hearthTransform = TransformComponent()
            hearthTransform.position = Vector3(-3.2f, -0.6f, -4.0f)
            hearth.components.set(hearthTransform)
            root.addChild(hearth)
        }

        private fun parseHex(hex: String): Int =
            hex.removePrefix("#").toIntOrNull(16) ?: 0xFFFFFF

        /**
         * 64x32 equirect gradient: warm horizon band, cool dark zenith,
         * near-black floor — a cheap studio-HDRI stand-in for IBL.
         */
        private fun warmEnvironmentTexture(): TextureResource {
            val w = 64
            val h = 32
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val top = intArrayOf(
                Color.rgb(0x14, 0x10, 0x0C),   // zenith: warm near-black
                Color.rgb(0x2A, 0x1E, 0x14),
                Color.rgb(0x6A, 0x4A, 0x30),   // horizon: lamplight amber
                Color.rgb(0x3A, 0x2A, 0x1C),
                Color.rgb(0x10, 0x0C, 0x08),   // nadir: floor dark
            )
            val positions = floatArrayOf(0f, 0.45f, 0.52f, 0.6f, 1f)
            val paint = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h.toFloat(),
                    top, positions, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
            return TextureResource.create(bitmap)
        }
    }
}
