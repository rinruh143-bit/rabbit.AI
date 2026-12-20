package app.shilex.android.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import app.shilex.android.assistant.Emotion
import app.shilex.android.assistant.Phase
import app.shilex.android.data.OrbDesign
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class SpherePoint(val x: Float, val y: Float, val z: Float, val layerBias: Float, val idx: Int)

/** Pure Fibonacci Sphere point cloud generator & 3D rotation math (unit-tested in RinAiTest). */
object FibonacciSphere {
    val GOLDEN_ANGLE: Double = PI * (3.0 - sqrt(5.0))

    fun points(count: Int): List<SpherePoint> {
        val safeCount = count.coerceAtLeast(1)
        return List(safeCount) { i ->
            val t = (i + 0.5) / safeCount
            val phi = acos(1.0 - 2.0 * t)
            val theta = GOLDEN_ANGLE * i
            val sinPhi = sin(phi)
            SpherePoint(
                x = (sinPhi * cos(theta)).toFloat(),
                y = (sinPhi * sin(theta)).toFloat(),
                z = cos(phi).toFloat(),
                layerBias = (i % 7) / 6f,
                idx = i,
            )
        }
    }

    fun rotateAndProject(point: SpherePoint, yawRad: Float, pitchRad: Float): Triple<Float, Float, Float> {
        val cosY = cos(yawRad)
        val sinY = sin(yawRad)
        val cosX = cos(pitchRad)
        val sinX = sin(pitchRad)

        val x1 = point.x * cosY + point.z * sinY
        val z1 = -point.x * sinY + point.z * cosY
        val y2 = point.y * cosX - z1 * sinX
        val z2 = point.y * sinX + z1 * cosX
        return Triple(x1, y2, z2)
    }
}

/**
 * Interactive Touch-Rotatable 3D Particle ORB Visualizer supporting 23 customizable designs:
 * - Touch-drag anywhere on the orb to manually rotate X/Y with smooth momentum inertia
 * - Includes the precision 700-dot Monochrome Fibonacci Sphere (`OrbDesign.MONOCHROME_SPHERE`)
 *   with zero glow/gradients and pure high-contrast monochrome dots
 * - Reacts dynamically to voice audio [level], active [Phase], and [Emotion]
 */
