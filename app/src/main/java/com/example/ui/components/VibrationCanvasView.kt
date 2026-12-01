package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CyanNeonPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.TextMuted

@Composable
fun VibrationCanvasView(
    waveform: List<Float>,
    currentGForce: Float,
    vibrationMode: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(CardSurface, RoundedCornerShape(12.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val midY = h / 2f

            // Grid Lines (Oscilloscope style)
            val gridColor = Color(0xFF1E293B)
            for (i in 1..4) {
                val y = (h / 5f) * i
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }
            for (i in 1..8) {
                val x = (w / 9f) * i
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            }

            // Zero line
            drawLine(
                color = CyanNeonPrimary.copy(alpha = 0.35f),
                start = Offset(0f, midY),
                end = Offset(w, midY),
                strokeWidth = 1.5f
            )

            // Waveform path
            if (waveform.size > 1) {
                val stepX = w / (waveform.size - 1)
                val wavePath = Path()

                waveform.forEachIndexed { index, value ->
                    val x = index * stepX
                    // scale value: -1.0 to 1.0 mapped to midY +/- (h * 0.45f)
                    val y = midY - (value * (h * 0.42f))
                    if (index == 0) {
                        wavePath.moveTo(x, y)
                    } else {
                        wavePath.lineTo(x, y)
                    }
                }

                // Wave Glow
                drawPath(
                    path = wavePath,
                    color = EmeraldAccent.copy(alpha = 0.3f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Crisp Line
                drawPath(
                    path = wavePath,
                    color = EmeraldAccent,
                    style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Current point cursor
                val lastX = w
                val lastY = midY - (waveform.last() * (h * 0.42f))
                drawCircle(Color.White, 4f, Offset(lastX, lastY))
                drawCircle(EmeraldAccent, 8f, Offset(lastX, lastY), style = Stroke(2f))
            }
        }

        // Overlay status labels
        Text(
            text = "AKTIVE TELEMETRIE: $vibrationMode",
            color = CyanNeonPrimary,
            fontSize = 9.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp)
        )

        Text(
            text = "±${"%.3f".format(currentGForce)} G-FORCE",
            color = EmeraldAccent,
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
        )

        Text(
            text = "3-Achs Magnetschwebung (12V PWM)",
            color = TextMuted,
            fontSize = 9.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(4.dp)
        )
    }
}
