package com.example.game.render3d

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * High-detail pre-baked organic 3D VBO builders for Humans, Birds, Fish, and Aquatic/Mythic species.
 * All builders output normalized static PrimitiveMesh VBOs with outward CCW winding and computed surface normals.
 */
object World3DOrganicMeshes {

    private fun clamp01(v: Float): Float = v.coerceIn(0f, 1f)

    /**
     * Adds a triangle with computed outward geometric normal and per-vertex color/material.
     */
    private fun addTriCalc(
        acc: MeshAccumulator,
        x1: Float, y1: Float, z1: Float, u1: Float, v1: Float,
        x2: Float, y2: Float, z2: Float, u2: Float, v2: Float,
        x3: Float, y3: Float, z3: Float, u3: Float, v3: Float,
        r: Float, g: Float, b: Float, mat: Float
    ) {
        val ux = x2 - x1; val uy = y2 - y1; val uz = z2 - z1
        val vx = x3 - x1; val vy = y3 - y1; val vz = z3 - z1
        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        val len = sqrt3(nx, ny, nz)
        if (len > 1e-6f) {
            nx /= len; ny /= len; nz /= len
        } else {
            nx = 0f; ny = 1f; nz = 0f
        }
        acc.addTriFull(
            x1, y1, z1, nx, ny, nz, u1, v1,
            x2, y2, z2, nx, ny, nz, u2, v2,
            x3, y3, z3, nx, ny, nz, u3, v3,
            r, g, b, mat
        )
    }

    private fun sqrt3(x: Float, y: Float, z: Float): Float =
        kotlin.math.sqrt(x * x + y * y + z * z)

    /**
     * Helper to build a smooth outward-wound grid surface `(rings+1) x (slices+1)` with smooth central-difference normals.
     * Caller provides vertex position `(i, j) -> FloatArray(3)` and vertex color shade `(i, j) -> FloatArray(3)`.
     * Winding ensures `(pos(i+1,j) - pos(i,j)) x (pos(i,j+1) - pos(i,j))` points outward when `flipWinding = false`.
     */
    private inline fun buildSmoothGrid(
        acc: MeshAccumulator,
        rings: Int,
        slices: Int,
        mat: Float,
        flipWinding: Boolean = false,
        crossinline posAt: (i: Int, j: Int, out: FloatArray) -> Unit,
        crossinline shadeAt: (i: Int, j: Int, out: FloatArray) -> Unit
    ) {
        val stride = slices + 1
        val total = (rings + 1) * stride
        val px = FloatArray(total)
        val py = FloatArray(total)
        val pz = FloatArray(total)
        val cr = FloatArray(total)
        val cg = FloatArray(total)
        val cb = FloatArray(total)
        val nx = FloatArray(total)
        val ny = FloatArray(total)
        val nz = FloatArray(total)
        val tmpP = FloatArray(3)
        val tmpC = FloatArray(3)

        for (i in 0..rings) {
            for (j in 0..slices) {
                val idx = i * stride + j
                posAt(i, j, tmpP)
                shadeAt(i, j, tmpC)
                px[idx] = tmpP[0]; py[idx] = tmpP[1]; pz[idx] = tmpP[2]
                cr[idx] = tmpC[0]; cg[idx] = tmpC[1]; cb[idx] = tmpC[2]
            }
        }

        // Accumulate smooth vertex normals from quads
        for (i in 0 until rings) {
            for (j in 0 until slices) {
                val i00 = i * stride + j
                val i10 = (i + 1) * stride + j
                val i11 = (i + 1) * stride + (j + 1)
                val i01 = i * stride + (j + 1)

                val ax: Float; val ay: Float; val az: Float
                val bx: Float; val by: Float; val bz: Float
                if (!flipWinding) {
                    ax = px[i10] - px[i00]; ay = py[i10] - py[i00]; az = pz[i10] - pz[i00]
                    bx = px[i01] - px[i00]; by = py[i01] - py[i00]; bz = pz[i01] - pz[i00]
                } else {
                    ax = px[i01] - px[i00]; ay = py[i01] - py[i00]; az = pz[i01] - pz[i00]
                    bx = px[i10] - px[i00]; by = py[i10] - py[i00]; bz = pz[i10] - pz[i00]
                }
                val fnx = ay * bz - az * by
                val fny = az * bx - ax * bz
                val fnz = ax * by - ay * bx
                nx[i00] += fnx; ny[i00] += fny; nz[i00] += fnz
                nx[i10] += fnx; ny[i10] += fny; nz[i10] += fnz
                nx[i11] += fnx; ny[i11] += fny; nz[i11] += fnz
                nx[i01] += fnx; ny[i01] += fny; nz[i01] += fnz
            }
        }
        // Weld seam normals across j=0 and j=slices
        for (i in 0..rings) {
            val a = i * stride
            val b = i * stride + slices
            val sx = nx[a] + nx[b]; val sy = ny[a] + ny[b]; val sz = nz[a] + nz[b]
            nx[a] = sx; ny[a] = sy; nz[a] = sz
            nx[b] = sx; ny[b] = sy; nz[b] = sz
        }
        for (idx in 0 until total) {
            val len = sqrt3(nx[idx], ny[idx], nz[idx])
            if (len > 1e-6f) {
                nx[idx] /= len; ny[idx] /= len; nz[idx] /= len
            } else {
                ny[idx] = 1f
            }
        }

        for (i in 0 until rings) {
            val v0 = i.toFloat() / rings
            val v1 = (i + 1).toFloat() / rings
            for (j in 0 until slices) {
                val u0 = j.toFloat() / slices
                val u1 = (j + 1).toFloat() / slices
                val i00 = i * stride + j
                val i10 = (i + 1) * stride + j
                val i11 = (i + 1) * stride + (j + 1)
                val i01 = i * stride + (j + 1)
                val rAvg = (cr[i00] + cr[i10] + cr[i11] + cr[i01]) * 0.25f
                val gAvg = (cg[i00] + cg[i10] + cg[i11] + cg[i01]) * 0.25f
                val bAvg = (cb[i00] + cb[i10] + cb[i11] + cb[i01]) * 0.25f
                if (!flipWinding) {
                    acc.addTriFull(
                        px[i00], py[i00], pz[i00], nx[i00], ny[i00], nz[i00], u0, v0,
                        px[i10], py[i10], pz[i10], nx[i10], ny[i10], nz[i10], u0, v1,
                        px[i11], py[i11], pz[i11], nx[i11], ny[i11], nz[i11], u1, v1,
                        rAvg, gAvg, bAvg, mat
                    )
                    acc.addTriFull(
                        px[i00], py[i00], pz[i00], nx[i00], ny[i00], nz[i00], u0, v0,
                        px[i11], py[i11], pz[i11], nx[i11], ny[i11], nz[i11], u1, v1,
                        px[i01], py[i01], pz[i01], nx[i01], ny[i01], nz[i01], u1, v0,
                        rAvg, gAvg, bAvg, mat
                    )
                } else {
                    acc.addTriFull(
                        px[i00], py[i00], pz[i00], nx[i00], ny[i00], nz[i00], u0, v0,
                        px[i01], py[i01], pz[i01], nx[i01], ny[i01], nz[i01], u1, v0,
                        px[i11], py[i11], pz[i11], nx[i11], ny[i11], nz[i11], u1, v1,
                        rAvg, gAvg, bAvg, mat
                    )
                    acc.addTriFull(
                        px[i00], py[i00], pz[i00], nx[i00], ny[i00], nz[i00], u0, v0,
                        px[i11], py[i11], pz[i11], nx[i11], ny[i11], nz[i11], u1, v1,
                        px[i10], py[i10], pz[i10], nx[i10], ny[i10], nz[i10], u0, v1,
                        rAvg, gAvg, bAvg, mat
                    )
                }
            }
        }
    }

    // =========================================================================
    // 1. HUMANS (Head, Hair, Hand, Shoe, Tailored Torso, Tapered Limb)
    // =========================================================================

