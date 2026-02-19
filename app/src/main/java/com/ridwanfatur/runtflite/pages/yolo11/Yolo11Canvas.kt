package com.ridwanfatur.runtflite.pages.yolo11

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.ridwanfatur.runtflite.Yolo11Result
import java.text.DecimalFormat

@Composable
fun Yolo11Canvas(detectionResults: List<Yolo11Result>) {
    val colorPalette = listOf(
        Color(0xFF00D4AA),
        Color(0xFF2196F3),
        Color(0xFFFF9800),
        Color(0xFF9C27B0),
        Color(0xFF4CAF50),
        Color(0xFFE91E63),
        Color(0xFF607D8B),
        Color(0xFFFF5722)
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        detectionResults.forEachIndexed { index, box ->
            val x = box.x.toFloat()
            val y = box.y.toFloat()
            val width = box.width.toFloat()
            val height = box.height.toFloat()
            val boxColor = colorPalette[index % colorPalette.size]

            drawRoundRect(
                color = boxColor.copy(alpha = 0.3f),
                topLeft = Offset(x, y),
                size = Size(width, height),
                cornerRadius = CornerRadius(8f),
                style = Stroke(width = 20f)
            )

            drawIntoCanvas { canvas ->
                val confidence = DecimalFormat("#.##").format(box.confidence)
                val text = "$confidence ${box.label}"

                val paint = Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 14f * density
                    textAlign = Paint.Align.LEFT
                    isAntiAlias = true
                    isFakeBoldText = true
                }

                val backgroundPaint = Paint().apply {
                    color = boxColor.copy(alpha = 0.9f).toArgb()
                    style = Paint.Style.FILL
                }

                val bounds = android.graphics.Rect()
                paint.getTextBounds(text, 0, text.length, bounds)

                val labelX = x + 8f
                val labelY = maxOf(y - bounds.height() - 16f, 8f)
                val labelWidth = bounds.width() + 16f
                val labelHeight = bounds.height() + 12f

                canvas.nativeCanvas.drawRoundRect(
                    labelX - 8f,
                    labelY - 4f,
                    labelX + labelWidth,
                    labelY + labelHeight,
                    12f, 12f,
                    backgroundPaint
                )

                canvas.nativeCanvas.drawText(
                    text,
                    labelX,
                    labelY + bounds.height() + 4f,
                    paint
                )
            }
        }
    }
}