package com.prueba.utils

import android.graphics.Bitmap
import kotlin.math.abs

fun floodFill(
    bitmap: Bitmap,
    startX: Int,
    startY: Int,
    newColor: Int,
    tolerance: Int = 20
): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    if (startX !in 0 until width || startY !in 0 until height) return bitmap

    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    val startIdx = startY * width + startX
    val targetColor = pixels[startIdx]
    if (targetColor == newColor) return bitmap

    val visited = BooleanArray(width * height)
    val queue = ArrayDeque<Int>()

    pixels[startIdx] = newColor
    visited[startIdx] = true
    queue.addLast(startIdx)

    while (queue.isNotEmpty()) {
        val idx = queue.removeFirst()
        val x = idx % width
        val y = idx / width

        if (x > 0) {
            val left = idx - 1
            if (!visited[left] && isSimilarColor(pixels[left], targetColor, tolerance)) {
                pixels[left] = newColor
                visited[left] = true
                queue.addLast(left)
            }
        }
        if (x < width - 1) {
            val right = idx + 1
            if (!visited[right] && isSimilarColor(pixels[right], targetColor, tolerance)) {
                pixels[right] = newColor
                visited[right] = true
                queue.addLast(right)
            }
        }
        if (y > 0) {
            val up = idx - width
            if (!visited[up] && isSimilarColor(pixels[up], targetColor, tolerance)) {
                pixels[up] = newColor
                visited[up] = true
                queue.addLast(up)
            }
        }
        if (y < height - 1) {
            val down = idx + width
            if (!visited[down] && isSimilarColor(pixels[down], targetColor, tolerance)) {
                pixels[down] = newColor
                visited[down] = true
                queue.addLast(down)
            }
        }
    }

    bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    return bitmap
}

private fun isSimilarColor(c1: Int, c2: Int, tolerance: Int): Boolean {
    val r1 = (c1 shr 16) and 0xFF
    val g1 = (c1 shr 8) and 0xFF
    val b1 = c1 and 0xFF

    val r2 = (c2 shr 16) and 0xFF
    val g2 = (c2 shr 8) and 0xFF
    val b2 = c2 and 0xFF

    return abs(r1 - r2) <= tolerance &&
            abs(g1 - g2) <= tolerance &&
            abs(b1 - b2) <= tolerance
}