    /**
     * Anatomically sculpted human head (-0.5..+0.5, facing +Z):
     * eye socket recesses, brow ridge, cheekbones, jawline, tapered chin,
     * integrated nose bridge & nostrils, upper/lower lip contours, and sculpted side ears.
     */
    fun buildSculptedHumanHead(stacks: Int = 16, slices: Int = 24): PrimitiveMesh {
        val acc = MeshAccumulator(stacks * slices * 72 + 2400)
        // Base cranium + sculpted facial topography
        buildSmoothGrid(
            acc, stacks, slices, MatId.SKIN_ORGANIC, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / stacks // 0=chin, 1=crown
                val a = (2.0 * PI * j / slices).toFloat()
                val c = cos(a) // +1 right, -1 left
                val s = sin(a) // +1 front (+Z), -1 occiput (-Z)
                val y = -0.5f + t

                var rx = when {
                    t < 0.06f -> 0.015f + (t / 0.06f) * 0.225f
                    t < 0.28f -> 0.24f + ((t - 0.06f) / 0.22f) * 0.15f
                    t < 0.70f -> 0.39f + 0.035f * sin(((t - 0.28f) / 0.42f) * PI).toFloat()
                    else -> 0.415f * cos(((t - 0.70f) / 0.30f) * PI * 0.49).toFloat().coerceAtLeast(0.01f)
                }
                var rz = when {
                    t < 0.08f -> 0.018f + (t / 0.08f) * 0.282f
                    t < 0.32f -> 0.30f + ((t - 0.08f) / 0.24f) * 0.16f
                    t < 0.70f -> 0.465f + 0.02f * sin(((t - 0.32f) / 0.38f) * PI).toFloat()
                    else -> 0.465f * cos(((t - 0.70f) / 0.30f) * PI * 0.49).toFloat().coerceAtLeast(0.01f)
                }
                val zShift = when {
                    t < 0.30f -> (0.30f - t) * 0.11f
                    t > 0.74f -> -(t - 0.74f) * 0.14f
                    else -> 0f
                }

                // Squircle temple & jaw crispness
                val qx = sign(c) * abs(c).pow(0.88f)
                val qz = sign(s) * abs(s).pow(0.88f)

                var zSculpt = 0f
                var xSculpt = 0f
                if (s > 0.25f) {
                    // Zygomatic cheekbones (high front-sides)
                    val cheekY = kotlin.math.exp(-((t - 0.46f) / 0.09f).pow(2))
                    val cheekX = kotlin.math.exp(-((abs(c) - 0.52f) / 0.26f).pow(2))
                    zSculpt += 0.032f * cheekY * cheekX
                    xSculpt += sign(c) * 0.016f * cheekY * cheekX

                    // Orbital eye-socket hollow (t in 0.49..0.60, |c| around 0.36)
                    val eyeY = kotlin.math.exp(-((t - 0.545f) / 0.055f).pow(2))
                    val eyeX = kotlin.math.exp(-((abs(c) - 0.35f) / 0.16f).pow(2))
                    zSculpt -= 0.034f * eyeY * eyeX

                    // Brow ridge above sockets
                    val browY = kotlin.math.exp(-((t - 0.635f) / 0.045f).pow(2))
                    val browX = clamp01(1f - abs(c) / 0.78f)
                    zSculpt += 0.032f * browY * browX

                    // Integrated sculpted nose bridge + nasal tip + nostrils
                    val noseBridge = kotlin.math.exp(-((abs(c)) / 0.14f).pow(2))
                    val noseLen = when {
                        t in 0.36f..0.61f -> sin(((t - 0.36f) / 0.25f) * PI * 0.68).toFloat()
                        else -> 0f
                    }
                    zSculpt += 0.072f * noseBridge * noseLen
                    val nostrilFlare = kotlin.math.exp(-((t - 0.39f) / 0.04f).pow(2)) *
                        kotlin.math.exp(-((abs(c) - 0.15f) / 0.11f).pow(2))
                    zSculpt += 0.020f * nostrilFlare

                    // Mouth / upper & lower lip sculpt
                    val lipX = kotlin.math.exp(-((abs(c)) / 0.24f).pow(2))
                    val upperLip = kotlin.math.exp(-((t - 0.275f) / 0.025f).pow(2))
                    val lowerLip = kotlin.math.exp(-((t - 0.225f) / 0.026f).pow(2))
                    val lipPart = kotlin.math.exp(-((t - 0.250f) / 0.014f).pow(2))
                    zSculpt += (0.022f * upperLip + 0.019f * lowerLip - 0.012f * lipPart) * lipX

                    // Subtle chin cleft/projection
                    val chinY = kotlin.math.exp(-((t - 0.11f) / 0.055f).pow(2))
                    zSculpt += 0.022f * chinY * kotlin.math.exp(-((abs(c)) / 0.24f).pow(2))
                }
                // Ear pinna swell on sides (|c| > 0.90, t in 0.38..0.60, s slightly behind center)
                if (abs(c) > 0.85f && s in -0.35f..0.15f) {
                    val earY = kotlin.math.exp(-((t - 0.49f) / 0.11f).pow(2))
                    val earS = kotlin.math.exp(-((s + 0.10f) / 0.16f).pow(2))
                    rx += 0.044f * earY * earS
                }

                out[0] = rx * qx + xSculpt
                out[1] = y
                out[2] = rz * qz + zShift + zSculpt
            },
            shadeAt = { i, j, out ->
                val t = i.toFloat() / stacks
                val a = (2.0 * PI * j / slices).toFloat()
                val c = cos(a); val s = sin(a)
                // Warm natural facial skin variation (rosy cheeks/nose/ears, soft under-chin & socket AO)
                var r = 1.00f; var g = 0.99f; var b = 0.98f
                if (t < 0.12f) {
                    r *= 0.92f; g *= 0.90f; b *= 0.89f
                }
                if (s > 0.35f) {
                    val socketAo = kotlin.math.exp(-((t - 0.545f) / 0.05f).pow(2)) *
                        kotlin.math.exp(-((abs(c) - 0.35f) / 0.15f).pow(2))
                    val cheekWarm = kotlin.math.exp(-((t - 0.43f) / 0.08f).pow(2)) *
                        kotlin.math.exp(-((abs(c) - 0.50f) / 0.22f).pow(2))
                    val lipTint = kotlin.math.exp(-((t - 0.250f) / 0.032f).pow(2)) *
                        kotlin.math.exp(-((abs(c)) / 0.21f).pow(2))
                    r = (r - socketAo * 0.07f + cheekWarm * 0.04f).coerceIn(0.75f, 1.04f)
                    g = (g - socketAo * 0.08f - lipTint * 0.18f - cheekWarm * 0.02f).coerceIn(0.65f, 1.02f)
                    b = (b - socketAo * 0.08f - lipTint * 0.20f - cheekWarm * 0.03f).coerceIn(0.62f, 1.02f)
                }
                out[0] = r; out[1] = g; out[2] = b
            }
        )
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted multi-strand hair cap (-0.12..+0.55) with realistic parted crown, tapered nape, and temple sideburns.
     */
    fun buildSculptedHairCap(stacks: Int = 10, slices: Int = 20): PrimitiveMesh {
        val acc = MeshAccumulator(stacks * slices * 72)
        for (i in 0 until stacks) {
            val t0 = i.toFloat() / stacks
            val t1 = (i + 1).toFloat() / stacks
            val y0 = -0.14f + t0 * 0.69f
            val y1 = -0.14f + t1 * 0.69f
            fun radAt(t: Float): Float = when {
                t < 0.72f -> 0.45f + 0.065f * sin((t / 0.72f) * PI * 0.85).toFloat()
                else -> 0.485f * cos(((t - 0.72f) / 0.28f) * PI * 0.47).toFloat().coerceAtLeast(0.02f)
            }
            val r0 = radAt(t0); val r1 = radAt(t1)
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                val midSin = (s0 + s1) * 0.5f
                val midCos = (c0 + c1) * 0.5f
                // High swept temple & forehead hairline framing
                val hairlineY = 0.24f - 0.09f * abs(midCos)
                if (midSin > 0.22f && y0 < hairlineY) continue

                val strand0 = 1f + 0.028f * cos(a0 * 14f)
                val strand1 = 1f + 0.028f * cos(a1 * 14f)
                val qx0 = sign(c0) * abs(c0).pow(0.86f)
                val qz0 = sign(s0) * abs(s0).pow(0.86f)
                val qx1 = sign(c1) * abs(c1).pow(0.86f)
                val qz1 = sign(s1) * abs(s1).pow(0.86f)
                val shade = 0.90f + 0.10f * t0 + 0.05f * cos(a0 * 14f)

                addTriCalc(
                    acc,
                    r0 * strand0 * qx0, y0, r0 * strand0 * 1.08f * qz0, j.toFloat() / slices, t0,
                    r1 * strand0 * qx0, y1, r1 * strand0 * 1.08f * qz0, j.toFloat() / slices, t1,
                    r1 * strand1 * qx1, y1, r1 * strand1 * 1.08f * qz1, (j + 1).toFloat() / slices, t1,
                    shade, shade, shade, MatId.SKIN_ORGANIC
                )
                addTriCalc(
                    acc,
                    r0 * strand0 * qx0, y0, r0 * strand0 * 1.08f * qz0, j.toFloat() / slices, t0,
                    r1 * strand1 * qx1, y1, r1 * strand1 * 1.08f * qz1, (j + 1).toFloat() / slices, t1,
                    r0 * strand1 * qx1, y0, r0 * strand1 * 1.08f * qz1, (j + 1).toFloat() / slices, t0,
                    shade, shade, shade, MatId.SKIN_ORGANIC
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Articulated 5-digit human hand (wrist at +0.48, fingertips at -0.52) with contoured palm,
     * abducted thumb, and four distinct slightly curled tapered fingers.
     */
    fun buildSculptedHand(): PrimitiveMesh {
        val acc = MeshAccumulator(2200)
        // Contoured rounded palm (-0.06..+0.46 in Y)
        addTaperedTubeY(acc, 0f, -0.06f, 0f, 0.36f, 0.24f, 0.30f, 0.22f, 0.52f, slices = 10, rings = 3, mat = MatId.SKIN_ORGANIC)
        // 4 tapered fingers descending from -0.04 to -0.44..-0.52 with natural length stagger
        val fingerX = floatArrayOf(-0.27f, -0.09f, 0.09f, 0.26f)
        val fingerLen = floatArrayOf(0.42f, 0.48f, 0.45f, 0.36f)
        val fingerRad = floatArrayOf(0.088f, 0.092f, 0.088f, 0.076f)
        for (f in 0 until 4) {
            val fx = fingerX[f]
            val fl = fingerLen[f]
            val fr = fingerRad[f]
            // Gentle inward curl (+Z) on tips
            addTaperedTubeSegment(
                acc,
                fx, -0.03f, 0.01f, fr, fr * 0.92f,
                fx, -0.03f - fl * 0.55f, 0.03f, fr * 0.85f, fr * 0.80f,
                slices = 6, shade = 0.97f, mat = MatId.SKIN_ORGANIC
            )
            addTaperedTubeSegment(
                acc,
                fx, -0.03f - fl * 0.55f, 0.03f, fr * 0.85f, fr * 0.80f,
                fx, -0.03f - fl, 0.07f, fr * 0.55f, fr * 0.52f,
                slices = 6, shade = 0.94f, mat = MatId.SKIN_ORGANIC
            )
        }
        // Opposable thumb on inner edge (+X, +Z)
        addTaperedTubeSegment(
            acc,
            0.30f, 0.22f, 0.05f, 0.098f, 0.092f,
            0.46f, -0.08f, 0.14f, 0.072f, 0.068f,
            slices = 6, shade = 0.96f, mat = MatId.SKIN_ORGANIC
        )
        return acc.toPrimitiveMesh()
    }

    /**
     * Anatomically contoured athletic sneaker / dress shoe oriented along +Z (heel -0.36, rounded toe +0.58).
     */
    fun buildSculptedShoe(rings: Int = 8, slices: Int = 14): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72 + 400)
        // Loft along Z from -0.38 (heel) to +0.58 (toe)
        val zStations = floatArrayOf(-0.38f, -0.26f, -0.08f, 0.14f, 0.34f, 0.48f, 0.56f, 0.59f)
        val halfW = floatArrayOf(0.28f, 0.38f, 0.41f, 0.42f, 0.41f, 0.34f, 0.20f, 0.04f)
        val topH = floatArrayOf(0.28f, 0.42f, 0.40f, 0.28f, 0.14f, 0.02f, -0.10f, -0.26f)
        val botH = -0.44f
        for (i in 0 until zStations.lastIndex) {
            val z0 = zStations[i]; val z1 = zStations[i + 1]
            val w0 = halfW[i]; val w1 = halfW[i + 1]
            val t0 = topH[i]; val t1 = topH[i + 1]
            val midY0 = (t0 + botH) * 0.5f; val ry0 = (t0 - botH) * 0.5f
            val midY1 = (t1 + botH) * 0.5f; val ry1 = (t1 - botH) * 0.5f
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                // Flat sole bottom (clamp bottom half strongly to a flat sneaker outsole)
                val sy0 = if (s0 < -0.25f) -1f else s0
                val sy1 = if (s1 < -0.25f) -1f else s1
                val sx0 = sign(c0) * abs(c0).pow(if (s0 < -0.1f) 0.72f else 0.85f)
                val sx1 = sign(c1) * abs(c1).pow(if (s1 < -0.1f) 0.72f else 0.85f)
                val soleShade = if (s0 < -0.55f) 0.82f else 1f
                addTriCalc(
                    acc,
                    w0 * sx0, midY0 + ry0 * sy0, z0, j.toFloat() / slices, i.toFloat() / zStations.lastIndex,
                    w0 * sx1, midY0 + ry0 * sy1, z0, (j + 1).toFloat() / slices, i.toFloat() / zStations.lastIndex,
                    w1 * sx1, midY1 + ry1 * sy1, z1, (j + 1).toFloat() / slices, (i + 1).toFloat() / zStations.lastIndex,
                    soleShade, soleShade, soleShade, MatId.STANDARD
                )
                addTriCalc(
                    acc,
                    w0 * sx0, midY0 + ry0 * sy0, z0, j.toFloat() / slices, i.toFloat() / zStations.lastIndex,
                    w1 * sx1, midY1 + ry1 * sy1, z1, (j + 1).toFloat() / slices, (i + 1).toFloat() / zStations.lastIndex,
                    w1 * sx0, midY1 + ry1 * sy0, z1, j.toFloat() / slices, (i + 1).toFloat() / zStations.lastIndex,
                    soleShade, soleShade, soleShade, MatId.STANDARD
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted human torso with chest pecs, clavicle/shoulder taper, and crisp waist (-0.5..+0.5).
     */
    fun buildSculptedTorso(rings: Int = 10, slices: Int = 16): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72 + 256)
        buildSmoothGrid(
            acc, rings, slices, MatId.STANDARD, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / rings
                val a = (2.0 * PI * j / slices).toFloat()
                val c = cos(a); val s = sin(a)
                val y = -0.5f + t
                val rx = when {
                    t < 0.78f -> 0.36f + 0.17f * (t / 0.78f)
                    else -> 0.53f - 0.31f * ((t - 0.78f) / 0.22f)
                }
                val rz = when {
                    t < 0.72f -> 0.30f + 0.12f * sin((t / 0.72f) * PI * 0.65).toFloat()
                    else -> 0.41f - 0.23f * ((t - 0.72f) / 0.28f)
                }
                val chestPec = if (s > 0.25f && t in 0.45f..0.78f) {
                    0.045f * sin(((t - 0.45f) / 0.33f) * PI).toFloat() * (0.6f + 0.4f * abs(c))
                } else 0f
                val qx = sign(c) * abs(c).pow(0.80f)
                val qz = sign(s) * abs(s).pow(0.82f)
                out[0] = rx * qx; out[1] = y; out[2] = rz * qz + chestPec
            },
            shadeAt = { i, _, out ->
                val t = i.toFloat() / rings
                val s = 0.90f + 0.10f * t
                out[0] = s; out[1] = s; out[2] = s
            }
        )
        return acc.toPrimitiveMesh()
    }

    /**
     * Anatomically contoured limb (muscular calf/thigh/bicep taper instead of uniform cylinder).
     */
    fun buildSculptedLimb(rings: Int = 6, slices: Int = 10): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72 + 128)
        buildSmoothGrid(
            acc, rings, slices, MatId.STANDARD, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / rings
                val a = (2.0 * PI * j / slices).toFloat()
                val y = -0.5f + t
                val r = 0.34f + 0.16f * sin(t * PI * 0.85).toFloat()
                out[0] = r * cos(a); out[1] = y; out[2] = r * sin(a)
            },
            shadeAt = { _, _, out -> out[0] = 1f; out[1] = 1f; out[2] = 1f }
        )
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // 2. BIRDS (Anatomical Head, Neck Bridge, Cambered 9-Feather Wing, Tail, Talons, Beaks)
    // =========================================================================

    /**
     * Anatomically sculpted avian skull + tapered neck plumage bridge (centered near 0,0,0; beak forward +X).
     */
    fun buildSculptedBirdHead(rings: Int = 12, slices: Int = 16): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72)
        // Loft along X from -0.52 (nape/neck bridge) to +0.46 (lores/beak base)
        buildSmoothGrid(
            acc, rings, slices, MatId.SKIN_ORGANIC, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / rings // 0=back nape, 1=front lore
                val a = (2.0 * PI * j / slices).toFloat()
                val c = cos(a) // +/- Z lateral width
                val s = sin(a) // +Y crown, -Y throat
                val x = -0.52f + t * 0.98f
                val rY = (0.02f + 0.44f * sin(t.pow(0.68f) * PI.toFloat())).coerceAtLeast(0.02f)
                val rZ = (0.02f + 0.38f * sin(t.pow(0.72f) * PI.toFloat())).coerceAtLeast(0.02f)
                val yCenter = -0.10f * (1f - t) + 0.04f * sin(t * PI.toFloat())
                // Slight orbital eye depression on sides forward of mid-skull
                val orbitRecess = if (t in 0.54f..0.78f && s in -0.1f..0.45f && abs(c) > 0.65f) {
                    0.04f * sin(((t - 0.54f) / 0.24f) * PI).toFloat()
                } else 0f
                out[0] = x
                out[1] = yCenter + rY * s
                out[2] = (rZ - orbitRecess) * c
            },
            shadeAt = { i, j, out ->
                val t = i.toFloat() / rings
                val a = (2.0 * PI * j / slices).toFloat()
                val s = sin(a)
                val crown = if (s > 0.4f) 0.94f else 1.02f
                val neckAo = if (t < 0.18f) 0.88f else 1f
                out[0] = crown * neckAo; out[1] = crown * neckAo; out[2] = crown * neckAo
            }
        )
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted avian body oriented along +X with sleek breast keel, rounded back, and tail root taper.
     */
    fun buildSculptedBirdBody(rings: Int = 14, slices: Int = 16): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72)
        buildSmoothGrid(
            acc, rings, slices, MatId.SKIN_ORGANIC, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / rings
                val a = (2.0 * PI * j / slices).toFloat()
                val c = cos(a); val s = sin(a)
                val x = -0.5f + t
                val r = (0.02f + 0.46f * sin(t.toDouble().pow(0.72) * PI).toFloat()).coerceAtLeast(0.015f)
                val yOff = -0.06f * sin(t * PI).toFloat() + (t - 0.5f) * 0.14f
                val keel = if (s < -0.2f) 1.08f else 0.94f
                out[0] = x
                out[1] = yOff + r * keel * s
                out[2] = r * 0.84f * c
            },
            shadeAt = { _, j, out ->
                val s = sin((2.0 * PI * j / slices).toFloat())
                val counter = if (s > 0.2f) 0.93f else 1.03f
                out[0] = counter; out[1] = counter; out[2] = counter
            }
        )
        return acc.toPrimitiveMesh()
    }

    /**
     * Cambered multi-feather avian wing extending +X (leading shoulder) -> -X (trailing primaries) & +Z (wingtip).
     */
    fun buildFeatheredBirdWing(): PrimitiveMesh {
        val acc = MeshAccumulator(1800)
        // Wing covert airfoil slab (leading edge curvature + dihedral)
        val feathers = 8
        for (f in 0 until feathers) {
            val u0 = f.toFloat() / feathers
            val u1 = (f + 1).toFloat() / feathers
            val z0 = u0 * 0.96f
            val z1 = u1 * 0.96f
            val leadX0 = 0.22f - u0 * 0.34f
            val leadX1 = 0.22f - u1 * 0.34f
            val trailX0 = -0.56f - sin(u0 * PI * 0.85f).toFloat() * 0.48f - u0 * 0.18f
            val trailX1 = -0.56f - sin(u1 * PI * 0.85f).toFloat() * 0.48f - u1 * 0.18f
            val tipPointX = (trailX0 + trailX1) * 0.5f - 0.10f * (0.4f + u0)
            val yCamber0 = 0.08f * (1f - u0 * 0.65f)
            val yCamber1 = 0.08f * (1f - u1 * 0.65f)
            val th0 = 0.06f * (1f - u0 * 0.72f)
            val th1 = 0.06f * (1f - u1 * 0.72f)
            val tipZ = (z0 + z1) * 0.5f + 0.015f
            val tipY = (yCamber0 + yCamber1) * 0.5f - 0.025f

            val tipShade = if (f >= feathers - 3) 0.82f else 0.96f
            // Top wing surface quad + pointed feather quill tip
            addTriCalc(acc, leadX0, yCamber0 + th0, z0, u0, 0f, trailX0, yCamber0, z0, u0, 0.8f, trailX1, yCamber1, z1, u1, 0.8f, 1f, 1f, 1f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, leadX0, yCamber0 + th0, z0, u0, 0f, trailX1, yCamber1, z1, u1, 0.8f, leadX1, yCamber1 + th1, z1, u1, 0f, 1f, 1f, 1f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, trailX0, yCamber0, z0, u0, 0.8f, tipPointX, tipY, tipZ, (u0 + u1) * 0.5f, 1f, trailX1, yCamber1, z1, u1, 0.8f, tipShade, tipShade, tipShade, MatId.SKIN_ORGANIC)
            // Bottom underwing surface
            addTriCalc(acc, leadX0, yCamber0 - th0, z0, u0, 0f, trailX1, yCamber1 - 0.01f, z1, u1, 0.8f, trailX0, yCamber0 - 0.01f, z0, u0, 0.8f, 0.88f, 0.88f, 0.90f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, leadX0, yCamber0 - th0, z0, u0, 0f, leadX1, yCamber1 - th1, z1, u1, 0f, trailX1, yCamber1 - 0.01f, z1, u1, 0.8f, 0.88f, 0.88f, 0.90f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, trailX0, yCamber0 - 0.01f, z0, u0, 0.8f, trailX1, yCamber1 - 0.01f, z1, u1, 0.8f, tipPointX, tipY - 0.01f, tipZ, (u0 + u1) * 0.5f, 1f, 0.82f, 0.82f, 0.84f, MatId.SKIN_ORGANIC)
            // Leading edge fairing
            addTriCalc(acc, leadX0, yCamber0 - th0, z0, u0, 0f, leadX0, yCamber0 + th0, z0, u0, 1f, leadX1, yCamber1 + th1, z1, u1, 1f, 0.98f, 0.98f, 0.98f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, leadX0, yCamber0 - th0, z0, u0, 0f, leadX1, yCamber1 + th1, z1, u1, 1f, leadX1, yCamber1 - th1, z1, u1, 0f, 0.98f, 0.98f, 0.98f, MatId.SKIN_ORGANIC)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Fanned 7-feather avian tail (-X extension, stepped overlapping rectrices with arched tips).
     */
    fun buildFeatheredBirdTail(): PrimitiveMesh {
        val acc = MeshAccumulator(760)
        val count = 7
        for (i in 0 until count) {
            val f = (i - (count - 1) * 0.5f) / ((count - 1) * 0.5f) // -1..+1 across fan
            val zMid = f * 0.42f
            val w = 0.14f
            val len = 0.98f - abs(f) * 0.18f
            val yLift = 0.03f * (1f - abs(f))
            val tipX = -len
            val rootX = 0.02f
            val th = 0.018f
            val shade = 0.92f + 0.08f * (1f - abs(f))
            // Top & bottom double-sided feather blade
            addTriCalc(acc, rootX, th, zMid - w * 0.5f, 0f, 0f, tipX, yLift, zMid - w * 0.4f, 1f, 0f, tipX - 0.08f, yLift, zMid, 1f, 0.5f, shade, shade, shade, MatId.SKIN_ORGANIC)
            addTriCalc(acc, rootX, th, zMid - w * 0.5f, 0f, 0f, tipX - 0.08f, yLift, zMid, 1f, 0.5f, rootX, th, zMid + w * 0.5f, 0f, 1f, shade, shade, shade, MatId.SKIN_ORGANIC)
            addTriCalc(acc, rootX, th, zMid + w * 0.5f, 0f, 1f, tipX - 0.08f, yLift, zMid, 1f, 0.5f, tipX, yLift, zMid + w * 0.4f, 1f, 1f, shade, shade, shade, MatId.SKIN_ORGANIC)

            addTriCalc(acc, rootX, -th, zMid + w * 0.5f, 0f, 1f, tipX - 0.08f, yLift - th, zMid, 1f, 0.5f, tipX, yLift - th, zMid - w * 0.4f, 1f, 0f, shade * 0.88f, shade * 0.88f, shade * 0.88f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, rootX, -th, zMid + w * 0.5f, 0f, 1f, tipX, yLift - th, zMid - w * 0.4f, 1f, 0f, rootX, -th, zMid - w * 0.5f, 0f, 0f, shade * 0.88f, shade * 0.88f, shade * 0.88f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, rootX, -th, zMid + w * 0.5f, 0f, 1f, tipX, yLift - th, zMid + w * 0.4f, 1f, 1f, tipX - 0.08f, yLift - th, zMid, 1f, 0.5f, shade * 0.88f, shade * 0.88f, shade * 0.88f, MatId.SKIN_ORGANIC)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted two-part curved parrot/raptor hookbill beak pointing +X.
     */
    fun buildSculptedHookBeak(): PrimitiveMesh {
        val acc = MeshAccumulator(640)
        // Loft curved upper culmen along 5 stations
        val xs = floatArrayOf(-0.22f, 0.05f, 0.28f, 0.46f, 0.54f)
        val ys = floatArrayOf(0.08f, 0.12f, 0.08f, -0.06f, -0.26f)
        val rx = floatArrayOf(0.20f, 0.16f, 0.10f, 0.04f, 0.01f)
        val ry = floatArrayOf(0.22f, 0.18f, 0.11f, 0.05f, 0.015f)
        val slices = 8
        for (i in 0 until xs.lastIndex) {
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                val shade = if (i >= 3) 0.78f else 1f
                addTriCalc(
                    acc,
                    xs[i], ys[i] + ry[i] * s0, rx[i] * c0, 0f, 0f,
                    xs[i + 1], ys[i + 1] + ry[i + 1] * s0, rx[i + 1] * c0, 1f, 0f,
                    xs[i + 1], ys[i + 1] + ry[i + 1] * s1, rx[i + 1] * c1, 1f, 1f,
                    shade, shade, shade, MatId.STANDARD
                )
                addTriCalc(
                    acc,
                    xs[i], ys[i] + ry[i] * s0, rx[i] * c0, 0f, 0f,
                    xs[i + 1], ys[i + 1] + ry[i + 1] * s1, rx[i + 1] * c1, 1f, 1f,
                    xs[i], ys[i] + ry[i] * s1, rx[i] * c1, 0f, 1f,
                    shade, shade, shade, MatId.STANDARD
                )
            }
        }
        // Lower tucked mandible
        addTaperedTubeSegment(acc, -0.18f, -0.10f, 0f, 0.15f, 0.12f, 0.24f, -0.12f, 0f, 0.04f, 0.04f, slices = 8, shade = 0.82f, mat = MatId.STANDARD)
        return acc.toPrimitiveMesh()
    }

    /**
     * Iconic curved Toucan bill with smooth ridge and dark tip shading (+X).
     */
    fun buildToucanBill(): PrimitiveMesh {
        val acc = MeshAccumulator(640)
        val xs = floatArrayOf(-0.20f, 0.18f, 0.56f, 0.90f, 1.12f)
        val ys = floatArrayOf(0.04f, 0.06f, 0.03f, -0.06f, -0.22f)
        val rz = floatArrayOf(0.24f, 0.20f, 0.15f, 0.08f, 0.015f)
        val ry = floatArrayOf(0.32f, 0.30f, 0.24f, 0.14f, 0.03f)
        val slices = 10
        for (i in 0 until xs.lastIndex) {
            val shade = if (i == 3) 0.28f else if (i == 2) 0.95f else 1f
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                addTriCalc(
                    acc,
                    xs[i], ys[i] + ry[i] * s0, rz[i] * c0, 0f, 0f,
                    xs[i + 1], ys[i + 1] + ry[i + 1] * s0, rz[i + 1] * c0, 1f, 0f,
                    xs[i + 1], ys[i + 1] + ry[i + 1] * s1, rz[i + 1] * c1, 1f, 1f,
                    shade, shade, shade, MatId.TILE
                )
                addTriCalc(
                    acc,
                    xs[i], ys[i] + ry[i] * s0, rz[i] * c0, 0f, 0f,
                    xs[i + 1], ys[i + 1] + ry[i + 1] * s1, rz[i + 1] * c1, 1f, 1f,
                    xs[i], ys[i] + ry[i] * s1, rz[i] * c1, 0f, 1f,
                    shade, shade, shade, MatId.TILE
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted gripping avian foot with 3 forward toes + 1 rear hallux curving around a perch.
     */
    fun buildBirdTalons(): PrimitiveMesh {
        val acc = MeshAccumulator(480)
        // Center ankle tarsus base
        addTaperedTubeSegment(acc, 0f, 0.45f, 0f, 0.14f, 0.14f, 0f, 0.05f, 0f, 0.13f, 0.13f, 6, 1f, MatId.STANDARD)
        // 3 forward curling toes
        for (zOff in floatArrayOf(-0.22f, 0f, 0.22f)) {
            addTaperedTubeSegment(acc, 0f, 0.05f, 0f, 0.09f, 0.09f, 0.34f, -0.06f, zOff, 0.065f, 0.065f, 5, 0.96f, MatId.STANDARD)
            addTaperedTubeSegment(acc, 0.34f, -0.06f, zOff, 0.065f, 0.065f, 0.44f, -0.24f, zOff * 1.08f, 0.025f, 0.025f, 5, 0.65f, MatId.STANDARD)
        }
        // Rear hallux + claw
        addTaperedTubeSegment(acc, 0f, 0.05f, 0f, 0.09f, 0.09f, -0.30f, -0.10f, 0f, 0.04f, 0.04f, 5, 0.85f, MatId.STANDARD)
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // 3. FISH & MARINE CREATURES (Fish, Discus, Shark, Manta, Seahorse, Snail, Shrimp, Fins)
    // =========================================================================

    /**
     * Anatomically sculpted fusiform fish (+X nose, -X tail peduncle) with sculpted lips,
     * orbital eye sockets, curved gill operculum ridge, and dorsal-ventral countershading.
     */
    fun buildSculptedFishBody(rings: Int = 18, slices: Int = 18): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72)
        buildSmoothGrid(
            acc, rings, slices, MatId.SKIN_ORGANIC, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / rings // 0=tail(-0.5), 1=nose(+0.5)
                val a = (2.0 * PI * j / slices).toFloat()
                val c = cos(a); val s = sin(a)
                val x = -0.5f + t
                var rY = (0.03f + 0.52f * sin(t.toDouble().pow(0.70) * PI).toFloat()).coerceAtLeast(0.015f)
                var rZ = (0.02f + 0.36f * sin(t.toDouble().pow(0.76) * PI).toFloat()).coerceAtLeast(0.012f)
                // Slight gill operculum ridge around t = 0.72 & lip ring near t = 0.96
                if (t in 0.66f..0.77f) {
                    val gill = sin(((t - 0.66f) / 0.11f) * PI).toFloat()
                    rZ += 0.028f * gill * abs(c)
                }
                if (t in 0.92f..0.99f && s in -0.35f..0.35f) {
                    rY += 0.020f; rZ += 0.020f
                }
                if (t in 0.78f..0.90f && s > 0.05f && abs(c) > 0.65f) {
                    rZ -= 0.025f
                }
                out[0] = x; out[1] = rY * s; out[2] = rZ * c
            },
            shadeAt = { i, j, out ->
                val t = i.toFloat() / rings
                val s = sin((2.0 * PI * j / slices).toFloat())
                // Natural dorsal countershading & subtle gill line crease
                val gillLine = if (t in 0.69f..0.73f) 0.86f else 1f
                val counter = if (s > 0.25f) 0.90f else if (s < -0.25f) 1.06f else 0.98f
                out[0] = counter * gillLine
                out[1] = counter * gillLine
                out[2] = counter * gillLine
            }
        )
        return acc.toPrimitiveMesh()
    }

    /**
     * Compressed high-disc fish body (Discus, Angelfish, Butterflyfish) oriented +X.
     */
    fun buildDiscusAngelfishBody(rings: Int = 16, slices: Int = 18): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72)
        buildSmoothGrid(
            acc, rings, slices, MatId.SKIN_ORGANIC, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / rings
                val a = (2.0 * PI * j / slices).toFloat()
                val c = cos(a); val s = sin(a)
                val x = -0.5f + t
                val rY = (0.02f + 0.56f * sin(t.toDouble().pow(0.75) * PI).toFloat()).coerceAtLeast(0.015f)
                val rZ = (0.015f + 0.23f * sin(t.toDouble().pow(0.72) * PI).toFloat()).coerceAtLeast(0.012f)
                out[0] = x; out[1] = rY * s; out[2] = rZ * c
            },
            shadeAt = { i, j, out ->
                val t = i.toFloat() / rings
                val s = sin((2.0 * PI * j / slices).toFloat())
                val stripe = if (((t * 14f).toInt() % 3) == 0) 0.92f else 1.02f
                val shade = (if (s > 0.2f) 0.92f else 1.04f) * stripe
                out[0] = shade; out[1] = shade; out[2] = shade
            }
        )
        return acc.toPrimitiveMesh()
    }

    /**
     * Anatomical Shark mesh (+X pointed snout, underslung mouth, gill shading, tall dorsal fin,
     * cambered swept pectorals, and heterocercal upper/lower tail) — normalized length -0.5..+0.5.
     */
    fun buildSculptedSharkMesh(rings: Int = 18, slices: Int = 16): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72 + 1200)
        buildSmoothGrid(
            acc, rings, slices, MatId.SKIN_ORGANIC, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / rings // 0=tail(-0.5), 1=snout(+0.5)
                val a = (2.0 * PI * j / slices).toFloat()
                val c = cos(a); val s = sin(a)
                val x = -0.5f + t
                val rY = when {
                    t < 0.72f -> 0.055f + 0.36f * sin((t / 0.72f).pow(0.65f) * PI * 0.55f).toFloat()
                    else -> 0.38f * cos(((t - 0.72f) / 0.28f) * PI * 0.48f).toFloat().coerceAtLeast(0.02f)
                }
                val rZ = when {
                    t < 0.70f -> 0.045f + 0.34f * sin((t / 0.70f).pow(0.65f) * PI * 0.55f).toFloat()
                    else -> 0.36f * cos(((t - 0.70f) / 0.30f) * PI * 0.48f).toFloat().coerceAtLeast(0.02f)
                }
                val mouthNotch = if (t in 0.76f..0.90f && s < -0.35f) 0.06f else 0f
                val yC = if (t > 0.72f) (t - 0.72f) * 0.14f else 0f
                out[0] = x; out[1] = yC + rY * s + mouthNotch; out[2] = rZ * c
            },
            shadeAt = { i, j, out ->
                val t = i.toFloat() / rings
                val s = sin((2.0 * PI * j / slices).toFloat())
                // White shark countershading (pale belly, slate back, gill slits)
                val gillSlits = if (t in 0.64f..0.73f && abs(s) < 0.4f && ((t * 60f).toInt() % 2 == 0)) 0.76f else 1f
                if (s < -0.15f) {
                    out[0] = 1.18f * gillSlits; out[1] = 1.20f * gillSlits; out[2] = 1.22f * gillSlits
                } else {
                    out[0] = 0.86f * gillSlits; out[1] = 0.88f * gillSlits; out[2] = 0.92f * gillSlits
                }
            }
        )
        // Primary tall swept dorsal fin
        addFinBlade(acc, xRootF = 0.14f, xRootB = -0.06f, yRoot = 0.24f, xTip = -0.16f, yTip = 0.76f, zThick = 0.032f, shade = 0.85f)
        // Secondary small dorsal fin
        addFinBlade(acc, xRootF = -0.24f, xRootB = -0.34f, yRoot = 0.10f, xTip = -0.38f, yTip = 0.26f, zThick = 0.016f, shade = 0.84f)
        // Twin swept pectoral wings (±Z)
        for (side in floatArrayOf(-1f, 1f)) {
            val zR = side * 0.22f
            val zT = side * 0.66f
            addDoubleTri(acc, 0.16f, -0.10f, zR, -0.04f, -0.12f, zR, -0.14f, -0.22f, zT, 0.90f, MatId.SKIN_ORGANIC)
        }
        // Heterocercal caudal tail (long upper lobe, shorter lower lobe)
        addFinBlade(acc, xRootF = -0.44f, xRootB = -0.50f, yRoot = 0.02f, xTip = -0.74f, yTip = 0.44f, zThick = 0.022f, shade = 0.84f)
        addFinBlade(acc, xRootF = -0.44f, xRootB = -0.50f, yRoot = -0.02f, xTip = -0.64f, yTip = -0.24f, zThick = 0.020f, shade = 0.92f)
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted Manta / Stingray with diamond pectoral wings (+Z / -Z), cephalic lobes (+X), and whip tail (-X).
     */
    fun buildSculptedMantaMesh(): PrimitiveMesh {
        val acc = MeshAccumulator(1600)
        val segsX = 10
        val segsZ = 14
        buildSmoothGrid(
            acc, segsX, segsZ, MatId.SKIN_ORGANIC, flipWinding = true,
            posAt = { i, j, out ->
                val u = i.toFloat() / segsX // 0=-0.5 tail root, 1=+0.5 head
                val v = j.toFloat() / segsZ * 2f - 1f // -1 left wingtip .. +1 right wingtip
                val av = abs(v)
                val x = (-0.36f + u * 0.80f) - av * 0.48f
                val z = v * (0.35f + 0.65f * sin(u * PI).toFloat())
                val thick = (0.14f * sin(u * PI).toFloat() * (1f - av * 0.88f)).coerceAtLeast(0.008f)
                val y = if (i == 0 || i == segsX) 0f else thick * 0.5f
                out[0] = x; out[1] = y; out[2] = z
            },
            shadeAt = { _, j, out ->
                val av = abs(j.toFloat() / segsZ * 2f - 1f)
                val s = 0.88f + 0.14f * (1f - av)
                out[0] = s; out[1] = s; out[2] = s
            }
        )
        // Ventral underside
        buildSmoothGrid(
            acc, segsX, segsZ, MatId.SKIN_ORGANIC, flipWinding = false,
            posAt = { i, j, out ->
                val u = i.toFloat() / segsX
                val v = j.toFloat() / segsZ * 2f - 1f
                val av = abs(v)
                val x = (-0.36f + u * 0.80f) - av * 0.48f
                val z = v * (0.35f + 0.65f * sin(u * PI).toFloat())
                val thick = (0.12f * sin(u * PI).toFloat() * (1f - av * 0.88f)).coerceAtLeast(0.008f)
                val y = if (i == 0 || i == segsX) 0f else -thick * 0.4f
                out[0] = x; out[1] = y; out[2] = z
            },
            shadeAt = { _, _, out -> out[0] = 1.15f; out[1] = 1.15f; out[2] = 1.15f }
        )
        // Whip tail trailing -X
        addTaperedTubeSegment(acc, -0.34f, 0f, 0f, 0.045f, 0.045f, -0.96f, 0.02f, 0f, 0.008f, 0.008f, 6, 0.82f, MatId.SKIN_ORGANIC)
        return acc.toPrimitiveMesh()
    }

    /**
     * S-curved anatomical Seahorse with coronet head, tubular snout (+X), armored torso, and coiled prehensile tail (-Y).
     */
    fun buildSculptedSeahorseMesh(): PrimitiveMesh {
        val acc = MeshAccumulator(1400)
        // Spine stations from coiled tail tip up through belly to snout
        val sx = floatArrayOf(0.14f, 0.02f, -0.14f, -0.16f, -0.02f, 0.08f, 0.02f, 0.14f, 0.42f)
        val sy = floatArrayOf(-0.52f, -0.60f, -0.48f, -0.22f, 0.08f, 0.34f, 0.54f, 0.62f, 0.56f)
        val sr = floatArrayOf(0.02f, 0.04f, 0.07f, 0.11f, 0.22f, 0.16f, 0.19f, 0.14f, 0.04f)
        val slices = 10
        for (i in 0 until sx.lastIndex) {
            val dx = sx[i + 1] - sx[i]; val dy = sy[i + 1] - sy[i]
            val len = hypot(dx, dy).coerceAtLeast(1e-4f)
            val tx = dy / len; val ty = -dx / len
            val shade = if (i % 2 == 0) 0.94f else 1.04f
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                val p00x = sx[i] + tx * sr[i] * c0; val p00y = sy[i] + ty * sr[i] * c0; val p00z = sr[i] * 0.82f * s0
                val p01x = sx[i] + tx * sr[i] * c1; val p01y = sy[i] + ty * sr[i] * c1; val p01z = sr[i] * 0.82f * s1
                val p10x = sx[i + 1] + tx * sr[i + 1] * c0; val p10y = sy[i + 1] + ty * sr[i + 1] * c0; val p10z = sr[i + 1] * 0.82f * s0
                val p11x = sx[i + 1] + tx * sr[i + 1] * c1; val p11y = sy[i + 1] + ty * sr[i + 1] * c1; val p11z = sr[i + 1] * 0.82f * s1
                addTriCalc(acc, p00x, p00y, p00z, 0f, 0f, p10x, p10y, p10z, 0f, 1f, p11x, p11y, p11z, 1f, 1f, shade, shade, shade, MatId.SKIN_ORGANIC)
                addTriCalc(acc, p00x, p00y, p00z, 0f, 0f, p11x, p11y, p11z, 1f, 1f, p01x, p01y, p01z, 1f, 0f, shade, shade, shade, MatId.SKIN_ORGANIC)
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Spiral gastropod snail shell (coiled conical helix) for Nerite & Mystery snails.
     */
    fun buildSculptedSnailShell(): PrimitiveMesh {
        val acc = MeshAccumulator(960)
        val steps = 16
        val slices = 10
        var prevCx = 0f; var prevCy = 0f; var prevCz = 0f; var prevR = 0.04f
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val theta = t * PI.toFloat() * 3.8f
            val rHelix = 0.04f + t * 0.24f
            val rTube = 0.04f + t * 0.26f
            val cx = rHelix * cos(theta) * 0.9f
            val cy = 0.14f + (1f - t) * 0.18f
            val cz = rHelix * sin(theta) + (1f - t) * 0.22f
            if (i > 0) {
                addTaperedTubeSegment(acc, prevCx, prevCy, prevCz, prevR, prevR, cx, cy, cz, rTube, rTube, slices, 0.92f + 0.08f * (i % 2), MatId.TILE)
            }
            prevCx = cx; prevCy = cy; prevCz = cz; prevR = rTube
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Segmented curved shrimp/crayfish carapace + curved pleon tail plates (+X head, -X curled tail).
     */
    fun buildSculptedShrimpBody(): PrimitiveMesh {
        val acc = MeshAccumulator(960)
        val sx = floatArrayOf(-0.48f, -0.30f, -0.10f, 0.12f, 0.34f, 0.50f)
        val sy = floatArrayOf(-0.18f, 0.04f, 0.12f, 0.10f, 0.04f, 0.06f)
        val ry = floatArrayOf(0.06f, 0.14f, 0.20f, 0.22f, 0.16f, 0.04f)
        val rz = floatArrayOf(0.08f, 0.13f, 0.18f, 0.20f, 0.15f, 0.03f)
        val slices = 10
        for (i in 0 until sx.lastIndex) {
            val segShade = if (i % 2 == 0) 0.92f else 1.04f
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                addTriCalc(
                    acc,
                    sx[i], sy[i] + ry[i] * s0, rz[i] * c0, 0f, 0f,
                    sx[i + 1], sy[i + 1] + ry[i + 1] * s0, rz[i + 1] * c0, 1f, 0f,
                    sx[i + 1], sy[i + 1] + ry[i + 1] * s1, rz[i + 1] * c1, 1f, 1f,
                    segShade, segShade, segShade, MatId.SKIN_ORGANIC
                )
                addTriCalc(
                    acc,
                    sx[i], sy[i] + ry[i] * s0, rz[i] * c0, 0f, 0f,
                    sx[i + 1], sy[i + 1] + ry[i + 1] * s1, rz[i + 1] * c1, 1f, 1f,
                    sx[i], sy[i] + ry[i] * s1, rz[i] * c1, 0f, 1f,
                    segShade, segShade, segShade, MatId.SKIN_ORGANIC
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Graceful 12-ray pleated veil/caudal fin (-X extension) with scalloped wavy silhouette.
     */
    fun buildPleatedFlowingFin(rays: Int = 12): PrimitiveMesh {
        val acc = MeshAccumulator(rays * 144)
        for (i in 0 until rays) {
            val f0 = i.toFloat() / rays
            val f1 = (i + 1).toFloat() / rays
            val y0 = -0.52f + f0 * 1.04f
            val y1 = -0.52f + f1 * 1.04f
            val waveZ0 = 0.055f * sin(f0 * PI * 4.5f).toFloat()
            val waveZ1 = 0.055f * sin(f1 * PI * 4.5f).toFloat()
            val reach0 = -0.74f - 0.28f * sin(f0 * PI).toFloat() + 0.04f * cos(f0 * PI * 8f).toFloat()
            val reach1 = -0.74f - 0.28f * sin(f1 * PI).toFloat() + 0.04f * cos(f1 * PI * 8f).toFloat()
            val shade = if (i % 2 == 0) 0.96f else 1.02f
            acc.addQuadUv(0f, y0 * 0.26f, 0.012f, 1f, f0, reach0, y0 * 0.78f, waveZ0 + 0.008f, 0f, f0, reach1, y1 * 0.78f, waveZ1 + 0.008f, 0f, f1, 0f, y1 * 0.26f, 0.012f, 1f, f1, 0f, 0f, 1f, shade, shade, shade, MatId.SKIN_ORGANIC)
            acc.addQuadUv(0f, y1 * 0.26f, -0.012f, 1f, f1, reach1, y1 * 0.78f, waveZ1 - 0.008f, 0f, f1, reach0, y0 * 0.78f, waveZ0 - 0.008f, 0f, f0, 0f, y0 * 0.26f, -0.012f, 1f, f0, 0f, 0f, -1f, shade * 0.94f, shade * 0.94f, shade * 0.94f, MatId.SKIN_ORGANIC)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Swept cambered dorsal / pectoral fish fin extending up (+Y) and trailing backward (-X).
     */
    fun buildSweptFin(): PrimitiveMesh {
        val acc = MeshAccumulator(360)
        val segs = 4
        for (i in 0 until segs) {
            val t0 = i.toFloat() / segs
            val t1 = (i + 1).toFloat() / segs
            val yf0 = t0; val yf1 = t1
            val xf0 = 0.42f - t0 * 0.64f
            val xf1 = 0.42f - t1 * 0.64f
            val xb0 = -0.42f - t0 * 0.16f
            val xb1 = -0.42f - t1 * 0.16f
            val th0 = 0.045f * (1f - t0 * 0.75f)
            val th1 = 0.045f * (1f - t1 * 0.75f)
            addTriCalc(acc, xf0, yf0, th0, 0f, t0, xb0, yf0, th0 * 0.5f, 1f, t0, xb1, yf1, th1 * 0.5f, 1f, t1, 1f, 1f, 1f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, xf0, yf0, th0, 0f, t0, xb1, yf1, th1 * 0.5f, 1f, t1, xf1, yf1, th1, 0f, t1, 1f, 1f, 1f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, xb0, yf0, -th0 * 0.5f, 1f, t0, xf0, yf0, -th0, 0f, t0, xf1, yf1, -th1, 0f, t1, 0.92f, 0.92f, 0.94f, MatId.SKIN_ORGANIC)
            addTriCalc(acc, xb0, yf0, -th0 * 0.5f, 1f, t0, xf1, yf1, -th1, 0f, t1, xb1, yf1, -th1 * 0.5f, 1f, t1, 0.92f, 0.92f, 0.94f, MatId.SKIN_ORGANIC)
        }
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // 4. MYTHIC COMPANIONS (Dragon & Translucent Dome Jellyfish)
    // =========================================================================

    /**
     * Winged Miniature Dragon body + horned head + neck + barbed tail (+Z forward).
     */
    fun buildDragonBodyMesh(): PrimitiveMesh {
        val acc = MeshAccumulator(1400)
        // Sinuous dragon spine from tail (-0.5) to snout (+0.5)
        val zs = floatArrayOf(-0.62f, -0.35f, -0.10f, 0.12f, 0.28f, 0.38f, 0.54f)
        val ys = floatArrayOf(0.06f, -0.04f, 0.02f, 0.05f, 0.18f, 0.26f, 0.22f)
        val rx = floatArrayOf(0.02f, 0.09f, 0.19f, 0.22f, 0.11f, 0.14f, 0.06f)
        val ry = floatArrayOf(0.02f, 0.09f, 0.17f, 0.20f, 0.12f, 0.13f, 0.05f)
        val slices = 10
        for (i in 0 until zs.lastIndex) {
            val shade = if (i % 2 == 0) 0.92f else 1.02f
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                addTriCalc(
                    acc,
                    rx[i] * c0, ys[i] + ry[i] * s0, zs[i], 0f, 0f,
                    rx[i] * c1, ys[i] + ry[i] * s1, zs[i], 1f, 0f,
                    rx[i + 1] * c1, ys[i + 1] + ry[i + 1] * s1, zs[i + 1], 1f, 1f,
                    shade, shade, shade, MatId.CLEARCOAT
                )
                addTriCalc(
                    acc,
                    rx[i] * c0, ys[i] + ry[i] * s0, zs[i], 0f, 0f,
                    rx[i + 1] * c1, ys[i + 1] + ry[i + 1] * s1, zs[i + 1], 1f, 1f,
                    rx[i + 1] * c0, ys[i + 1] + ry[i + 1] * s0, zs[i + 1], 0f, 1f,
                    shade, shade, shade, MatId.CLEARCOAT
                )
            }
        }
        // Twin swept horns + tail spade
        addTaperedTubeSegment(acc, -0.07f, 0.32f, 0.34f, 0.04f, 0.04f, -0.14f, 0.48f, 0.18f, 0.01f, 0.01f, 5, 1.15f, MatId.CLEARCOAT)
        addTaperedTubeSegment(acc, 0.07f, 0.32f, 0.34f, 0.04f, 0.04f, 0.14f, 0.48f, 0.18f, 0.01f, 0.01f, 5, 1.15f, MatId.CLEARCOAT)
        return acc.toPrimitiveMesh()
    }

    /**
     * Translucent Crystal Jellyfish bell dome + scalloped rim + 6 trailing oral tentacles.
     */
    fun buildCrystalJellyMesh(): PrimitiveMesh {
        val acc = MeshAccumulator(1400)
        val rings = 8
        val slices = 16
        buildSmoothGrid(
            acc, rings, slices, MatId.GLASS, flipWinding = false,
            posAt = { i, j, out ->
                val t = i.toFloat() / rings // 0=rim, 1=dome apex
                val a = (2.0 * PI * j / slices).toFloat()
                val scallop = if (t < 0.2f) 1f + 0.08f * cos(a * 8f) else 1f
                val r = cos(t * PI * 0.48f).toFloat().coerceAtLeast(0.01f) * 0.48f * scallop
                val y = 0.05f + sin(t * PI * 0.5f).toFloat() * 0.36f
                out[0] = r * cos(a); out[1] = y; out[2] = r * sin(a)
            },
            shadeAt = { i, _, out ->
                val t = i.toFloat() / rings
                val s = 0.88f + 0.22f * t
                out[0] = s; out[1] = s; out[2] = s
            }
        )
        // 6 graceful trailing bioluminescent tentacles below bell
        for (k in 0 until 6) {
            val ang = (2.0 * PI * k / 6f).toFloat()
            val rad = 0.18f
            val tx = cos(ang) * rad; val tz = sin(ang) * rad
            addTaperedTubeSegment(acc, tx, 0.06f, tz, 0.032f, 0.032f, tx * 1.15f, -0.52f, tz * 1.15f, 0.009f, 0.009f, 5, 1.05f, MatId.EMISSIVE)
        }
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // INTERNAL GEOMETRY HELPERS
    // =========================================================================

    private fun addTaperedTubeY(
        acc: MeshAccumulator,
        cx: Float, y0: Float, cz: Float,
        rx0: Float, rz0: Float, rx1: Float, rz1: Float, height: Float,
        slices: Int, rings: Int, mat: Float
    ) {
        val y1 = y0 + height
        for (i in 0 until rings) {
            val t0 = i.toFloat() / rings; val t1 = (i + 1).toFloat() / rings
            val yy0 = y0 + height * t0; val yy1 = y0 + height * t1
            val ax0 = rx0 + (rx1 - rx0) * t0; val az0 = rz0 + (rz1 - rz0) * t0
            val ax1 = rx0 + (rx1 - rx0) * t1; val az1 = rz0 + (rz1 - rz0) * t1
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                addTriCalc(acc, cx + ax0 * c0, yy0, cz + az0 * s0, 0f, t0, cx + ax1 * c0, yy1, cz + az1 * s0, 0f, t1, cx + ax1 * c1, yy1, cz + az1 * s1, 1f, t1, 1f, 1f, 1f, mat)
                addTriCalc(acc, cx + ax0 * c0, yy0, cz + az0 * s0, 0f, t0, cx + ax1 * c1, yy1, cz + az1 * s1, 1f, t1, cx + ax0 * c1, yy0, cz + az0 * s1, 1f, t0, 1f, 1f, 1f, mat)
            }
        }
        // Bottom & top caps
        for (j in 0 until slices) {
            val a0 = (2.0 * PI * j / slices).toFloat()
            val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            addTriCalc(acc, cx, y1, cz, 0.5f, 0.5f, cx + rx1 * c1, y1, cz + rz1 * s1, 1f, 1f, cx + rx1 * c0, y1, cz + rz1 * s0, 0f, 1f, 1f, 1f, 1f, mat)
            addTriCalc(acc, cx, y0, cz, 0.5f, 0.5f, cx + rx0 * c0, y0, cz + rz0 * s0, 0f, 0f, cx + rx0 * c1, y0, cz + rz0 * s1, 1f, 0f, 0.92f, 0.92f, 0.92f, mat)
        }
    }

    private fun addTaperedTubeSegment(
        acc: MeshAccumulator,
        x0: Float, y0: Float, z0: Float, rx0: Float, rz0: Float,
        x1: Float, y1: Float, z1: Float, rx1: Float, rz1: Float,
        slices: Int, shade: Float, mat: Float
    ) {
        val dx = x1 - x0; val dy = y1 - y0; val dz = z1 - z0
        val len = sqrt3(dx, dy, dz).coerceAtLeast(1e-5f)
        val fx = dx / len; val fy = dy / len; val fz = dz / len
        // Construct orthonormal basis (ux, uy, uz) and (vx, vy, vz) perpendicular to f
        val refX = if (abs(fy) < 0.9f) 0f else 1f
        val refY = if (abs(fy) < 0.9f) 1f else 0f
        val refZ = 0f
        var ux = fy * refZ - fz * refY
        var uy = fz * refX - fx * refZ
        var uz = fx * refY - fy * refX
        val uLen = sqrt3(ux, uy, uz).coerceAtLeast(1e-5f)
        ux /= uLen; uy /= uLen; uz /= uLen
        val vx = fy * uz - fz * uy
        val vy = fz * ux - fx * uz
        val vz = fx * uy - fy * ux

        for (j in 0 until slices) {
            val a0 = (2.0 * PI * j / slices).toFloat()
            val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val p00x = x0 + (ux * rx0 * c0 + vx * rz0 * s0); val p00y = y0 + (uy * rx0 * c0 + vy * rz0 * s0); val p00z = z0 + (uz * rx0 * c0 + vz * rz0 * s0)
            val p01x = x0 + (ux * rx0 * c1 + vx * rz0 * s1); val p01y = y0 + (uy * rx0 * c1 + vy * rz0 * s1); val p01z = z0 + (uz * rx0 * c1 + vz * rz0 * s1)
            val p10x = x1 + (ux * rx1 * c0 + vx * rz1 * s0); val p10y = y1 + (uy * rx1 * c0 + vy * rz1 * s0); val p10z = z1 + (uz * rx1 * c0 + vz * rz1 * s0)
            val p11x = x1 + (ux * rx1 * c1 + vx * rz1 * s1); val p11y = y1 + (uy * rx1 * c1 + vy * rz1 * s1); val p11z = z1 + (uz * rx1 * c1 + vz * rz1 * s1)
            addTriCalc(acc, p00x, p00y, p00z, 0f, 0f, p01x, p01y, p01z, 1f, 0f, p11x, p11y, p11z, 1f, 1f, shade, shade, shade, mat)
            addTriCalc(acc, p00x, p00y, p00z, 0f, 0f, p11x, p11y, p11z, 1f, 1f, p10x, p10y, p10z, 0f, 1f, shade, shade, shade, mat)
        }
    }

    private fun addFinBlade(
        acc: MeshAccumulator,
        xRootF: Float, xRootB: Float, yRoot: Float,
        xTip: Float, yTip: Float, zThick: Float, shade: Float
    ) {
        addTriCalc(acc, xRootF, yRoot, zThick, 0f, 0f, xRootB, yRoot, zThick, 1f, 0f, xTip, yTip, 0f, 0.5f, 1f, shade, shade, shade, MatId.SKIN_ORGANIC)
        addTriCalc(acc, xRootB, yRoot, -zThick, 1f, 0f, xRootF, yRoot, -zThick, 0f, 0f, xTip, yTip, 0f, 0.5f, 1f, shade, shade, shade, MatId.SKIN_ORGANIC)
        addTriCalc(acc, xRootF, yRoot, -zThick, 0f, 0f, xRootF, yRoot, zThick, 1f, 0f, xTip, yTip, 0f, 0.5f, 1f, shade * 1.05f, shade * 1.05f, shade * 1.05f, MatId.SKIN_ORGANIC)
    }

    private fun addDoubleTri(
        acc: MeshAccumulator,
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        shade: Float, mat: Float
    ) {
        addTriCalc(acc, x1, y1, z1, 0f, 0f, x2, y2, z2, 1f, 0f, x3, y3, z3, 0.5f, 1f, shade, shade, shade, mat)
        addTriCalc(acc, x1, y1 - 0.018f, z1, 0f, 0f, x3, y3 - 0.008f, z3, 0.5f, 1f, x2, y2 - 0.018f, z2, 1f, 0f, shade * 0.92f, shade * 0.92f, shade * 0.92f, mat)
    }
}