@Composable
fun ParticleOrb(
    phase: Phase,
    emotion: Emotion,
    level: Float = 0f,
    animationsEnabled: Boolean = true,
    orbDesign: OrbDesign = OrbDesign.COSMIC_SPHERE,
    lowEndSmoothMode: Boolean = false,
    interactiveRotation: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val isDarkBg = RinGlass.isDark
    val isMonochromeSphere = orbDesign == OrbDesign.MONOCHROME_SPHERE

    val emotionTint = Color(emotion.glowColorHex)
    val basePrimary = when {
        isMonochromeSphere && !isDarkBg -> Color(0xFF000000)
        isMonochromeSphere -> Color(0xFFFFFFFF)
        else -> Color(orbDesign.primaryHex)
    }
    val baseSecondary = when {
        isMonochromeSphere -> Color(0xFF808080)
        else -> Color(orbDesign.secondaryHex)
    }
    val primary = if (isMonochromeSphere || phase == Phase.Off) basePrimary else lerp(basePrimary, emotionTint, 0.28f)
    val secondary = if (isMonochromeSphere || phase == Phase.Off) baseSecondary else lerp(baseSecondary, emotionTint, 0.35f)

    val smoothVoice by animateFloatAsState(
        targetValue = level.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "particle_voice",
    )
    val energy by animateFloatAsState(
        targetValue = when (phase) {
            Phase.Off -> 0.14f
            Phase.Connecting -> 0.56f
            Phase.Listening -> 0.72f
            Phase.Speaking -> 1.0f
        },
        animationSpec = tween(420),
        label = "particle_energy",
    )

    // Real frame-driven auto rotation + interactive touch-drag offset & inertia
    var autoYaw by remember { mutableFloatStateOf(0.35f) }
    var pulsePhase by remember { mutableFloatStateOf(0f) }
    var manualYaw by remember { mutableFloatStateOf(0f) }
    var manualPitch by remember { mutableFloatStateOf(0.28f) }
    var velYaw by remember { mutableFloatStateOf(0f) }
    var velPitch by remember { mutableFloatStateOf(0f) }

    val targetAngularSpeed = when (phase) {
        Phase.Off -> 0.28f // ~16 deg/sec
        Phase.Listening -> 0.58f // ~33 deg/sec
        Phase.Connecting -> 1.55f // ~89 deg/sec thinking spin
        Phase.Speaking -> 1.05f // ~60 deg/sec
    } * when {
        orbDesign == OrbDesign.GALAXY_VORTEX -> 1.35f
        lowEndSmoothMode -> 0.85f
        else -> 1.0f
    }

    LaunchedEffect(animationsEnabled, phase, orbDesign, lowEndSmoothMode) {
        if (!animationsEnabled) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    autoYaw = (autoYaw + targetAngularSpeed * dt) % (2f * PI.toFloat())
                    pulsePhase = (pulsePhase + dt * if (phase == Phase.Connecting) 1.25f else 0.5f) % 1f
                    if (abs(velYaw) > 0.001f || abs(velPitch) > 0.001f) {
                        manualYaw += velYaw * dt
                        manualPitch = (manualPitch + velPitch * dt).coerceIn(-1.45f, 1.45f)
                        velYaw *= 0.93f
                        velPitch *= 0.93f
                    }
                }
                lastNanos = nanos
            }
        }
    }

    val pointCount = when {
        isMonochromeSphere && lowEndSmoothMode -> 350
        isMonochromeSphere -> 700
        lowEndSmoothMode -> 130
        else -> 340
    }
    val points = remember(pointCount) { FibonacciSphere.points(pointCount) }

    val dragModifier = if (interactiveRotation) {
        modifier.pointerInput(Unit) {
            detectDragGestures(
                onDrag = { change, dragAmount ->
                    change.consume()
                    val sensitivity = 0.0085f
                    manualYaw += dragAmount.x * sensitivity
                    manualPitch = (manualPitch + dragAmount.y * sensitivity).coerceIn(-1.45f, 1.45f)
                    velYaw = dragAmount.x * 0.25f
                    velPitch = dragAmount.y * 0.25f
                },
            )
        }
    } else {
        modifier
    }

    Canvas(dragModifier) {
        val c = center
        val heartBeat = if (orbDesign == OrbDesign.CRIMSON_HEART) 0.045f * sin(pulsePhase * 4f * PI.toFloat()) else 0f
        val listeningBreath = if (phase == Phase.Listening) 0.032f * sin(pulsePhase * 2f * PI.toFloat()) else 0f
        val baseFraction = if (isMonochromeSphere) 0.36f else 0.34f
        val sphereRadius = size.minDimension * baseFraction *
            (1f + (if (isMonochromeSphere) 0.11f else 0.09f) * smoothVoice + heartBeat + listeningBreath)

        // 1. Ambient Core Halo (intentionally skipped for crisp pure-monochrome 700-dot sphere)
        if (!isMonochromeSphere) {
            val haloAlpha = when (orbDesign) {
                OrbDesign.OBSIDIAN_ECLIPSE -> 0.16f + 0.18f * energy
                OrbDesign.HYPER_NOVA -> 0.34f + 0.25f * smoothVoice
                else -> 0.22f + 0.18f * energy + 0.22f * smoothVoice
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = haloAlpha.coerceIn(0f, 0.85f)),
                        secondary.copy(alpha = (0.12f + 0.12f * energy).coerceIn(0f, 0.6f)),
                        Color.Transparent,
                    ),
                    center = c,
                    radius = sphereRadius * 1.65f,
                ),
                radius = sphereRadius * 1.65f,
                center = c,
            )
        }

        // 2. Design-Specific Geometry Layer
        when (orbDesign) {
            OrbDesign.VELVET_RING -> {
                rotate(degrees = 22f + Math.toDegrees(manualPitch.toDouble()).toFloat() * 0.25f, pivot = c) {
                    drawOval(
                        color = secondary.copy(alpha = 0.42f + 0.25f * smoothVoice),
                        topLeft = Offset(c.x - sphereRadius * 1.48f, c.y - sphereRadius * 0.38f),
                        size = Size(sphereRadius * 2.96f, sphereRadius * 0.76f),
                        style = Stroke(width = (2.2f + 1.5f * smoothVoice) * density),
                    )
                }
            }
            OrbDesign.CYBER_PULSE, OrbDesign.HOLOGRAM_GRID, OrbDesign.QUANTUM_CUBE -> {
                for (r in 1..3) {
                    val f = r / 3f
                    drawCircle(
                        color = primary.copy(alpha = 0.15f + 0.12f * f),
                        radius = sphereRadius * (0.45f + 0.22f * r + 0.05f * smoothVoice),
                        center = c,
                        style = Stroke(width = 1.1f * density),
                    )
                }
            }
            OrbDesign.OBSIDIAN_ECLIPSE -> {
                drawCircle(color = Color(0xFF06060A), radius = sphereRadius * 0.76f, center = c)
                drawCircle(
                    color = primary.copy(alpha = 0.70f + 0.25f * smoothVoice),
                    radius = sphereRadius * 0.78f,
                    center = c,
                    style = Stroke(width = 3.2f * density),
                )
            }
            OrbDesign.SOLAR_FLARE, OrbDesign.HYPER_NOVA, OrbDesign.SUNSET_EMBER -> {
                val rays = if (lowEndSmoothMode) 8 else 16
                for (r in 0 until rays) {
                    val ang = autoYaw * 0.5f + manualYaw + r * (2f * PI.toFloat() / rays)
                    val len = sphereRadius * (1.05f + 0.24f * smoothVoice + 0.08f * sin(pulsePhase * 6.28f + r))
                    drawLine(
                        color = lerp(primary, secondary, (r % 3) / 2f).copy(alpha = 0.36f + 0.3f * energy),
                        start = Offset(c.x + cos(ang) * sphereRadius * 0.85f, c.y + sin(ang) * sphereRadius * 0.85f),
                        end = Offset(c.x + cos(ang) * len, c.y + sin(ang) * len),
                        strokeWidth = 1.6f * density,
                    )
                }
            }
            else -> Unit
        }

        // 3. Concentric Reacting Sonar Rings (omitted in Monochrome Sphere mode for pure dot clarity)
        if (!isMonochromeSphere) {
            if (phase != Phase.Off && animationsEnabled) {
                val ringAlpha = (0.36f + 0.36f * smoothVoice) * (1f - pulsePhase * 0.68f)
                val ringR = sphereRadius * (1.06f + 0.28f * pulsePhase + 0.14f * smoothVoice)
                drawCircle(
                    color = lerp(primary, secondary, pulsePhase).copy(alpha = ringAlpha.coerceIn(0f, 1f)),
                    radius = ringR,
                    center = c,
                    style = Stroke(width = 2.0f * density),
                )
                if (!lowEndSmoothMode && (phase == Phase.Speaking || phase == Phase.Listening)) {
                    val ring2Progress = (pulsePhase + 0.5f) % 1f
                    drawCircle(
                        color = primary.copy(alpha = (0.28f * (1f - ring2Progress)).coerceIn(0f, 1f)),
                        radius = sphereRadius * (1.04f + 0.26f * ring2Progress),
                        center = c,
                        style = Stroke(width = 1.4f * density),
                    )
                }
            } else {
                drawCircle(
                    color = primary.copy(alpha = 0.20f),
                    radius = sphereRadius * 1.07f,
                    center = c,
                    style = Stroke(width = 1.2f * density),
                )
            }
        }

        // 4. 3D Particle Point Cloud Transformation with Hand-Drag Pitch & Yaw
        val yaw = autoYaw + manualYaw
        val pitch = manualPitch + 0.10f * sin(autoYaw * 0.5f)
        val breath = when {
            isMonochromeSphere && phase == Phase.Speaking -> 0.07f * smoothVoice
            isMonochromeSphere && phase == Phase.Listening -> 0.025f
            phase == Phase.Off -> 0.01f
            else -> 0.055f * smoothVoice + 0.025f * energy
        }

        points.forEach { p ->
            val twist = if (!isMonochromeSphere && (orbDesign == OrbDesign.GALAXY_VORTEX || orbDesign == OrbDesign.PLASMA_WAVE)) {
                p.y * 0.9f
            } else {
                0f
            }
            val twistedPoint = if (twist != 0f) {
                val cosT = cos(twist); val sinT = sin(twist)
                p.copy(x = p.x * cosT - p.z * sinT, z = p.x * sinT + p.z * cosT)
            } else {
                p
            }

            val (x1, y2, z2) = FibonacciSphere.rotateAndProject(twistedPoint, yaw, pitch)

            val ripple = when {
                isMonochromeSphere -> sin(p.idx * 0.35f + pulsePhase * 6.28f)
                orbDesign == OrbDesign.PLASMA_WAVE || orbDesign == OrbDesign.OCEAN_TIDE -> sin(p.x * 5f + pulsePhase * 6.28f)
                orbDesign == OrbDesign.ELECTRIC_ARC -> abs(sin(p.idx * 0.7f + pulsePhase * 9f))
                orbDesign == OrbDesign.QUANTUM_CUBE -> if (p.idx % 3 == 0) 1.12f else 0.92f
                else -> sin(p.layerBias * 6.28f + pulsePhase * 6.28f)
            }
            val wave = 1f + breath * ripple
            val depth = ((z2 + 1f) * 0.5f).coerceIn(0f, 1f)
            val persp = if (isMonochromeSphere) (0.85f + 0.20f * depth) else (0.82f + 0.26f * depth)
            val sx = c.x + x1 * sphereRadius * wave * persp
            val sy = c.y + y2 * sphereRadius * wave * persp

            val baseDot = when {
                isMonochromeSphere -> if (z2 >= 0f) 1.75f + 0.65f * depth else 0.95f + 0.45f * depth
                orbDesign == OrbDesign.CRYSTAL_PRISM || orbDesign == OrbDesign.STARDUST_HALO -> if (p.idx % 5 == 0) 2.6f else 1.2f
                orbDesign == OrbDesign.SAKURA_ORBIT || orbDesign == OrbDesign.ROSE_QUARTZ -> 1.4f + 2.1f * depth
                else -> 1.1f + 1.9f * depth
            }
            val dotSize = (baseDot + (if (isMonochromeSphere) 0.95f else 1.15f) * smoothVoice * depth) * density
            val alpha = if (isMonochromeSphere) {
                (0.18f + 0.82f * depth).coerceIn(0.14f, 1f)
            } else {
                (0.14f + 0.84f * depth * depth).coerceIn(0.10f, 1f)
            }
            val dotColor = if (isMonochromeSphere) {
                lerp(secondary, primary, depth).copy(alpha = alpha)
            } else {
                lerp(secondary, primary, (p.layerBias * 0.65f + depth * 0.35f).coerceIn(0f, 1f))
                    .copy(alpha = alpha)
            }

            drawCircle(
                color = dotColor,
                radius = dotSize,
                center = Offset(sx, sy),
            )
        }
    }
}
