package com.starter.template.feature.bookings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.starter.template.styles.theme.AppTheme
import kotlin.math.abs

/**
 * Draws a QR-style confirmation mark from the booking code. Finder squares make it read as a
 * pass at a glance; the payload is visual, not a scanner contract.
 */
@Composable
fun QrPass(
    code: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val modules = remember(code) { qrModules(code) }
    val dark = AppTheme.color.onSurface
    val light = AppTheme.color.surface
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(light, AppTheme.shape.card)
            .padding(AppTheme.spacing.innerPadding)
            .semantics { this.contentDescription = contentDescription },
    ) {
        val n = modules.size
        val cell = size.minDimension / n
        for (y in 0 until n) {
            for (x in 0 until n) {
                drawRect(
                    color = if (modules[y][x]) dark else Color.Transparent,
                    topLeft = Offset(x * cell, y * cell),
                    size = Size(cell, cell),
                )
            }
        }
    }
}

internal fun qrModules(code: String, size: Int = 21): Array<BooleanArray> {
    val grid = Array(size) { BooleanArray(size) }
    fun finder(ox: Int, oy: Int) {
        for (y in 0..6) {
            for (x in 0..6) {
                val edge = x == 0 || y == 0 || x == 6 || y == 6
                val core = x in 2..4 && y in 2..4
                grid[oy + y][ox + x] = edge || core
            }
        }
    }
    finder(0, 0)
    finder(size - 7, 0)
    finder(0, size - 7)
    var hash = code.fold(0x811C9DC5.toInt()) { acc, c -> (acc xor c.code) * 0x01000193 }
    for (y in 0 until size) {
        for (x in 0 until size) {
            if (inFinder(x, y, size)) continue
            hash = hash * 1664525 + 1013904223
            grid[y][x] = abs(hash) % 3 != 0
        }
    }
    return grid
}

private fun inFinder(x: Int, y: Int, size: Int): Boolean {
    val inTopLeft = x < 8 && y < 8
    val inTopRight = x >= size - 8 && y < 8
    val inBottomLeft = x < 8 && y >= size - 8
    return inTopLeft || inTopRight || inBottomLeft
}
