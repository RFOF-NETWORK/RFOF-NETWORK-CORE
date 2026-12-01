package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CyanNeonPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAdmin
import com.example.viewmodel.TentConfig

@Composable
fun TentCanvasView(
    config: TentConfig,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tentGlow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(CardSurface, RoundedCornerShape(16.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Coordinate anchors for 3x3x2.60m tent (Perspective projection)
            val groundY = h * 0.82f
            val peakX = w * 0.50f
            val peakY = h * 0.18f

            val frontLeft = Offset(w * 0.18f, groundY)
            val frontRight = Offset(w * 0.82f, groundY)
            val backLeft = Offset(w * 0.28f, groundY - h * 0.16f)
            val backRight = Offset(w * 0.72f, groundY - h * 0.16f)
            val apex = Offset(peakX, peakY)

            // 1. Ground Footprint (3m x 3m square perspective) + 15cm PVC Wanne
            val groundPath = Path().apply {
                moveTo(frontLeft.x, frontLeft.y)
                lineTo(frontRight.x, frontRight.y)
                lineTo(backRight.x, backRight.y)
                lineTo(backLeft.x, backLeft.y)
                close()
            }
            drawPath(
                path = groundPath,
                color = if (config.hasPvcTubFloor15cm) Color(0xFF0F172A) else Color(0xFF141926),
                style = Fill
            )
            // 15cm Stehwasserkante border
            drawPath(
                path = groundPath,
                color = if (config.hasPvcTubFloor15cm) CyanNeonPrimary else Color.Gray,
                style = Stroke(width = if (config.hasPvcTubFloor15cm) 3.5f else 1.5f)
            )

            // 2. Membrane Colors based on 340g Canvas selection
            val membraneColorLeft = when (config.canvasType) {
                TentConfig.CanvasType.CANVAS_340G_NATUR -> Color(0xFFB09874) // Desert Khaki 340g
                TentConfig.CanvasType.CANVAS_340G_OLIVE -> Color(0xFF4A5538) // Olive Drab 340g
                TentConfig.CanvasType.CANVAS_380G_MILSPEC -> Color(0xFF3B4837) // 380g Mil-Spec
            }
            val membraneColorRight = when (config.canvasType) {
                TentConfig.CanvasType.CANVAS_340G_NATUR -> Color(0xFF8C7350)
                TentConfig.CanvasType.CANVAS_340G_OLIVE -> Color(0xFF363E28)
                TentConfig.CanvasType.CANVAS_380G_MILSPEC -> Color(0xFF283226)
            }

            // Back Roof Panels
            val backLeftRoof = Path().apply {
                moveTo(apex.x, apex.y)
                lineTo(backLeft.x, backLeft.y)
                lineTo(backRight.x, backRight.y)
                close()
            }
            drawPath(backLeftRoof, membraneColorRight.copy(alpha = 0.5f), style = Fill)

            // Left Roof Panel
            val leftRoof = Path().apply {
                moveTo(apex.x, apex.y)
                lineTo(frontLeft.x, frontLeft.y)
                lineTo(backLeft.x, backLeft.y)
                close()
            }
            drawPath(leftRoof, membraneColorLeft, style = Fill)

            // Right Roof Panel
            val rightRoof = Path().apply {
                moveTo(apex.x, apex.y)
                lineTo(frontRight.x, frontRight.y)
                lineTo(backRight.x, backRight.y)
                close()
            }
            drawPath(rightRoof, membraneColorRight, style = Fill)

            // Front Canopy / Entry Facet
            val frontFacet = Path().apply {
                moveTo(apex.x, apex.y)
                lineTo(frontLeft.x, frontLeft.y)
                lineTo(frontRight.x, frontRight.y)
                close()
            }
            drawPath(frontFacet, membraneColorLeft.copy(alpha = 0.85f), style = Fill)

            // 3. Frame Struts (Air-Frame Tubes vs Aluminium Poles)
            val isAirFrame = config.frameType == TentConfig.FrameType.AIR_FRAME_BAG_2
            val frameStrokeWidth = if (isAirFrame) 9f else 4f
            val frameColor = if (isAirFrame) CyanNeonPrimary else Color(0xFFE2E8F0)

            // Air-Frame tubular arches or Alu rigid poles
            drawLine(
                color = frameColor,
                start = frontLeft,
                end = apex,
                strokeWidth = frameStrokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = frameColor,
                start = frontRight,
                end = apex,
                strokeWidth = frameStrokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = frameColor.copy(alpha = 0.6f),
                start = backLeft,
                end = apex,
                strokeWidth = frameStrokeWidth * 0.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = frameColor.copy(alpha = 0.6f),
                start = backRight,
                end = apex,
                strokeWidth = frameStrokeWidth * 0.8f,
                cap = StrokeCap.Round
            )

            // 4. Solar Roof Panel (120W)
            if (config.hasSolarRoof120W) {
                val solarTop = Offset(apex.x + 12f, apex.y + 15f)
                val solarBottom = Offset(apex.x + w * 0.22f, groundY - h * 0.32f)
                val solarLeft = Offset(apex.x + 4f, apex.y + 35f)
                val solarRight = Offset(apex.x + w * 0.18f, groundY - h * 0.20f)

                val solarPath = Path().apply {
                    moveTo(solarTop.x, solarTop.y)
                    lineTo(solarBottom.x, solarBottom.y)
                    lineTo(solarRight.x, solarRight.y)
                    lineTo(solarLeft.x, solarLeft.y)
                    close()
                }
                drawPath(solarPath, Color(0xFF0F3B66), style = Fill)
                drawPath(solarPath, CyanNeonPrimary.copy(alpha = 0.8f), style = Stroke(1.5f))
            }

            // 5. Stove Jack (Chimney Port)
            if (config.hasStoveJack) {
                val stovePos = Offset(w * 0.35f, h * 0.40f)
                drawCircle(Color(0xFFEA580C), 9f, stovePos)
                drawCircle(Color(0xFF1E293B), 5f, stovePos)
                drawLine(Color(0xFF94A3B8), stovePos, Offset(stovePos.x, stovePos.y - 25f), 3.5f)
            }

            // 6. 3-Türige Katzen-Sicherheitsschleuse (Front Air-Lock Chamber)
            if (config.hasCatAirlock3Doors) {
                val airlockCenterX = w * 0.50f
                val airlockWidth = w * 0.26f
                val airlockHeight = h * 0.38f
                val airlockY = groundY - airlockHeight

                val airlockRect = Rect(
                    airlockCenterX - airlockWidth / 2,
                    airlockY,
                    airlockCenterX + airlockWidth / 2,
                    groundY
                )

                // Airlock vestibule projection
                val airlockPath = Path().apply {
                    moveTo(airlockRect.left, airlockRect.bottom)
                    lineTo(airlockRect.left + 8f, airlockRect.top)
                    lineTo(airlockRect.right - 8f, airlockRect.top)
                    lineTo(airlockRect.right, airlockRect.bottom)
                    close()
                }
                drawPath(airlockPath, Color(0xFF0B1728).copy(alpha = 0.95f), style = Fill)
                drawPath(airlockPath, EmeraldAccent, style = Stroke(2f))

                // Draw micro-mesh lines (Cat escape proof)
                for (i in 1..4) {
                    val y = airlockRect.top + (airlockHeight / 5) * i
                    drawLine(
                        color = EmeraldAccent.copy(alpha = 0.4f),
                        start = Offset(airlockRect.left + 5f, y),
                        end = Offset(airlockRect.right - 5f, y),
                        strokeWidth = 1f
                    )
                }

                // 3 Door Zip Indicators
                drawCircle(EmeraldAccent, 3.5f * pulse, Offset(airlockRect.left + 14f, airlockRect.bottom - 16f))
                drawCircle(EmeraldAccent, 3.5f * pulse, Offset(airlockCenterX, airlockRect.bottom - 16f))
                drawCircle(EmeraldAccent, 3.5f * pulse, Offset(airlockRect.right - 14f, airlockRect.bottom - 16f))
            }

            // 7. Dimension Markings (3.00m x 3.00m x 2.60m)
            // Ground width dimension line
            val dimY = groundY + 14f
            drawLine(CyanNeonPrimary, Offset(frontLeft.x, dimY), Offset(frontRight.x, dimY), 1.5f)
            drawLine(CyanNeonPrimary, Offset(frontLeft.x, dimY - 4f), Offset(frontLeft.x, dimY + 4f), 1.5f)
            drawLine(CyanNeonPrimary, Offset(frontRight.x, dimY - 4f), Offset(frontRight.x, dimY + 4f), 1.5f)

            // Height indicator
            val heightX = frontRight.x + 14f
            drawLine(GoldAdmin, Offset(heightX, peakY), Offset(heightX, groundY), 1.5f)
            drawLine(GoldAdmin, Offset(heightX - 4f, peakY), Offset(heightX + 4f, peakY), 1.5f)
            drawLine(GoldAdmin, Offset(heightX - 4f, groundY), Offset(heightX + 4f, groundY), 1.5f)
        }

        // Dimension overlay badges
        Text(
            text = "◄ 3.00 m (Breite) ►",
            color = CyanNeonPrimary,
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        )

        Text(
            text = "▲ 2.60 m Firsthöhe",
            color = GoldAdmin,
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 4.dp)
        )

        // Status badge
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .background(Color(0xFF0F172A).copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "${config.canvasType.weightGsm}g/m² | ${config.frameType.bagLabel}",
                color = Color.White,
                fontSize = 11.sp
            )
        }
    }
}

private data class RectF(val left: Float, val top: Float, val right: Float, val bottom: Float)
