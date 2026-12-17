package com.example.game.render3d

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * High-detail pre-baked mechanical/aerodynamic 3D VBO builders for:
 * Cars, SUVs, Pickups, Vans, Trucks, Motorcycles, Multi-Spoke Wheels,
 * Watercraft & Wind-Bellied Sails, Propeller Planes, Supersonic Jets, Helicopters, and Cockpits.
 */
object World3DVehicleMeshes {

    private fun sqrt3(x: Float, y: Float, z: Float): Float =
        kotlin.math.sqrt(x * x + y * y + z * z)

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

    private fun addQuadCalc(
        acc: MeshAccumulator,
        x1: Float, y1: Float, z1: Float, u1: Float, v1: Float,
        x2: Float, y2: Float, z2: Float, u2: Float, v2: Float,
        x3: Float, y3: Float, z3: Float, u3: Float, v3: Float,
        x4: Float, y4: Float, z4: Float, u4: Float, v4: Float,
        r: Float, g: Float, b: Float, mat: Float
    ) {
        addTriCalc(acc, x1, y1, z1, u1, v1, x2, y2, z2, u2, v2, x3, y3, z3, u3, v3, r, g, b, mat)
        addTriCalc(acc, x1, y1, z1, u1, v1, x3, y3, z3, u3, v3, x4, y4, z4, u4, v4, r, g, b, mat)
    }

    private fun addBoxMat(
        acc: MeshAccumulator,
        minX: Float, minY: Float, minZ: Float,
        maxX: Float, maxY: Float, maxZ: Float,
        r: Float, g: Float, b: Float, mat: Float
    ) {
        acc.addBox(minX, minY, minZ, maxX, maxY, maxZ, r, g, b, mat, uvScale = 1f)
    }

    // =========================================================================
    // 1. AUTOMOTIVE BODIES (-0.5..+0.5 in X/Y/Z, +Z forward)
    // =========================================================================

    /**
     * Sculpted sedan/sport chassis with real recessed wheel-arch cutouts, front aero splitter,
     * recessed dark grille mesh, sculpted hood power bulge, beltline crease & rear diffuser.
     */
    fun buildDetailedCarChassis(isSport: Boolean = false): PrimitiveMesh {
        val acc = MeshAccumulator(3400)
        // Z stations with tighter sampling around front & rear wheel wells (-0.31 and +0.31)
        val zs = floatArrayOf(-0.50f, -0.45f, -0.39f, -0.31f, -0.23f, -0.05f, 0.14f, 0.23f, 0.31f, 0.39f, 0.46f, 0.50f)
        val hw = floatArrayOf(0.44f, 0.48f, 0.495f, 0.505f, 0.50f, 0.50f, 0.50f, 0.505f, 0.505f, 0.49f, 0.45f, 0.39f)
        val yTop = floatArrayOf(0.36f, 0.43f, 0.47f, 0.49f, 0.49f, 0.50f, 0.47f, 0.41f, 0.35f, 0.27f, 0.16f, 0.04f)
        val yBelt = floatArrayOf(0.18f, 0.26f, 0.31f, 0.34f, 0.34f, 0.33f, 0.31f, 0.28f, 0.24f, 0.17f, 0.06f, -0.04f)
        val yArch = floatArrayOf(-0.34f, -0.46f, -0.20f, -0.05f, -0.20f, -0.49f, -0.49f, -0.22f, -0.06f, -0.22f, -0.46f, -0.34f)

        for (i in 0 until zs.lastIndex) {
            val z0 = zs[i]; val z1 = zs[i + 1]
            val w0 = hw[i]; val w1 = hw[i + 1]
            val t0 = yTop[i]; val t1 = yTop[i + 1]
            val b0 = yBelt[i]; val b1 = yBelt[i + 1]
            val a0 = yArch[i]; val a1 = yArch[i + 1]
            val u0 = i.toFloat() / zs.lastIndex; val u1 = (i + 1).toFloat() / zs.lastIndex

            // Center hood / trunk deck with subtle aero crown
            val bulge0 = if (z0 > 0.18f && z0 < 0.45f) (if (isSport) 0.04f else 0.025f) else 0f
            val bulge1 = if (z1 > 0.18f && z1 < 0.45f) (if (isSport) 0.04f else 0.025f) else 0f
            addQuadCalc(acc, -w0 * 0.55f, t0 + bulge0, z0, 0.25f, u0, -w1 * 0.55f, t1 + bulge1, z1, 0.25f, u1, w1 * 0.55f, t1 + bulge1, z1, 0.75f, u1, w0 * 0.55f, t0 + bulge0, z0, 0.75f, u0, 1f, 1f, 1f, MatId.CLEARCOAT)
            // Left & right fender shoulders
            addQuadCalc(acc, -w0 * 0.92f, t0, z0, 0f, u0, -w1 * 0.92f, t1, z1, 0f, u1, -w1 * 0.55f, t1 + bulge1, z1, 0.25f, u1, -w0 * 0.55f, t0 + bulge0, z0, 0.25f, u0, 0.98f, 0.98f, 0.99f, MatId.CLEARCOAT)
            addQuadCalc(acc, w0 * 0.55f, t0 + bulge0, z0, 0.75f, u0, w1 * 0.55f, t1 + bulge1, z1, 0.75f, u1, w1 * 0.92f, t1, z1, 1f, u1, w0 * 0.92f, t0, z0, 1f, u0, 0.98f, 0.98f, 0.99f, MatId.CLEARCOAT)
            // Upper tumblehome bevel
            addQuadCalc(acc, -w0, b0, z0, 0f, u0, -w1, b1, z1, 0f, u1, -w1 * 0.92f, t1, z1, 0.2f, u1, -w0 * 0.92f, t0, z0, 0.2f, u0, 0.95f, 0.95f, 0.96f, MatId.CLEARCOAT)
            addQuadCalc(acc, w0 * 0.92f, t0, z0, 0.8f, u0, w1 * 0.92f, t1, z1, 0.8f, u1, w1, b1, z1, 1f, u1, w0, b0, z0, 1f, u0, 0.95f, 0.95f, 0.96f, MatId.CLEARCOAT)
            // Lower side doors & sculpted wheel-arch flanks
            addQuadCalc(acc, -w0 * 0.96f, a0, z0, 0f, u0, -w1 * 0.96f, a1, z1, 0f, u1, -w1, b1, z1, 0.5f, u1, -w0, b0, z0, 0.5f, u0, 0.90f, 0.90f, 0.92f, MatId.CLEARCOAT)
            addQuadCalc(acc, w0, b0, z0, 0.5f, u0, w1, b1, z1, 0.5f, u1, w1 * 0.96f, a1, z1, 1f, u1, w0 * 0.96f, a0, z0, 1f, u0, 0.90f, 0.90f, 0.92f, MatId.CLEARCOAT)

            // Recessed dark wheel-well inner tubs above arches
            val inWell = (i in 1..4) || (i in 6..9)
            if (inWell) {
                val wIn = 0.72f
                addQuadCalc(acc, -w0 * 0.96f, a0, z0, 0f, 0f, -w0 * wIn, a0, z0, 1f, 0f, -w1 * wIn, a1, z1, 1f, 1f, -w1 * 0.96f, a1, z1, 0f, 1f, 0.16f, 0.17f, 0.19f, MatId.STANDARD)
                addQuadCalc(acc, w1 * 0.96f, a1, z1, 0f, 1f, w1 * wIn, a1, z1, 1f, 1f, w0 * wIn, a0, z0, 1f, 0f, w0 * 0.96f, a0, z0, 0f, 0f, 0.16f, 0.17f, 0.19f, MatId.STANDARD)
            }
            // Underfloor belly pan
            addQuadCalc(acc, -w0 * 0.72f, -0.49f, z0, 0f, 0f, w0 * 0.72f, -0.49f, z0, 1f, 0f, w1 * 0.72f, -0.49f, z1, 1f, 1f, -w1 * 0.72f, -0.49f, z1, 0f, 1f, 0.14f, 0.15f, 0.17f, MatId.STANDARD)
        }
        // Front fascia, dark recessed radiator grille & lower aero splitter
        addQuadCalc(acc, -0.39f, -0.34f, 0.50f, 0f, 0f, 0.39f, -0.34f, 0.50f, 1f, 0f, 0.39f, 0.04f, 0.50f, 1f, 1f, -0.39f, 0.04f, 0.50f, 0f, 1f, 0.88f, 0.88f, 0.90f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.26f, -0.24f, 0.49f, 0.26f, -0.02f, 0.515f, 0.12f, 0.14f, 0.16f, MatId.STANDARD)
        addBoxMat(acc, -0.42f, -0.48f, 0.46f, 0.42f, -0.36f, 0.525f, 0.15f, 0.16f, 0.18f, MatId.STANDARD)
        // Rear bumper fascia & dark lower diffuser
        addQuadCalc(acc, 0.44f, -0.34f, -0.50f, 0f, 0f, -0.44f, -0.34f, -0.50f, 1f, 0f, -0.44f, 0.36f, -0.50f, 1f, 1f, 0.44f, 0.36f, -0.50f, 0f, 1f, 0.84f, 0.84f, 0.86f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.36f, -0.48f, -0.52f, 0.36f, -0.32f, -0.48f, 0.14f, 0.15f, 0.17f, MatId.STANDARD)
        return acc.toPrimitiveMesh()
    }

