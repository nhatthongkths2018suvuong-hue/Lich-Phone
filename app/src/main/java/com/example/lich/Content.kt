package com.example.lich

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.BufferedReader
import java.io.InputStreamReader

/** Đọc hình nền (assets/backgrounds/) và danh ngôn (assets/quotes.txt). */
object Content {

    private fun backgroundNames(ctx: Context): List<String> {
        val list: Array<String>? = try {
            ctx.assets.list("backgrounds")
        } catch (e: Exception) {
            null
        }
        if (list == null) return emptyList()
        return list.filter {
            val n = it.lowercase()
            n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp")
        }.sorted()
    }

    fun loadBackground(ctx: Context, jd: Int, w: Int, h: Int): Bitmap? {
        val names = backgroundNames(ctx)
        if (names.isEmpty() || w <= 0 || h <= 0) return null
        val path = "backgrounds/" + names[jd % names.size]
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= w && bounds.outHeight / (sample * 2) >= h) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            ctx.assets.open(path).use { BitmapFactory.decodeStream(it, null, opts) }
        } catch (e: Exception) {
            null
        }
    }

    fun quote(ctx: Context, jd: Int): String {
        return try {
            val lines = ArrayList<String>()
            ctx.assets.open("quotes.txt").use { ins ->
                BufferedReader(InputStreamReader(ins, Charsets.UTF_8)).forEachLine { raw ->
                    val line = raw.replace("\uFEFF", "").trim()
                    if (line.isNotEmpty()) lines.add(line)
                }
            }
            if (lines.isEmpty()) "" else lines[jd % lines.size]
        } catch (e: Exception) {
            ""
        }
    }
}
