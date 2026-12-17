package com.example.game.render3d

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.opengl.GLES20
import android.opengl.GLUtils
import com.example.R
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class TexSlot {
    WHITE,
    WOOD,
    TILE,
    BRICK,
    GRASS,
    WATER,
    ASPHALT,
    AQUASCAPE,
    FEATHER,
    SCALES,
    PLASTER,
    FABRIC,
    FOLIAGE,
    SHOP_ART,
    BIRD_POSTER,
    FISH_POSTER,
    SKIN,
    METAL_PANEL
}

class TextureLibrary(private val context: Context) {
    private val texIds = IntArray(TexSlot.entries.size)
    private var lastBoundSlot: TexSlot? = null

    fun loadAll() {
        GLES20.glGenTextures(texIds.size, texIds, 0)
        uploadBitmap(TexSlot.WHITE, createWhiteBitmap(), mipmap = false)
        uploadBitmap(TexSlot.WOOD, decodeRes(R.drawable.img_tex_wood_1796575139207, 256), mipmap = true)
        uploadBitmap(TexSlot.TILE, decodeRes(R.drawable.img_tex_tile_1796575152631, 256), mipmap = true)
        uploadBitmap(TexSlot.BRICK, decodeRes(R.drawable.img_tex_brick_1796575140081, 256), mipmap = true)
        uploadBitmap(TexSlot.GRASS, decodeRes(R.drawable.img_tex_grass_1796575140850, 256), mipmap = true)
        uploadBitmap(TexSlot.WATER, createWaterBitmap(), mipmap = true)
        uploadBitmap(TexSlot.ASPHALT, createAsphaltBitmap(), mipmap = true)
        uploadBitmap(TexSlot.AQUASCAPE, createAquascapeBitmap(), mipmap = true)
        uploadBitmap(TexSlot.FEATHER, createFeatherBitmap(), mipmap = true)
        uploadBitmap(TexSlot.SCALES, createScalesBitmap(), mipmap = true)
        uploadBitmap(TexSlot.PLASTER, createPlasterBitmap(), mipmap = true)
        uploadBitmap(TexSlot.FABRIC, createFabricBitmap(), mipmap = true)
        uploadBitmap(TexSlot.FOLIAGE, createFoliageBitmap(), mipmap = true)
        uploadBitmap(TexSlot.SHOP_ART, createShopArtBitmap(), mipmap = true)
        uploadBitmap(TexSlot.BIRD_POSTER, createFallbackBirdPosterBitmap(), mipmap = true)
        uploadBitmap(TexSlot.FISH_POSTER, createFallbackFishPosterBitmap(), mipmap = true)
        uploadBitmap(TexSlot.SKIN, createSkinBitmap(), mipmap = true)
        uploadBitmap(TexSlot.METAL_PANEL, createMetalPanelBitmap(), mipmap = true)
        lastBoundSlot = null
    }

    fun resetBindCache() {
        lastBoundSlot = null
    }

    fun checkOnlineTextureUpdates() {
        val pendingAqua = com.example.game.net.OnlineSpeciesRepository.pendingAquascapeBitmap.getAndSet(null)
        if (pendingAqua != null && !pendingAqua.isRecycled) {
            uploadBitmap(TexSlot.AQUASCAPE, pendingAqua, mipmap = true)
            lastBoundSlot = null
        }
        val pendingBird = com.example.game.net.OnlineSpeciesRepository.pendingBirdPosterBitmap.getAndSet(null)
        if (pendingBird != null && !pendingBird.isRecycled) {
            uploadBitmap(TexSlot.BIRD_POSTER, pendingBird, mipmap = true)
            lastBoundSlot = null
        }
        val pendingFish = com.example.game.net.OnlineSpeciesRepository.pendingFishPosterBitmap.getAndSet(null)
        if (pendingFish != null && !pendingFish.isRecycled) {
            uploadBitmap(TexSlot.FISH_POSTER, pendingFish, mipmap = true)
            lastBoundSlot = null
        }
    }

