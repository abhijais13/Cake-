package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import kotlin.random.Random

object BarcodeUtils {
    fun generateUniqueBarcode(prefix: String = "PC"): String {
        val timestampTail = (System.currentTimeMillis() % 100000).toString().padStart(5, '0')
        val rand = Random.nextInt(100, 999)
        return "$prefix$timestampTail$rand"
    }

    fun renderBarcodeBitmap(
        content: String,
        widthPx: Int = 560,
        heightPx: Int = 140
    ): ImageBitmap? {
        if (content.isBlank()) return null
        return try {
            val clean = content.trim()
            val format = if (clean.length == 13 && clean.all { it.isDigit() }) {
                BarcodeFormat.EAN_13
            } else {
                BarcodeFormat.CODE_128
            }
            val matrix: BitMatrix = try {
                MultiFormatWriter().encode(clean, format, widthPx, heightPx)
            } catch (_: Exception) {
                MultiFormatWriter().encode(clean, BarcodeFormat.CODE_128, widthPx, heightPx)
            }
            val w = matrix.width
            val h = matrix.height
            val pixels = IntArray(w * h)
            for (y in 0 until h) {
                val offset = y * w
                for (x in 0 until w) {
                    pixels[offset + x] = if (matrix[x, y]) Color.BLACK else Color.WHITE
                }
            }
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, w, 0, 0, w, h)
            }.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}
