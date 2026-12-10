package com.example.paramahansayogananda

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat

/**
 * 65 रंगीन मौलिक SVG वॉलपेपर / सजावटी चित्र हटा दिए गए हैं।
 * यह फ़ाइल केवल ऐप के लोगो (परमहंस योगानंद जी का फ़ोटो) तथा
 * संबंधित गुरु के बॉक्स/सेक्शन में उसी गुरु का फ़ोटो/चित्र दिखाने के लिए है।
 */
object VectorGallery {

    // 65 वॉलपेपर/सजावटी चित्र हटाने के बाद खाली सूची
    val removedWallpapersCount: Int = 0

    fun getAppLogoDrawable(context: Context): Drawable {
        return getGuruDrawable(context, GuruId.PARAMHANSA_YOGANANDA)
    }

    fun getGuruDrawable(context: Context, guruId: GuruId): Drawable {
        val assetPath = when (guruId) {
            GuruId.BABAJI -> "gurus/babaji.jpg"
            GuruId.LAHIRI_MAHASAYA -> "gurus/lahiri_mahasaya.jpg"
            GuruId.SRI_YUKTESWAR -> "gurus/sri_yukteswar.jpg"
            GuruId.PARAMHANSA_YOGANANDA -> "gurus/paramhansa_yogananda.jpg"
        }

        val bitmapFromAssets = loadBitmapFromAssets(context, assetPath)
        if (bitmapFromAssets != null) {
            return BitmapDrawable(context.resources, bitmapFromAssets)
        }

        val fallbackResId = when (guruId) {
            GuruId.PARAMHANSA_YOGANANDA -> R.drawable.vec_sacred_om_lotus
            GuruId.BABAJI,
            GuruId.LAHIRI_MAHASAYA,
            GuruId.SRI_YUKTESWAR -> R.drawable.vec_kriya_chakra
        }
        return ContextCompat.getDrawable(context, fallbackResId)
            ?: createLightGuruBadgeDrawable(guruId)
    }

    private fun loadBitmapFromAssets(context: Context, path: String): Bitmap? {
        return try {
            context.assets.open(path).use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun createLightGuruBadgeDrawable(guruId: GuruId): Drawable {
        val width = 240
        val height = 240
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5F2EB")
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B89758")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2B2620")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawRoundRect(RectF(8f, 8f, width - 8f, height - 8f), 28f, 28f, bgPaint)
        canvas.drawRoundRect(RectF(8f, 8f, width - 8f, height - 8f), 28f, 28f, borderPaint)
        canvas.drawText(guruId.displayName, width / 2f, height / 2f + 8f, textPaint)

        return BitmapDrawable(contextResources(), bitmap)
    }

    private fun contextResources() = android.content.res.Resources.getSystem()
}