    /**
     * Rugged SUV / Jeep lower body with dark fender-arch flares, upright nose & skid plate (-0.5..+0.5).
     */
    fun buildDetailedSuvChassis(): PrimitiveMesh {
        val acc = MeshAccumulator(3000)
        val zs = floatArrayOf(-0.50f, -0.42f, -0.31f, -0.20f, 0.20f, 0.31f, 0.42f, 0.50f)
        val hw = floatArrayOf(0.46f, 0.495f, 0.51f, 0.50f, 0.50f, 0.51f, 0.49f, 0.45f)
        val yTop = floatArrayOf(0.46f, 0.49f, 0.50f, 0.50f, 0.48f, 0.43f, 0.34f, 0.22f)
        val yArch = floatArrayOf(-0.32f, -0.48f, -0.02f, -0.48f, -0.48f, -0.02f, -0.48f, -0.30f)

        for (i in 0 until zs.lastIndex) {
            val z0 = zs[i]; val z1 = zs[i + 1]
            val w0 = hw[i]; val w1 = hw[i + 1]
            val t0 = yTop[i]; val t1 = yTop[i + 1]
            val a0 = yArch[i]; val a1 = yArch[i + 1]
            addQuadCalc(acc, -w0 * 0.94f, t0, z0, 0f, 0f, -w1 * 0.94f, t1, z1, 0f, 1f, w1 * 0.94f, t1, z1, 1f, 1f, w0 * 0.94f, t0, z0, 1f, 0f, 1f, 1f, 1f, MatId.CLEARCOAT)
            addQuadCalc(acc, -w0, t0 * 0.65f, z0, 0f, 0f, -w1, t1 * 0.65f, z1, 1f, 0f, -w1 * 0.94f, t1, z1, 1f, 1f, -w0 * 0.94f, t0, z0, 0f, 1f, 0.95f, 0.95f, 0.96f, MatId.CLEARCOAT)
            addQuadCalc(acc, w0 * 0.94f, t0, z0, 0f, 1f, w1 * 0.94f, t1, z1, 1f, 1f, w1, t1 * 0.65f, z1, 1f, 0f, w0, t0 * 0.65f, z0, 0f, 0f, 0.95f, 0.95f, 0.96f, MatId.CLEARCOAT)
            addQuadCalc(acc, -w0 * 0.96f, a0, z0, 0f, 0f, -w1 * 0.96f, a1, z1, 1f, 0f, -w1, t1 * 0.65f, z1, 1f, 1f, -w0, t0 * 0.65f, z0, 0f, 1f, 0.90f, 0.90f, 0.92f, MatId.CLEARCOAT)
            addQuadCalc(acc, w0, t0 * 0.65f, z0, 0f, 1f, w1, t1 * 0.65f, z1, 1f, 1f, w1 * 0.96f, a1, z1, 1f, 0f, w0 * 0.96f, a0, z0, 0f, 0f, 0.90f, 0.90f, 0.92f, MatId.CLEARCOAT)
            addQuadCalc(acc, -w0 * 0.72f, -0.49f, z0, 0f, 0f, w0 * 0.72f, -0.49f, z0, 1f, 0f, w1 * 0.72f, -0.49f, z1, 1f, 1f, -w1 * 0.72f, -0.49f, z1, 0f, 1f, 0.16f, 0.17f, 0.19f, MatId.STANDARD)
        }
        // Rugged matte black bumper + silver skid plate + front grille
        addQuadCalc(acc, -0.45f, -0.30f, 0.50f, 0f, 0f, 0.45f, -0.30f, 0.50f, 1f, 0f, 0.45f, 0.22f, 0.50f, 1f, 1f, -0.45f, 0.22f, 0.50f, 0f, 1f, 0.88f, 0.88f, 0.90f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.32f, -0.14f, 0.49f, 0.32f, 0.16f, 0.52f, 0.14f, 0.16f, 0.18f, MatId.STANDARD)
        addBoxMat(acc, -0.38f, -0.48f, 0.46f, 0.38f, -0.30f, 0.525f, 0.56f, 0.60f, 0.64f, MatId.STANDARD)
        addQuadCalc(acc, 0.46f, -0.32f, -0.50f, 0f, 0f, -0.46f, -0.32f, -0.50f, 1f, 0f, -0.46f, 0.46f, -0.50f, 1f, 1f, 0.46f, 0.46f, -0.50f, 0f, 1f, 0.84f, 0.84f, 0.86f, MatId.CLEARCOAT)
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted Pickup Truck lower chassis (-0.5..+0.5): contoured hood, wheel arches, and recessed rear cargo bed.
     */
    fun buildDetailedPickupBody(): PrimitiveMesh {
        val acc = MeshAccumulator(2400)
        // Front hood + cab floor section (z = -0.02..+0.50) with front wheel arches
        val zs = floatArrayOf(-0.02f, 0.22f, 0.31f, 0.40f, 0.48f, 0.50f)
        val hw = floatArrayOf(0.50f, 0.50f, 0.51f, 0.49f, 0.46f, 0.43f)
        val yTop = floatArrayOf(0.49f, 0.47f, 0.42f, 0.35f, 0.24f, 0.14f)
        val yArch = floatArrayOf(-0.48f, -0.22f, -0.02f, -0.22f, -0.48f, -0.32f)
        for (i in 0 until zs.lastIndex) {
            val z0 = zs[i]; val z1 = zs[i + 1]
            addQuadCalc(acc, -hw[i] * 0.94f, yTop[i], z0, 0f, 0f, -hw[i + 1] * 0.94f, yTop[i + 1], z1, 0f, 1f, hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, hw[i] * 0.94f, yTop[i], z0, 1f, 0f, 1f, 1f, 1f, MatId.CLEARCOAT)
            addQuadCalc(acc, -hw[i], yArch[i], z0, 0f, 0f, -hw[i + 1], yArch[i + 1], z1, 1f, 0f, -hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, -hw[i] * 0.94f, yTop[i], z0, 0f, 1f, 0.92f, 0.92f, 0.94f, MatId.CLEARCOAT)
            addQuadCalc(acc, hw[i] * 0.94f, yTop[i], z0, 0f, 1f, hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, hw[i + 1], yArch[i + 1], z1, 1f, 0f, hw[i], yArch[i], z0, 0f, 0f, 0.92f, 0.92f, 0.94f, MatId.CLEARCOAT)
        }
        // Front bumper & grille
        addQuadCalc(acc, -0.43f, -0.32f, 0.50f, 0f, 0f, 0.43f, -0.32f, 0.50f, 1f, 0f, 0.43f, 0.14f, 0.50f, 1f, 1f, -0.43f, 0.14f, 0.50f, 0f, 1f, 0.88f, 0.88f, 0.90f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.30f, -0.14f, 0.49f, 0.30f, 0.12f, 0.52f, 0.14f, 0.16f, 0.18f, MatId.STANDARD)
        // Recessed open cargo bed (z = -0.50..-0.02) with side bed walls & tailgate
        addBoxMat(acc, -0.48f, -0.38f, -0.50f, 0.48f, 0.14f, -0.02f, 0.20f, 0.22f, 0.25f, MatId.STANDARD) // bed floor & inner liner
        addBoxMat(acc, -0.50f, -0.32f, -0.50f, -0.41f, 0.48f, -0.02f, 0.94f, 0.94f, 0.96f, MatId.CLEARCOAT) // left bed wall
        addBoxMat(acc, 0.41f, -0.32f, -0.50f, 0.50f, 0.48f, -0.02f, 0.94f, 0.94f, 0.96f, MatId.CLEARCOAT) // right bed wall
        addBoxMat(acc, -0.42f, -0.30f, -0.50f, 0.42f, 0.46f, -0.44f, 0.90f, 0.90f, 0.92f, MatId.CLEARCOAT) // tailgate
        return acc.toPrimitiveMesh()
    }

    /**
     * Aerodynamic commercial/service Van body (-0.5..+0.5) with wheel-arch cutouts, sloped hood & tall cargo roof.
     */
    fun buildDetailedVanBody(): PrimitiveMesh {
        val acc = MeshAccumulator(2400)
        val zs = floatArrayOf(-0.50f, -0.40f, -0.31f, -0.22f, 0.20f, 0.31f, 0.40f, 0.50f)
        val hw = floatArrayOf(0.47f, 0.50f, 0.505f, 0.50f, 0.50f, 0.505f, 0.48f, 0.44f)
        val yTop = floatArrayOf(0.48f, 0.50f, 0.50f, 0.50f, 0.48f, 0.38f, 0.26f, 0.12f)
        val yArch = floatArrayOf(-0.34f, -0.48f, -0.06f, -0.48f, -0.48f, -0.06f, -0.48f, -0.32f)
        for (i in 0 until zs.lastIndex) {
            val z0 = zs[i]; val z1 = zs[i + 1]
            addQuadCalc(acc, -hw[i] * 0.94f, yTop[i], z0, 0f, 0f, -hw[i + 1] * 0.94f, yTop[i + 1], z1, 0f, 1f, hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, hw[i] * 0.94f, yTop[i], z0, 1f, 0f, 1f, 1f, 1f, MatId.CLEARCOAT)
            addQuadCalc(acc, -hw[i], yArch[i], z0, 0f, 0f, -hw[i + 1], yArch[i + 1], z1, 1f, 0f, -hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, -hw[i] * 0.94f, yTop[i], z0, 0f, 1f, 0.93f, 0.93f, 0.95f, MatId.CLEARCOAT)
            addQuadCalc(acc, hw[i] * 0.94f, yTop[i], z0, 0f, 1f, hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, hw[i + 1], yArch[i + 1], z1, 1f, 0f, hw[i], yArch[i], z0, 0f, 0f, 0.93f, 0.93f, 0.95f, MatId.CLEARCOAT)
            addQuadCalc(acc, -hw[i] * 0.72f, -0.49f, z0, 0f, 0f, hw[i] * 0.72f, -0.49f, z0, 1f, 0f, hw[i + 1] * 0.72f, -0.49f, z1, 1f, 1f, -hw[i + 1] * 0.72f, -0.49f, z1, 0f, 1f, 0.16f, 0.17f, 0.19f, MatId.STANDARD)
        }
        addQuadCalc(acc, -0.44f, -0.32f, 0.50f, 0f, 0f, 0.44f, -0.32f, 0.50f, 1f, 0f, 0.44f, 0.12f, 0.50f, 1f, 1f, -0.44f, 0.12f, 0.50f, 0f, 1f, 0.88f, 0.88f, 0.90f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.30f, -0.18f, 0.49f, 0.30f, 0.06f, 0.52f, 0.12f, 0.14f, 0.16f, MatId.STANDARD)
        addQuadCalc(acc, 0.47f, -0.34f, -0.50f, 0f, 0f, -0.47f, -0.34f, -0.50f, 1f, 0f, -0.47f, 0.48f, -0.50f, 1f, 1f, 0.47f, 0.48f, -0.50f, 0f, 1f, 0.84f, 0.84f, 0.86f, MatId.CLEARCOAT)
        return acc.toPrimitiveMesh()
    }

    /**
     * Aerodynamic Heavy Semi-Tractor Cab (-0.5..+0.5) with sloped hood, chrome radiator grille, and sleeper roof.
     */
    fun buildDetailedTruckCab(): PrimitiveMesh {
        val acc = MeshAccumulator(2000)
        // Lower tractor nose + cab apron
        val zs = floatArrayOf(-0.50f, -0.10f, 0.12f, 0.44f, 0.50f)
        val hw = floatArrayOf(0.48f, 0.50f, 0.50f, 0.47f, 0.44f)
        val yTop = floatArrayOf(0.48f, 0.48f, 0.16f, 0.08f, 0.02f)
        for (i in 0 until zs.lastIndex) {
            val z0 = zs[i]; val z1 = zs[i + 1]
            addQuadCalc(acc, -hw[i] * 0.94f, yTop[i], z0, 0f, 0f, -hw[i + 1] * 0.94f, yTop[i + 1], z1, 0f, 1f, hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, hw[i] * 0.94f, yTop[i], z0, 1f, 0f, 1f, 1f, 1f, MatId.CLEARCOAT)
            addQuadCalc(acc, -hw[i], -0.48f, z0, 0f, 0f, -hw[i + 1], -0.48f, z1, 1f, 0f, -hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, -hw[i] * 0.94f, yTop[i], z0, 0f, 1f, 0.92f, 0.92f, 0.94f, MatId.CLEARCOAT)
            addQuadCalc(acc, hw[i] * 0.94f, yTop[i], z0, 0f, 1f, hw[i + 1] * 0.94f, yTop[i + 1], z1, 1f, 1f, hw[i + 1], -0.48f, z1, 1f, 0f, hw[i], -0.48f, z0, 0f, 0f, 0.92f, 0.92f, 0.94f, MatId.CLEARCOAT)
        }
        // Chrome front grille & bumper
        addQuadCalc(acc, -0.44f, -0.48f, 0.50f, 0f, 0f, 0.44f, -0.48f, 0.50f, 1f, 0f, 0.44f, 0.02f, 0.50f, 1f, 1f, -0.44f, 0.02f, 0.50f, 0f, 1f, 0.88f, 0.88f, 0.90f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.32f, -0.32f, 0.49f, 0.32f, 0.01f, 0.52f, 0.78f, 0.82f, 0.86f, MatId.CLEARCOAT)
        // Front sloped windshield & side cab glass (-0.48..0.10 Z, y = 0.14..0.48)
        addBoxMat(acc, -0.42f, 0.16f, 0.10f, 0.42f, 0.45f, 0.14f, 0.16f, 0.28f, 0.40f, MatId.GLASS)
        return acc.toPrimitiveMesh()
    }

    /**
     * Aerodynamic framed automotive cabin (-0.5..+0.5) with painted structural A/B/C pillars,
     * contoured roof crown, and recessed dark tinted MatId.GLASS windows.
     */
    fun buildFramedCarCabin(): PrimitiveMesh {
        val acc = MeshAccumulator(1600)
        val bX = 0.50f; val tX = 0.40f
        val bZ0 = -0.50f; val bZ1 = 0.50f
        val tZ0 = -0.32f; val tZ1 = 0.20f
        val bY = -0.50f; val tY = 0.50f

        // Painted roof panel (MatId.CLEARCOAT)
        addQuadCalc(acc, -tX, tY, tZ1, 0f, 0f, tX, tY, tZ1, 1f, 0f, tX, tY, tZ0, 1f, 1f, -tX, tY, tZ0, 0f, 1f, 1f, 1f, 1f, MatId.CLEARCOAT)
        // Recessed tinted glass windshield, rear glass, left/right windows
        addQuadCalc(acc, -bX * 0.90f, bY + 0.04f, bZ1 - 0.02f, 0f, 0f, bX * 0.90f, bY + 0.04f, bZ1 - 0.02f, 1f, 0f, tX * 0.88f, tY - 0.04f, tZ1 - 0.01f, 1f, 1f, -tX * 0.88f, tY - 0.04f, tZ1 - 0.01f, 0f, 1f, 0.14f, 0.24f, 0.34f, MatId.GLASS)
        addQuadCalc(acc, bX * 0.90f, bY + 0.04f, bZ0 + 0.02f, 0f, 0f, -bX * 0.90f, bY + 0.04f, bZ0 + 0.02f, 1f, 0f, -tX * 0.88f, tY - 0.04f, tZ0 + 0.01f, 1f, 1f, tX * 0.88f, tY - 0.04f, tZ0 + 0.01f, 0f, 1f, 0.14f, 0.24f, 0.34f, MatId.GLASS)
        addQuadCalc(acc, -bX + 0.02f, bY + 0.04f, bZ0 + 0.04f, 0f, 0f, -bX + 0.02f, bY + 0.04f, bZ1 - 0.04f, 1f, 0f, -tX + 0.02f, tY - 0.04f, tZ1 - 0.02f, 0.85f, 1f, -tX + 0.02f, tY - 0.04f, tZ0 + 0.02f, 0.15f, 1f, 0.14f, 0.24f, 0.34f, MatId.GLASS)
        addQuadCalc(acc, bX - 0.02f, bY + 0.04f, bZ1 - 0.04f, 0f, 0f, bX - 0.02f, bY + 0.04f, bZ0 + 0.04f, 1f, 0f, tX - 0.02f, tY - 0.04f, tZ0 + 0.02f, 0.85f, 1f, tX - 0.02f, tY - 0.04f, tZ1 - 0.02f, 0.15f, 1f, 0.14f, 0.24f, 0.34f, MatId.GLASS)

        // Structural slanted A-pillars, B-pillars, and C-pillars
        for (side in floatArrayOf(-1f, 1f)) {
            val w = 0.032f
            val bx = side * (bX - 0.03f); val tx = side * (tX - 0.02f)
            // Slanted A-pillar from cowl to roof header
            val ax0 = minOf(bx, tx) - w; val ax1 = maxOf(bx, tx) + w
            addQuadCalc(acc, bx - w, bY, bZ1, 0f, 0f, bx + w, bY, bZ1, 1f, 0f, tx + w, tY, tZ1, 1f, 1f, tx - w, tY, tZ1, 0f, 1f, 0.96f, 0.96f, 0.98f, MatId.CLEARCOAT)
            addQuadCalc(acc, bx - w, bY, bZ1 - 0.07f, 0f, 0f, bx - w, bY, bZ1, 1f, 0f, tx - w, tY, tZ1, 1f, 1f, tx - w, tY, tZ1 - 0.06f, 0f, 1f, 0.92f, 0.92f, 0.94f, MatId.CLEARCOAT)
            addQuadCalc(acc, bx + w, bY, bZ1, 0f, 0f, bx + w, bY, bZ1 - 0.07f, 1f, 0f, tx + w, tY, tZ1 - 0.06f, 1f, 1f, tx + w, tY, tZ1, 0f, 1f, 0.92f, 0.92f, 0.94f, MatId.CLEARCOAT)
            // Center B-pillar (dark matte trim)
            addBoxMat(acc, side * 0.43f - 0.03f, bY + 0.02f, -0.045f, side * 0.43f + 0.03f, tY - 0.02f, 0.045f, 0.14f, 0.16f, 0.19f, MatId.STANDARD)
            // Slanted C-pillar
            addQuadCalc(acc, bx + w, bY, bZ0, 0f, 0f, bx - w, bY, bZ0, 1f, 0f, tx - w, tY, tZ0, 1f, 1f, tx + w, tY, tZ0, 0f, 1f, 0.94f, 0.94f, 0.96f, MatId.CLEARCOAT)
            addQuadCalc(acc, bx - w, bY, bZ0, 0f, 0f, bx - w, bY, bZ0 + 0.08f, 1f, 0f, tx - w, tY, tZ0 + 0.07f, 1f, 1f, tx - w, tY, tZ0, 0f, 1f, 0.90f, 0.90f, 0.92f, MatId.CLEARCOAT)
            addQuadCalc(acc, bx + w, bY, bZ0 + 0.08f, 0f, 0f, bx + w, bY, bZ0, 1f, 0f, tx + w, tY, tZ0, 1f, 1f, tx + w, tY, tZ0 + 0.07f, 0f, 1f, 0.90f, 0.90f, 0.92f, MatId.CLEARCOAT)
        }
        // Dark floor cap
        addQuadCalc(acc, -bX, bY, bZ0, 0f, 0f, bX, bY, bZ0, 1f, 0f, bX, bY, bZ1, 1f, 1f, -bX, bY, bZ1, 0f, 1f, 0.20f, 0.22f, 0.25f, MatId.STANDARD)
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // 2. SPINNING WHEELS (Beveled Tire + 5-Twin-Spoke Concave Alloy Rim + Brake Rotor)
    // =========================================================================

    /**
     * Beveled automotive tire rolling in Y-Z plane (axle along X, diameter = 1.0, width = 1.0).
     */
    fun buildTreadedTire(slices: Int = 20): PrimitiveMesh {
        val acc = MeshAccumulator(slices * 260)
        // Profile stations along X (-0.5..+0.5): inner rim lip -> sidewall -> shoulder -> center tread
        val xs = floatArrayOf(-0.50f, -0.48f, -0.34f, 0.34f, 0.48f, 0.50f)
        val rs = floatArrayOf(0.30f, 0.45f, 0.50f, 0.50f, 0.45f, 0.30f)
        for (i in 0 until xs.lastIndex) {
            val x0 = xs[i]; val x1 = xs[i + 1]
            val r0 = rs[i]; val r1 = rs[i + 1]
            val isTread = (i == 2)
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                val treadShade = if (isTread && j % 2 == 0) 0.86f else if (isTread) 1.04f else 0.94f
                addTriCalc(acc, x0, r0 * c0, r0 * s0, 0f, 0f, x0, r0 * c1, r0 * s1, 1f, 0f, x1, r1 * c1, r1 * s1, 1f, 1f, treadShade, treadShade, treadShade, MatId.STANDARD)
                addTriCalc(acc, x0, r0 * c0, r0 * s0, 0f, 0f, x1, r1 * c1, r1 * s1, 1f, 1f, x1, r1 * c0, r1 * s0, 0f, 1f, treadShade, treadShade, treadShade, MatId.STANDARD)
            }
        }
        // Inner barrel wall at radius 0.30
        for (j in 0 until slices) {
            val a0 = (2.0 * PI * j / slices).toFloat()
            val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            addTriCalc(acc, 0.50f, 0.30f * c0, 0.30f * s0, 0f, 0f, 0.50f, 0.30f * c1, 0.30f * s1, 1f, 0f, -0.50f, 0.30f * c1, 0.30f * s1, 1f, 1f, 0.55f, 0.55f, 0.58f, MatId.STANDARD)
            addTriCalc(acc, 0.50f, 0.30f * c0, 0.30f * s0, 0f, 0f, -0.50f, 0.30f * c1, 0.30f * s1, 1f, 1f, -0.50f, 0.30f * c0, 0.30f * s0, 0f, 1f, 0.55f, 0.55f, 0.58f, MatId.STANDARD)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * 5-twin-spoke concave alloy wheel rim + machined lip + center lug hub + recessed brake disc rotor (X axle).
     */
    fun buildMultiSpokeAlloyRim(): PrimitiveMesh {
        val acc = MeshAccumulator(1800)
        val lipSlices = 18
        // Outer polished alloy rim barrel lip at X = -0.50..+0.50, radius 0.50
        for (j in 0 until lipSlices) {
            val a0 = (2.0 * PI * j / lipSlices).toFloat()
            val a1 = (2.0 * PI * (j + 1) / lipSlices).toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            addQuadCalc(acc, -0.50f, 0.50f * c0, 0.50f * s0, 0f, 0f, -0.50f, 0.50f * c1, 0.50f * s1, 1f, 0f, 0.50f, 0.50f * c1, 0.50f * s1, 1f, 1f, 0.50f, 0.50f * c0, 0.50f * s0, 0f, 1f, 1f, 1f, 1f, MatId.CLEARCOAT)
        }
        // Center metallic brake disc rotor inside wheel + center lug hubs on both faces
        addBoxMat(acc, -0.20f, -0.34f, -0.34f, 0.20f, 0.34f, 0.34f, 0.36f, 0.38f, 0.42f, MatId.STANDARD)
        addBoxMat(acc, -0.51f, -0.14f, -0.14f, 0.51f, 0.14f, 0.14f, 0.86f, 0.88f, 0.92f, MatId.CLEARCOAT)
        // 5 radially oriented tapered spokes visible on both wheel faces
        for (k in 0 until 5) {
            val ang = (2.0 * PI * k / 5.0).toFloat()
            val ca = cos(ang); val sa = sin(ang)
            val py = -sa; val pz = ca
            val rIn = 0.11f; val rOut = 0.49f
            val hwIn = 0.052f; val hwOut = 0.034f
            val yIn = rIn * ca; val zIn = rIn * sa
            val yOut = rOut * ca; val zOut = rOut * sa
            // Outer (+X) and Inner (-X) wheel faces
            addQuadCalc(acc, 0.46f, yIn - py * hwIn, zIn - pz * hwIn, 0f, 0f, 0.51f, yOut - py * hwOut, zOut - pz * hwOut, 1f, 0f, 0.51f, yOut + py * hwOut, zOut + pz * hwOut, 1f, 1f, 0.46f, yIn + py * hwIn, zIn + pz * hwIn, 0f, 1f, 1f, 1f, 1f, MatId.CLEARCOAT)
            addQuadCalc(acc, -0.46f, yIn + py * hwIn, zIn + pz * hwIn, 0f, 1f, -0.51f, yOut + py * hwOut, zOut + pz * hwOut, 1f, 1f, -0.51f, yOut - py * hwOut, zOut - pz * hwOut, 1f, 0f, -0.46f, yIn - py * hwIn, zIn - pz * hwIn, 0f, 0f, 1f, 1f, 1f, MatId.CLEARCOAT)
        }
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // 3. MOTORCYCLE FRAME (+Z forward)
    // =========================================================================

    /**
     * Contoured sportbike/motorcycle chassis (-0.5..+0.5):
     * curved fuel tank, aerodynamic front fairing cowl, twin-spar frame, contoured saddle & upswept tail.
     */
    fun buildSculptedMotoFrame(): PrimitiveMesh {
        val acc = MeshAccumulator(1400)
        // Sculpted main body spine + fuel tank + front nose + upswept tail
        val zs = floatArrayOf(-0.50f, -0.34f, -0.12f, 0.10f, 0.28f, 0.44f, 0.50f)
        val ys = floatArrayOf(0.24f, 0.12f, 0.04f, 0.26f, 0.28f, 0.22f, 0.08f)
        val rx = floatArrayOf(0.14f, 0.26f, 0.30f, 0.38f, 0.34f, 0.26f, 0.08f)
        val ry = floatArrayOf(0.10f, 0.14f, 0.24f, 0.24f, 0.26f, 0.22f, 0.09f)
        val slices = 10
        for (i in 0 until zs.lastIndex) {
            val shade = if (i == 1 || i == 2) 0.45f else 1.0f // darker sculpted seat area vs glossy tank/fairing
            val mat = if (i == 1) MatId.STANDARD else MatId.CLEARCOAT
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                addTriCalc(acc, rx[i] * c0, ys[i] + ry[i] * s0, zs[i], 0f, 0f, rx[i] * c1, ys[i] + ry[i] * s1, zs[i], 1f, 0f, rx[i + 1] * c1, ys[i + 1] + ry[i + 1] * s1, zs[i + 1], 1f, 1f, shade, shade, shade, mat)
                addTriCalc(acc, rx[i] * c0, ys[i] + ry[i] * s0, zs[i], 0f, 0f, rx[i + 1] * c1, ys[i + 1] + ry[i + 1] * s1, zs[i + 1], 1f, 1f, rx[i + 1] * c0, ys[i + 1] + ry[i + 1] * s0, zs[i + 1], 0f, 1f, shade, shade, shade, mat)
            }
        }
        // Engine crankblock & dual brushed exhaust cans
        addBoxMat(acc, -0.26f, -0.44f, -0.14f, 0.26f, 0.02f, 0.20f, 0.24f, 0.26f, 0.30f, MatId.STANDARD)
        addBoxMat(acc, -0.34f, -0.28f, -0.48f, -0.22f, -0.14f, -0.05f, 0.72f, 0.76f, 0.80f, MatId.CLEARCOAT)
        addBoxMat(acc, 0.22f, -0.28f, -0.48f, 0.34f, -0.14f, -0.05f, 0.72f, 0.76f, 0.80f, MatId.CLEARCOAT)
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // 4. WATERCRAFT HULLS & CURVED SAILS (+Z bow, -Z transom)
    // =========================================================================

    /**
     * High-detail flared deep-V boat hull (-0.5..+0.5) with spray rails, curved sheer,
     * recessed teak deck cockpit well, gunwale rim, and sculpted stern transom.
     */
    fun buildSculptedBoatHull(): PrimitiveMesh {
        val acc = MeshAccumulator(1400)
        val zs = floatArrayOf(-0.50f, -0.30f, -0.05f, 0.20f, 0.38f, 0.50f)
        val deckW = floatArrayOf(0.42f, 0.49f, 0.50f, 0.40f, 0.20f, 0.025f)
        val chineW = floatArrayOf(0.32f, 0.36f, 0.35f, 0.24f, 0.10f, 0.01f)
        val yTop = floatArrayOf(0.42f, 0.44f, 0.46f, 0.50f, 0.55f, 0.62f)
        val yChine = floatArrayOf(-0.18f, -0.22f, -0.24f, -0.16f, -0.02f, 0.18f)
        val yKeel = floatArrayOf(-0.38f, -0.46f, -0.49f, -0.40f, -0.20f, 0.10f)

        for (i in 0 until zs.lastIndex) {
            val z0 = zs[i]; val z1 = zs[i + 1]
            val u0 = i.toFloat() / zs.lastIndex; val u1 = (i + 1).toFloat() / zs.lastIndex
            // Foredeck & teak floor inside cockpit
            val deckMat = if (i < 3) MatId.WOOD else MatId.CLEARCOAT
            val deckY0 = if (i < 2) yTop[i] - 0.14f else yTop[i]
            val deckY1 = if (i < 2) yTop[i + 1] - 0.14f else yTop[i + 1]
            addQuadCalc(acc, -deckW[i] * 0.86f, deckY0, z0, 0f, u0, -deckW[i + 1] * 0.86f, deckY1, z1, 0f, u1, deckW[i + 1] * 0.86f, deckY1, z1, 1f, u1, deckW[i] * 0.86f, deckY0, z0, 1f, u0, 1f, 1f, 1f, deckMat)
            // Left & right gunwale cap rails
            addQuadCalc(acc, -deckW[i], yTop[i], z0, 0f, u0, -deckW[i + 1], yTop[i + 1], z1, 0f, u1, -deckW[i + 1] * 0.86f, yTop[i + 1], z1, 1f, u1, -deckW[i] * 0.86f, yTop[i], z0, 1f, u0, 0.94f, 0.94f, 0.96f, MatId.CLEARCOAT)
            addQuadCalc(acc, deckW[i] * 0.86f, yTop[i], z0, 0f, u0, deckW[i + 1] * 0.86f, yTop[i + 1], z1, 0f, u1, deckW[i + 1], yTop[i + 1], z1, 1f, u1, deckW[i], yTop[i], z0, 1f, u0, 0.94f, 0.94f, 0.96f, MatId.CLEARCOAT)
            // Upper flared hull freeboard
            addQuadCalc(acc, -chineW[i], yChine[i], z0, 0f, u0, -chineW[i + 1], yChine[i + 1], z1, 1f, u1, -deckW[i + 1], yTop[i + 1], z1, 1f, 1f, -deckW[i], yTop[i], z0, 0f, 1f, 1f, 1f, 1f, MatId.CLEARCOAT)
            addQuadCalc(acc, deckW[i], yTop[i], z0, 0f, 1f, deckW[i + 1], yTop[i + 1], z1, 1f, 1f, chineW[i + 1], yChine[i + 1], z1, 1f, u1, chineW[i], yChine[i], z0, 0f, u0, 1f, 1f, 1f, MatId.CLEARCOAT)
            // Deep-V lower keel planing strake
            addQuadCalc(acc, 0f, yKeel[i], z0, 0f, u0, 0f, yKeel[i + 1], z1, 1f, u1, -chineW[i + 1], yChine[i + 1], z1, 1f, 1f, -chineW[i], yChine[i], z0, 0f, 1f, 0.82f, 0.86f, 0.90f, MatId.CLEARCOAT)
            addQuadCalc(acc, chineW[i], yChine[i], z0, 0f, 1f, chineW[i + 1], yChine[i + 1], z1, 1f, 1f, 0f, yKeel[i + 1], z1, 1f, u1, 0f, yKeel[i], z0, 0f, u0, 0.82f, 0.86f, 0.90f, MatId.CLEARCOAT)
        }
        // Flat stern transom
        addQuadCalc(acc, chineW[0], yChine[0], zs[0], 0f, 0f, -chineW[0], yChine[0], zs[0], 1f, 0f, -deckW[0], yTop[0], zs[0], 1f, 1f, deckW[0], yTop[0], zs[0], 0f, 1f, 0.90f, 0.90f, 0.92f, MatId.CLEARCOAT)
        return acc.toPrimitiveMesh()
    }

    /**
     * Wind-filled billowing curved triangular sail (double-sided, -0.5..+0.5 in Y and Z).
     */
    fun buildCurvedSail(): PrimitiveMesh {
        val acc = MeshAccumulator(640)
        val rows = 6
        val cols = 4
        for (i in 0 until rows) {
            val t0 = i.toFloat() / rows // 0=foot(-0.5), 1=head(+0.5)
            val t1 = (i + 1).toFloat() / rows
            val y0 = -0.5f + t0
            val y1 = -0.5f + t1
            val chord0 = (1f - t0 * 0.94f)
            val chord1 = (1f - t1 * 0.94f)
            val battenShade = if (i % 2 == 0) 0.97f else 1.0f
            for (j in 0 until cols) {
                val u0 = j.toFloat() / cols; val u1 = (j + 1).toFloat() / cols
                val z00 = 0.5f - u0 * chord0; val z01 = 0.5f - u1 * chord0
                val z10 = 0.5f - u0 * chord1; val z11 = 0.5f - u1 * chord1
                val belly00 = sin(u0 * PI).toFloat() * sin((1f - t0 * 0.7f) * PI * 0.8f).toFloat() * 0.42f
                val belly01 = sin(u1 * PI).toFloat() * sin((1f - t0 * 0.7f) * PI * 0.8f).toFloat() * 0.42f
                val belly10 = sin(u0 * PI).toFloat() * sin((1f - t1 * 0.7f) * PI * 0.8f).toFloat() * 0.42f
                val belly11 = sin(u1 * PI).toFloat() * sin((1f - t1 * 0.7f) * PI * 0.8f).toFloat() * 0.42f
                addQuadCalc(acc, belly00, y0, z00, u0, t0, belly01, y0, z01, u1, t0, belly11, y1, z11, u1, t1, belly10, y1, z10, u0, t1, battenShade, battenShade, battenShade, MatId.STANDARD)
                addQuadCalc(acc, belly01 - 0.02f, y0, z01, u1, t0, belly00 - 0.02f, y0, z00, u0, t0, belly10 - 0.02f, y1, z10, u0, t1, belly11 - 0.02f, y1, z11, u1, t1, battenShade * 0.93f, battenShade * 0.93f, battenShade * 0.93f, MatId.STANDARD)
            }
        }
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // 5. AIRCRAFT (Supersonic Jet, Bubble Canopy, Prop Plane, Twisted Prop, Helicopter)
    // =========================================================================

    /**
     * Unified Supersonic Fighter / Executive Jet airframe (-0.5..+0.5 in X/Y/Z, +Z nose):
     * sharp ogive radome nose, twin cheek intakes, blended LERX + swept delta wings,
     * canted twin tail fins, horizontal stabilators, and twin metallic exhaust nozzles.
     */
    fun buildSupersonicJetAirframe(): PrimitiveMesh {
        val acc = MeshAccumulator(3200)
        // 1) Central sleek blended fuselage along Z (-0.50..+0.50)
        val zs = floatArrayOf(-0.50f, -0.36f, -0.10f, 0.14f, 0.30f, 0.42f, 0.50f)
        val rx = floatArrayOf(0.11f, 0.15f, 0.18f, 0.15f, 0.10f, 0.055f, 0.008f)
        val ry = floatArrayOf(0.11f, 0.16f, 0.19f, 0.17f, 0.13f, 0.065f, 0.008f)
        val slices = 12
        for (i in 0 until zs.lastIndex) {
            val shade = if (i == zs.lastIndex - 1) 0.55f else 1.0f // dark radome nose tip
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                addTriCalc(acc, rx[i] * c0, ry[i] * s0, zs[i], 0f, 0f, rx[i] * c1, ry[i] * s1, zs[i], 1f, 0f, rx[i + 1] * c1, ry[i + 1] * s1, zs[i + 1], 1f, 1f, shade, shade, shade, MatId.CLEARCOAT)
                addTriCalc(acc, rx[i] * c0, ry[i] * s0, zs[i], 0f, 0f, rx[i + 1] * c1, ry[i + 1] * s1, zs[i + 1], 1f, 1f, rx[i + 1] * c0, ry[i + 1] * s0, zs[i + 1], 0f, 1f, shade, shade, shade, MatId.CLEARCOAT)
            }
        }
        // 2) Twin side cheek air-intake ducts & dark metallic exhaust nozzles
        for (side in floatArrayOf(-1f, 1f)) {
            addBoxMat(acc, minOf(side * 0.08f, side * 0.21f), -0.10f, -0.46f, maxOf(side * 0.08f, side * 0.21f), 0.09f, 0.22f, 0.92f, 0.94f, 0.96f, MatId.CLEARCOAT)
            // Intake mouth opening (+Z)
            addBoxMat(acc, minOf(side * 0.10f, side * 0.19f), -0.07f, 0.20f, maxOf(side * 0.10f, side * 0.19f), 0.06f, 0.23f, 0.10f, 0.12f, 0.15f, MatId.STANDARD)
            // Exhaust nozzle ring (-Z)
            addBoxMat(acc, minOf(side * 0.05f, side * 0.17f), -0.08f, -0.52f, maxOf(side * 0.05f, side * 0.17f), 0.08f, -0.45f, 0.28f, 0.30f, 0.34f, MatId.STANDARD)
        }
        // 3) Swept supersonic delta main wings (-0.50..+0.50 X) + wingtip missile rails
        for (side in floatArrayOf(-1f, 1f)) {
            val xr = side * 0.15f; val xt = side * 0.50f
            val zfr = 0.22f; val zbr = -0.32f
            val zft = -0.14f; val zbt = -0.38f
            val thR = 0.045f; val thT = 0.015f
            if (side > 0f) {
                addQuadCalc(acc, xr, thR, zfr, 0f, 0f, xr, thR, zbr, 0f, 1f, xt, thT, zbt, 1f, 1f, xt, thT, zft, 1f, 0f, 1f, 1f, 1f, MatId.CLEARCOAT)
                addQuadCalc(acc, xr, -thR, zbr, 0f, 1f, xr, -thR, zfr, 0f, 0f, xt, -thT, zft, 1f, 0f, xt, -thT, zbt, 1f, 1f, 0.86f, 0.88f, 0.90f, MatId.CLEARCOAT)
                addQuadCalc(acc, xr, -thR, zfr, 0f, 0f, xr, thR, zfr, 0f, 1f, xt, thT, zft, 1f, 1f, xt, -thT, zft, 1f, 0f, 0.96f, 0.96f, 0.98f, MatId.CLEARCOAT)
            } else {
                addQuadCalc(acc, xr, thR, zbr, 0f, 1f, xr, thR, zfr, 0f, 0f, xt, thT, zft, 1f, 0f, xt, thT, zbt, 1f, 1f, 1f, 1f, 1f, MatId.CLEARCOAT)
                addQuadCalc(acc, xr, -thR, zfr, 0f, 0f, xr, -thR, zbr, 0f, 1f, xt, -thT, zbt, 1f, 1f, xt, -thT, zft, 1f, 0f, 0.86f, 0.88f, 0.90f, MatId.CLEARCOAT)
                addQuadCalc(acc, xr, thR, zfr, 0f, 1f, xr, -thR, zfr, 0f, 0f, xt, -thT, zft, 1f, 0f, xt, thT, zft, 1f, 1f, 0.96f, 0.96f, 0.98f, MatId.CLEARCOAT)
            }
            // Canted twin vertical tail fins
            val vbX = side * 0.14f; val vtX = side * 0.24f
            addQuadCalc(acc, vbX - 0.015f, 0.08f, -0.22f, 0f, 0f, vbX - 0.015f, 0.08f, -0.48f, 1f, 0f, vtX - 0.01f, 0.50f, -0.50f, 1f, 1f, vtX - 0.01f, 0.50f, -0.36f, 0f, 1f, 0.92f, 0.93f, 0.96f, MatId.CLEARCOAT)
            addQuadCalc(acc, vbX + 0.015f, 0.08f, -0.48f, 1f, 0f, vbX + 0.015f, 0.08f, -0.22f, 0f, 0f, vtX + 0.01f, 0.50f, -0.36f, 0f, 1f, vtX + 0.01f, 0.50f, -0.50f, 1f, 1f, 0.92f, 0.93f, 0.96f, MatId.CLEARCOAT)
            // Rear horizontal stabilators
            val sxr = side * 0.14f; val sxt = side * 0.34f
            addBoxMat(acc, minOf(sxr, sxt), -0.02f, -0.48f, maxOf(sxr, sxt), 0.02f, -0.34f, 0.90f, 0.91f, 0.94f, MatId.CLEARCOAT)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Teardrop fighter/jet bubble glass canopy (-0.5..+0.5).
     */
    fun buildJetBubbleCanopy(rings: Int = 10, slices: Int = 14): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72)
        for (i in 0 until rings) {
            val t0 = i.toFloat() / rings; val t1 = (i + 1).toFloat() / rings
            val z0 = -0.5f + t0; val z1 = -0.5f + t1
            val rx0 = 0.48f * sin(t0.toDouble().pow(0.70) * PI).toFloat().coerceAtLeast(0.02f)
            val rx1 = 0.48f * sin(t1.toDouble().pow(0.70) * PI).toFloat().coerceAtLeast(0.02f)
            val ry0 = 0.94f * sin(t0.toDouble().pow(0.66) * PI).toFloat().coerceAtLeast(0.02f)
            val ry1 = 0.94f * sin(t1.toDouble().pow(0.66) * PI).toFloat().coerceAtLeast(0.02f)
            for (j in 0 until slices) {
                val a0 = (PI * j / slices).toFloat()
                val a1 = (PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                addTriCalc(acc, rx0 * c0, -0.46f + ry0 * s0, z0, t0, j.toFloat() / slices, rx0 * c1, -0.46f + ry0 * s1, z0, t0, (j + 1).toFloat() / slices, rx1 * c1, -0.46f + ry1 * s1, z1, t1, (j + 1).toFloat() / slices, 1f, 1f, 1f, MatId.GLASS)
                addTriCalc(acc, rx0 * c0, -0.46f + ry0 * s0, z0, t0, j.toFloat() / slices, rx1 * c1, -0.46f + ry1 * s1, z1, t1, (j + 1).toFloat() / slices, rx1 * c0, -0.46f + ry1 * s0, z1, t1, j.toFloat() / slices, 1f, 1f, 1f, MatId.GLASS)
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Aerobatic/bush Propeller Aircraft fuselage + tapered engine cowling + wings + empennage (-0.5..+0.5).
     */
    fun buildPropPlaneAirframe(): PrimitiveMesh {
        val acc = MeshAccumulator(2400)
        // 1) Fuselage from tail (-0.50) to cowling nose (+0.50)
        val zs = floatArrayOf(-0.50f, -0.30f, -0.05f, 0.22f, 0.42f, 0.50f)
        val rx = floatArrayOf(0.03f, 0.07f, 0.11f, 0.13f, 0.12f, 0.08f)
        val ry = floatArrayOf(0.05f, 0.09f, 0.14f, 0.16f, 0.14f, 0.09f)
        val slices = 12
        for (i in 0 until zs.lastIndex) {
            val shade = if (i == zs.lastIndex - 1) 0.85f else 1f
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                addTriCalc(acc, rx[i] * c0, ry[i] * s0, zs[i], 0f, 0f, rx[i] * c1, ry[i] * s1, zs[i], 1f, 0f, rx[i + 1] * c1, ry[i + 1] * s1, zs[i + 1], 1f, 1f, shade, shade, shade, MatId.CLEARCOAT)
                addTriCalc(acc, rx[i] * c0, ry[i] * s0, zs[i], 0f, 0f, rx[i + 1] * c1, ry[i + 1] * s1, zs[i + 1], 1f, 1f, rx[i + 1] * c0, ry[i + 1] * s0, zs[i + 1], 0f, 1f, shade, shade, shade, MatId.CLEARCOAT)
            }
        }
        // Dark radiator cowling face (+Z)
        addBoxMat(acc, -0.06f, -0.06f, 0.49f, 0.06f, 0.04f, 0.505f, 0.14f, 0.16f, 0.18f, MatId.STANDARD)
        // 2) Cambered tapered main wings with subtle dihedral
        for (side in floatArrayOf(-1f, 1f)) {
            val xr = side * 0.11f; val xt = side * 0.50f
            addQuadCalc(acc, minOf(xr, xt), 0.02f, 0.24f, 0f, 0f, maxOf(xr, xt), 0.05f, 0.20f, 1f, 0f, maxOf(xr, xt), 0.05f, -0.04f, 1f, 1f, minOf(xr, xt), 0.02f, -0.06f, 0f, 1f, 0.98f, 0.98f, 0.99f, MatId.CLEARCOAT)
            addQuadCalc(acc, minOf(xr, xt), -0.03f, -0.06f, 0f, 1f, maxOf(xr, xt), 0.01f, -0.04f, 1f, 1f, maxOf(xr, xt), 0.01f, 0.20f, 1f, 0f, minOf(xr, xt), -0.03f, 0.24f, 0f, 0f, 0.88f, 0.90f, 0.92f, MatId.CLEARCOAT)
            // Tailplane horizontal stabilizer
            val sxr = side * 0.04f; val sxt = side * 0.22f
            addBoxMat(acc, minOf(sxr, sxt), 0.01f, -0.49f, maxOf(sxr, sxt), 0.04f, -0.35f, 0.94f, 0.94f, 0.96f, MatId.CLEARCOAT)
        }
        // 3) Swept vertical tail stabilizer
        addQuadCalc(acc, -0.015f, 0.02f, -0.32f, 0f, 0f, -0.015f, 0.02f, -0.50f, 1f, 0f, -0.01f, 0.42f, -0.50f, 1f, 1f, -0.01f, 0.42f, -0.40f, 0f, 1f, 0.96f, 0.96f, 0.98f, MatId.CLEARCOAT)
        addQuadCalc(acc, 0.015f, 0.02f, -0.50f, 1f, 0f, 0.015f, 0.02f, -0.32f, 0f, 0f, 0.01f, 0.42f, -0.40f, 0f, 1f, 0.01f, 0.42f, -0.50f, 1f, 1f, 0.96f, 0.96f, 0.98f, MatId.CLEARCOAT)
        return acc.toPrimitiveMesh()
    }

    /**
     * Aerodynamic 3-blade twisted propeller + conical nose spinner (-0.5..+0.5 in X/Y, spin around Z).
     */
    fun buildTwistedPropeller(): PrimitiveMesh {
        val acc = MeshAccumulator(720)
        // Nose cone spinner
        val slices = 10
        for (j in 0 until slices) {
            val a0 = (2.0 * PI * j / slices).toFloat()
            val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
            val c0 = cos(a0); val s0 = sin(a0); val c1 = cos(a1); val s1 = sin(a1)
            addTriCalc(acc, 0.09f * c0, 0.09f * s0, -0.10f, 0f, 0f, 0.09f * c1, 0.09f * s1, -0.10f, 1f, 0f, 0f, 0f, 0.22f, 0.5f, 1f, 0.95f, 0.95f, 0.98f, MatId.CLEARCOAT)
        }
        // 3 swept blades spaced 120 deg apart
        for (b in 0 until 3) {
            val a = (2.0 * PI * b / 3.0).toFloat()
            val ca = cos(a); val sa = sin(a)
            val px = -sa; val py = ca
            val x1 = ca * 0.06f; val y1 = sa * 0.06f
            val x2 = ca * 0.48f; val y2 = sa * 0.48f
            val w1 = 0.055f; val w2 = 0.026f
            addQuadCalc(acc, x1 - px * w1, y1 - py * w1, -0.02f, 0f, 0f, x1 + px * w1, y1 + py * w1, 0.02f, 1f, 0f, x2 + px * w2, y2 + py * w2, 0.01f, 1f, 1f, x2 - px * w2, y2 - py * w2, -0.01f, 0f, 1f, 0.22f, 0.24f, 0.28f, MatId.CLEARCOAT)
            addQuadCalc(acc, x1 + px * w1, y1 + py * w1, 0.02f, 1f, 0f, x1 - px * w1, y1 - py * w1, -0.02f, 0f, 0f, x2 - px * w2, y2 - py * w2, -0.01f, 0f, 1f, x2 + px * w2, y2 + py * w2, 0.01f, 1f, 1f, 0.22f, 0.24f, 0.28f, MatId.CLEARCOAT)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted turbine Helicopter fuselage (-0.5..+0.5 along Z):
     * teardrop glazed cockpit nose, dorsal twin-turbine doghouse fairing, tapered tail boom & vertical fin.
     */
    fun buildSculptedHeliFuselage(): PrimitiveMesh {
        val acc = MeshAccumulator(2200)
        // Teardrop cabin + tail boom along Z (-0.50 tail -> +0.50 nose)
        val zs = floatArrayOf(-0.50f, -0.38f, -0.16f, -0.04f, 0.14f, 0.34f, 0.46f, 0.50f)
        val rx = floatArrayOf(0.035f, 0.045f, 0.065f, 0.24f, 0.32f, 0.28f, 0.14f, 0.02f)
        val ry = floatArrayOf(0.04f, 0.055f, 0.08f, 0.28f, 0.34f, 0.26f, 0.13f, 0.02f)
        val yOff = floatArrayOf(0.10f, 0.08f, 0.06f, 0.02f, 0.0f, -0.04f, -0.10f, -0.14f)
        val slices = 12
        for (i in 0 until zs.lastIndex) {
            val isCanopyZone = i >= 4
            for (j in 0 until slices) {
                val a0 = (2.0 * PI * j / slices).toFloat()
                val a1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                val midSin = (s0 + s1) * 0.5f
                val mat = if (isCanopyZone && midSin > -0.15f) MatId.GLASS else MatId.CLEARCOAT
                val shade = if (mat == MatId.GLASS) 0.22f else 1f
                addTriCalc(acc, rx[i] * c0, yOff[i] + ry[i] * s0, zs[i], 0f, 0f, rx[i] * c1, yOff[i] + ry[i] * s1, zs[i], 1f, 0f, rx[i + 1] * c1, yOff[i + 1] + ry[i + 1] * s1, zs[i + 1], 1f, 1f, shade, if (mat == MatId.GLASS) 0.45f else shade, if (mat == MatId.GLASS) 0.62f else shade, mat)
                addTriCalc(acc, rx[i] * c0, yOff[i] + ry[i] * s0, zs[i], 0f, 0f, rx[i + 1] * c1, yOff[i + 1] + ry[i + 1] * s1, zs[i + 1], 1f, 1f, rx[i + 1] * c0, yOff[i + 1] + ry[i + 1] * s0, zs[i + 1], 0f, 1f, shade, if (mat == MatId.GLASS) 0.45f else shade, if (mat == MatId.GLASS) 0.62f else shade, mat)
            }
        }
        // Dorsal turbine cowling fairing above cabin + vertical tail fin + horizontal tailplanes
        addBoxMat(acc, -0.16f, 0.26f, -0.14f, 0.16f, 0.44f, 0.16f, 0.86f, 0.88f, 0.92f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.025f, 0.08f, -0.50f, 0.025f, 0.44f, -0.36f, 0.96f, 0.96f, 0.98f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.22f, 0.06f, -0.44f, 0.22f, 0.10f, -0.34f, 0.92f, 0.92f, 0.94f, MatId.CLEARCOAT)
        return acc.toPrimitiveMesh()
    }

    // =========================================================================
    // 6. COCKPIT STEERING WHEEL TORUS (3D rim + 3 spokes + center horn hub)
    // =========================================================================

    /**
     * True 3D steering wheel ring torus (-0.5..+0.5 in X/Y, thickness along Z) with 3 spokes & center hub.
     */
    fun buildSteeringWheelTorus(majorSegs: Int = 18, minorSegs: Int = 8): PrimitiveMesh {
        val acc = MeshAccumulator(majorSegs * minorSegs * 72 + 480)
        val rMajor = 0.45f
        val rMinor = 0.055f
        for (i in 0 until majorSegs) {
            val u0 = (2.0 * PI * i / majorSegs).toFloat()
            val u1 = (2.0 * PI * (i + 1) / majorSegs).toFloat()
            val cu0 = cos(u0); val su0 = sin(u0)
            val cu1 = cos(u1); val su1 = sin(u1)
            for (j in 0 until minorSegs) {
                val v0 = (2.0 * PI * j / minorSegs).toFloat()
                val v1 = (2.0 * PI * (j + 1) / minorSegs).toFloat()
                val cv0 = cos(v0); val sv0 = sin(v0)
                val cv1 = cos(v1); val sv1 = sin(v1)
                val rr0 = rMajor + rMinor * cv0
                val rr1 = rMajor + rMinor * cv1
                addTriCalc(
                    acc,
                    rr0 * cu0, rr0 * su0, rMinor * sv0, 0f, 0f,
                    rr1 * cu0, rr1 * su0, rMinor * sv1, 0f, 1f,
                    rr1 * cu1, rr1 * su1, rMinor * sv1, 1f, 1f,
                    1f, 1f, 1f, MatId.STANDARD
                )
                addTriCalc(
                    acc,
                    rr0 * cu0, rr0 * su0, rMinor * sv0, 0f, 0f,
                    rr1 * cu1, rr1 * su1, rMinor * sv1, 1f, 1f,
                    rr0 * cu1, rr0 * su1, rMinor * sv0, 1f, 0f,
                    1f, 1f, 1f, MatId.STANDARD
                )
            }
        }
        // Center hub + left/right/bottom spokes
        addBoxMat(acc, -0.14f, -0.13f, -0.04f, 0.14f, 0.13f, 0.04f, 0.85f, 0.86f, 0.88f, MatId.STANDARD)
        addBoxMat(acc, -0.44f, -0.04f, -0.025f, 0.44f, 0.04f, 0.025f, 0.72f, 0.75f, 0.80f, MatId.CLEARCOAT)
        addBoxMat(acc, -0.04f, -0.44f, -0.025f, 0.04f, 0.0f, 0.025f, 0.72f, 0.75f, 0.80f, MatId.CLEARCOAT)
        return acc.toPrimitiveMesh()
    }
}