    fun bind(slot: TexSlot) {
        if (lastBoundSlot == slot) return
        lastBoundSlot = slot
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[slot.ordinal])
    }

    private fun decodeRes(resId: Int, maxDim: Int): Bitmap {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, opts)
        var sample = 1
        while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
            sample *= 2
        }
        val loadOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return BitmapFactory.decodeResource(context.resources, resId, loadOpts) ?: createWhiteBitmap()
    }

    private fun uploadBitmap(slot: TexSlot, bmp: Bitmap, mipmap: Boolean) {
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[slot.ordinal])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT)
        if (mipmap) {
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_NEAREST)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        } else {
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        }
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        if (mipmap) {
            GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
        }
        bmp.recycle()
    }

    private fun createWhiteBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(4, 4, Bitmap.Config.RGB_565)
        bmp.eraseColor(Color.WHITE)
        return bmp
    }

    private fun createWaterBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val pixels = IntArray(size * size)
        val invSize = 6.28318f / size.toFloat()
        for (y in 0 until size) {
            val v = y * invSize
            val cos2v = cos(v * 2f)
            val v3 = v * 3f
            val v5 = v * 5f
            val rowOff = y * size
            for (x in 0 until size) {
                val u = x * invSize
                val w1 = sin(u * 3f + cos2v) * cos(v3 - sin(u * 2f))
                val w2 = sin(u * 7f - v5) * 0.42f
                val w3 = cos(u * 11f + v * 9f) * 0.22f
                val caustic = ((w1 + w2 + w3) * 0.34f + 0.52f).coerceIn(0f, 1f)
                val ridge = if (caustic > 0.70f) ((caustic - 0.70f) * 3.2f).coerceIn(0f, 1f) else 0f
                val r = (20 + caustic * 52 + ridge * 88).toInt().coerceIn(0, 255)
                val g = (138 + caustic * 72 + ridge * 55).toInt().coerceIn(0, 255)
                val b = (182 + caustic * 58 + ridge * 38).toInt().coerceIn(0, 255)
                pixels[rowOff + x] = Color.rgb(r, g, b)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createAsphaltBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val pixels = IntArray(size * size)
        val rng = Random(42)
        val invSizePi2 = 6.28318f / size.toFloat()
        for (y in 0 until size) {
            val wear = 1f - 0.10f * kotlin.math.abs(sin(y * invSizePi2))
            val macroY = sin(y * invSizePi2 * 3f) * 3.5f
            val rowOff = y * size
            for (x in 0 until size) {
                val macroX = cos(x * invSizePi2 * 4f) * 3.5f
                val grain = rng.nextInt(-13, 14)
                val aggregate = if (rng.nextInt(14) == 0) rng.nextInt(10, 26) else if (rng.nextInt(22) == 0) -12 else 0
                val base = ((66 + grain + aggregate + macroX + macroY) * wear).toInt().coerceIn(34, 128)
                pixels[rowOff + x] = Color.rgb(base, (base + 2).coerceAtMost(255), (base + 7).coerceAtMost(255))
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createAquascapeBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, size.toFloat(),
                intArrayOf(Color.rgb(122, 232, 245), Color.rgb(26, 138, 158), Color.rgb(10, 62, 82)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, size * 0.85f,
                intArrayOf(Color.argb(78, 230, 255, 255), Color.argb(0, 220, 255, 255)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        for (i in 0..5) {
            val path = Path().apply {
                val x = 18f + i * 44f
                moveTo(x, 0f)
                lineTo(x + 20f, 0f)
                lineTo(x + 58f, 212f)
                lineTo(x + 8f, 212f)
                close()
            }
            canvas.drawPath(path, rayPaint)
        }
        val plantPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(145, 16, 108, 66) }
        for (i in 0..10) {
            val px = i * 26f + 6f
            canvas.drawOval(px - 10f, 114f, px + 14f, 260f, plantPaint)
        }
        return bmp
    }

    private fun createFeatherBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(242, 244, 247))
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(34, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val shadePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(22, 0, 12, 28)
            style = Paint.Style.FILL
        }
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 0, 14, 28)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val shaft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(88, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        val barb = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(30, 0, 10, 20)
            style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }
        for (row in -1..22) {
            val y = row * 12f
            val xOff = if (row % 2 == 0) 0f else 11f
            for (col in -1..14) {
                val x = col * 22f + xOff
                canvas.drawOval(x + 1f, y - 6f, x + 21f, y + 16f, shadePaint)
                canvas.drawOval(x + 2f, y - 7f, x + 20f, y + 14f, fillPaint)
                canvas.drawArc(x + 1f, y - 7f, x + 21f, y + 15f, 16f, 148f, false, rim)
                canvas.drawLine(x + 11f, y - 5f, x + 11f, y + 13f, shaft)
                canvas.drawLine(x + 11f, y - 1f, x + 4f, y + 5f, barb)
                canvas.drawLine(x + 11f, y - 1f, x + 18f, y + 5f, barb)
                canvas.drawLine(x + 11f, y + 4f, x + 4f, y + 10f, barb)
                canvas.drawLine(x + 11f, y + 4f, x + 18f, y + 10f, barb)
            }
        }
        return bmp
    }

    private fun createScalesBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(234, 242, 248))
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(66, 0, 26, 52)
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val shine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(135, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val ridge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(26, 0, 32, 64)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        for (row in -1..24) {
            val y = row * 11f
            val xOff = if (row % 2 == 0) 0f else 8f
            for (col in -1..18) {
                val x = col * 16f + xOff
                canvas.drawOval(x + 1f, y + 1f, x + 15f, y + 13f, inner)
                canvas.drawArc(x, y, x + 16f, y + 14f, 12f, 156f, false, rim)
                canvas.drawLine(x + 4f, y + 7f, x + 12f, y + 7f, ridge)
                canvas.drawCircle(x + 6.5f, y + 5f, 2.2f, shine)
            }
        }
        return bmp
    }

    private fun createSkinBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val pixels = IntArray(size * size)
        val rng = Random(314)
        for (y in 0 until size) {
            val cy = cos(y * 0.15f)
            val rowOff = y * size
            for (x in 0 until size) {
                val mottle = (sin(x * 0.14f) * cy * 3.5f).toInt()
                val pore = rng.nextInt(-5, 6)
                val warm = rng.nextInt(-2, 4)
                val r = (248 + mottle + pore + warm).coerceIn(224, 255)
                val g = (242 + mottle + pore).coerceIn(216, 255)
                val b = (238 + mottle + pore - warm).coerceIn(210, 255)
                pixels[rowOff + x] = Color.rgb(r, g, b)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createMetalPanelBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(240, 243, 247))
        val brush = Paint().apply {
            color = Color.argb(12, 0, 10, 25)
            strokeWidth = 1f
        }
        val rng = Random(808)
        for (y in 0 until size step 2) {
            if (rng.nextInt(3) == 0) {
                canvas.drawLine(0f, y.toFloat(), size.toFloat(), y.toFloat(), brush)
            }
        }
        val seamDark = Paint().apply {
            color = Color.argb(42, 16, 28, 44)
            strokeWidth = 1.6f
        }
        val seamHi = Paint().apply {
            color = Color.argb(65, 255, 255, 255)
            strokeWidth = 1.2f
        }
        val rivet = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 20, 32, 48)
            style = Paint.Style.FILL
        }
        for (p in intArrayOf(64, 192)) {
            canvas.drawLine(p.toFloat(), 0f, p.toFloat(), size.toFloat(), seamDark)
            canvas.drawLine(p + 1.5f, 0f, p + 1.5f, size.toFloat(), seamHi)
            canvas.drawLine(0f, p.toFloat(), size.toFloat(), p.toFloat(), seamDark)
            canvas.drawLine(0f, p + 1.5f, size.toFloat(), p + 1.5f, seamHi)
            for (k in 16 until size step 32) {
                canvas.drawCircle(p - 6f, k.toFloat(), 1.6f, rivet)
                canvas.drawCircle(p + 7f, k.toFloat(), 1.6f, rivet)
            }
        }
        return bmp
    }

    private fun createPlasterBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val pixels = IntArray(size * size)
        val rng = Random(99)
        for (y in 0 until size) {
            val cosY = cos(y * 0.12f)
            val rowOff = y * size
            for (x in 0 until size) {
                val wave = (sin(x * 0.16f) * cosY * 5f).toInt()
                val grain = rng.nextInt(-7, 8)
                val v = (242 + wave + grain).coerceIn(212, 255)
                pixels[rowOff + x] = Color.rgb(v, (v - 2).coerceAtLeast(208), (v - 6).coerceAtLeast(202))
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createFabricBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(236, 238, 242))
        val warp = Paint().apply {
            color = Color.argb(28, 0, 0, 0)
            strokeWidth = 2f
        }
        val weft = Paint().apply {
            color = Color.argb(26, 255, 255, 255)
            strokeWidth = 2f
        }
        val twill = Paint().apply {
            color = Color.argb(14, 0, 0, 0)
            strokeWidth = 1.5f
        }
        for (i in 0 until size step 5) {
            canvas.drawLine(i.toFloat(), 0f, i.toFloat(), size.toFloat(), warp)
            canvas.drawLine(0f, i.toFloat(), size.toFloat(), i.toFloat(), weft)
        }
        for (d in -size until size * 2 step 10) {
            canvas.drawLine(d.toFloat(), 0f, (d + size).toFloat(), size.toFloat(), twill)
        }
        return bmp
    }

    private fun createFoliageBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(216, 238, 210))
        val mottle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(30, 140, 200, 110)
            style = Paint.Style.FILL
        }
        val rng = Random(77)
        for (i in 0 until 26) {
            canvas.drawCircle(rng.nextFloat() * size, rng.nextFloat() * size, 14f + rng.nextFloat() * 18f, mottle)
        }
        val vein = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(72, 255, 255, 225)
            strokeWidth = 4f
            style = Paint.Style.STROKE
        }
        val darkVein = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(48, 16, 62, 22)
            strokeWidth = 2.4f
            style = Paint.Style.STROKE
        }
        canvas.drawLine(size * 0.5f, 0f, size * 0.5f, size.toFloat(), vein)
        for (y in 24 until size step 28) {
            canvas.drawLine(size * 0.5f, y.toFloat(), 18f, (y - 34).toFloat(), darkVein)
            canvas.drawLine(size * 0.5f, y.toFloat(), size - 18f, (y - 34).toFloat(), darkVein)
        }
        return bmp
    }

    private fun createShopArtBitmap(): Bitmap {
        val w = 512
        val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)

        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(24, 98, 96), Color.rgb(12, 54, 58)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 194, 72)
            style = Paint.Style.STROKE
            strokeWidth = 7f
        }
        canvas.drawRect(9f, 9f, w - 9f, h - 9f, outerBorder)
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, 255, 232, 165)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRect(17f, 17f, w - 17f, h - 17f, innerBorder)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 246, 220)
            textSize = 43f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(3f, 0f, 2f, Color.argb(150, 0, 0, 0))
        }
        canvas.drawText("KUŞ & AKVA DÜNYASI", w * 0.5f, 114f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(248, 204, 102)
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("CANLI KUŞLAR  •  TROPİK AKVARYUM  •  ÜRETİM", w * 0.5f, 158f, subPaint)

        // Left Bird Emblem & Right Fish Emblem
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(46, 255, 255, 255) }
        canvas.drawCircle(58f, 196f, 26f, badgeBg)
        canvas.drawCircle(w - 58f, 196f, 26f, badgeBg)
        val goldFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(248, 204, 102) }
        // Bird icon silhouette
        canvas.drawOval(43f, 188f, 70f, 209f, goldFill)
        canvas.drawCircle(69f, 187f, 9f, goldFill)
        // Fish icon silhouette
        canvas.drawOval(w - 73f, 186f, w - 46f, 206f, goldFill)
        val tail = Path().apply {
            moveTo(w - 46f, 196f)
            lineTo(w - 34f, 185f)
            lineTo(w - 34f, 207f)
            close()
        }
        canvas.drawPath(tail, goldFill)
        return bmp
    }

    private fun createFallbackBirdPosterBitmap(): Bitmap {
        val w = 256
        val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(42, 134, 122), Color.rgb(24, 72, 82)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 213, 79) }
        canvas.drawOval(78f, 70f, 178f, 186f, body)
        val wing = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 165, 245) }
        canvas.drawOval(98f, 102f, 174f, 178f, wing)
        return bmp
    }

    private fun createFallbackFishPosterBitmap(): Bitmap {
        val w = 256
        val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(20, 122, 146), Color.rgb(10, 52, 76)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 138, 80) }
        canvas.drawOval(72f, 84f, 184f, 172f, body)
        val fin = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(77, 208, 225) }
        canvas.drawOval(48f, 96f, 90f, 160f, fin)
        return bmp
    }
}
