package com.example.paramahansayogananda

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat

/**
 * 65 रंगीन मौलिक SVG वॉलपेपर / सजावटी चित्र हटा दिए गए हैं।
 * यह फ़ाइल ऐप के लोगो (परमहंस योगानंद जी का फ़ोटो व नाम) तथा
 * हर गुरु के बॉक्स/आइकॉन में उसी गुरु की फ़ोटो के साथ उसका नाम लिखकर दिखाती है।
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

        val sourceBitmap = loadBitmapFromAssets(context, assetPath)
            ?: drawableToBitmap(
                context,
                when (guruId) {
                    GuruId.PARAMHANSA_YOGANANDA -> R.drawable.vec_sacred_om_lotus
                    GuruId.BABAJI,
                    GuruId.LAHIRI_MAHASAYA,
                    GuruId.SRI_YUKTESWAR -> R.drawable.vec_kriya_chakra
                }
            )

        val composed = composeGuruIconWithName(sourceBitmap, guruId.displayName)
        return BitmapDrawable(context.resources, composed)
    }

    private fun composeGuruIconWithName(photo: Bitmap?, guruName: String): Bitmap {
        val width = 320
        val height = 380
        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FAF7F0")
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C5A467")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val nameBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EFE9DC")
            style = Paint.Style.FILL
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#241F1A")
            textSize = 23f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        val cardRect = RectF(6f, 6f, width - 6f, height - 6f)
        canvas.drawRoundRect(cardRect, 28f, 28f, cardPaint)
        canvas.drawRoundRect(cardRect, 28f, 28f, borderPaint)

        // ऊपर फ़ोटो का हिस्सा
        val photoRect = RectF(18f, 18f, width - 18f, height - 86f)
        if (photo != null) {
            val srcRect = Rect(0, 0, photo.width, photo.height)
            canvas.drawBitmap(photo, srcRect, photoRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        }

        // नीचे गुरु का नाम लिखने की पट्टी
        val labelRect = RectF(14f, height - 74f, width - 14f, height - 16f)
        canvas.drawRoundRect(labelRect, 18f, 18f, nameBgPaint)
        val textBaseline = labelRect.centerY() - ((namePaint.descent() + namePaint.ascent()) / 2f)
        canvas.drawText(guruName, labelRect.centerX(), textBaseline, namePaint)

        return out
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

    private fun drawableToBitmap(context: Context, resId: Int): Bitmap? {
        val drawable = ContextCompat.getDrawable(context, resId) ?: return null
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap
        }
        val w = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 240
        val h = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 240
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        drawable.setBounds(0, 0, c.width, c.height)
        drawable.draw(c)
        return bmp
    }
}
