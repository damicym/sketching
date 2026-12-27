package com.prueba.utils

import android.graphics.Bitmap
import kotlin.math.abs

fun floodFill(
    bitmap: Bitmap,
    startX: Int,
    startY: Int,
    newColor: Int,
    tolerance: Int = 20
): Bitmap? {
    val width = bitmap.width
    val height = bitmap.height
    if (startX !in 0 until width || startY !in 0 until height) return null

    val size = width * height
    val pixels = IntArray(size)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    val startIdx = startY * width + startX
    val targetColor = pixels[startIdx]
    if (targetColor == newColor) return null

    val targetR = (targetColor shr 16) and 0xFF
    val targetG = (targetColor shr 8) and 0xFF
    val targetB = targetColor and 0xFF

    fun matches(idx: Int): Boolean {
        val c = pixels[idx]
        if (c == targetColor) return true
        return abs(((c shr 16) and 0xFF) - targetR) <= tolerance &&
            abs(((c shr 8) and 0xFF) - targetG) <= tolerance &&
            abs((c and 0xFF) - targetB) <= tolerance
    }

    val visited = BooleanArray(size)
    val stack = IntArray(size)
    var top = 0

    stack[top++] = startIdx

    while (top > 0) {
        val seed = stack[--top]
        if (visited[seed]) continue

        val y = seed / width
        val rowStart = y * width
        val rowEnd = rowStart + width - 1

        var left = seed
        while (left > rowStart && !visited[left - 1] && matches(left - 1)) {
            left--
        }

        var right = seed
        while (right < rowEnd && !visited[right + 1] && matches(right + 1)) {
            right++
        }

        var spanAbove = false
        var spanBelow = false

        for (i in left..right) {
            pixels[i] = newColor
            visited[i] = true

            if (y > 0) {
                val up = i - width
                val matchUp = !visited[up] && matches(up)
                if (!spanAbove && matchUp) {
                    stack[top++] = up
                    spanAbove = true
                } else if (spanAbove && !matchUp) {
                    spanAbove = false
                }
            }

            if (y < height - 1) {
                val down = i + width
                val matchDown = !visited[down] && matches(down)
                if (!spanBelow && matchDown) {
                    stack[top++] = down
                    spanBelow = true
                } else if (spanBelow && !matchDown) {
                    spanBelow = false
                }
            }
        }
    }

    bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    return bitmap
}
