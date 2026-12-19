package com.example.lansiacare.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.lansiacare.ui.theme.CareBlue
import com.example.lansiacare.ui.theme.CareBlueDark
import com.example.lansiacare.ui.theme.CareBlueSoft

@Composable
fun LansiaCareHeartLogo(
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Heart outline matching the CareSync splash reference
        val heartPath = Path().apply {
            moveTo(w * 0.5f, h * 0.84f)
            cubicTo(
                w * 0.14f, h * 0.62f,
                w * 0.06f, h * 0.34f,
                w * 0.24f, h * 0.20f
            )
            cubicTo(
                w * 0.36f, h * 0.11f,
                w * 0.47f, h * 0.19f,
                w * 0.50f, h * 0.27f
            )
            cubicTo(
                w * 0.53f, h * 0.19f,
                w * 0.64f, h * 0.11f,
                w * 0.76f, h * 0.20f
            )
            cubicTo(
                w * 0.94f, h * 0.34f,
                w * 0.86f, h * 0.62f,
                w * 0.50f, h * 0.84f
            )
            close()
        }

        drawPath(
            path = heartPath,
            color = tint,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Pulse / stethoscope curve inside heart
        val pulsePath = Path().apply {
            moveTo(w * 0.26f, h * 0.48f)
            lineTo(w * 0.39f, h * 0.48f)
            lineTo(w * 0.45f, h * 0.36f)
            lineTo(w * 0.53f, h * 0.60f)
            lineTo(w * 0.59f, h * 0.44f)
            lineTo(w * 0.64f, h * 0.48f)
            lineTo(w * 0.74f, h * 0.48f)
        }

        drawPath(
            path = pulsePath,
            color = tint,
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun MedicalHeaderIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 140.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Soft circular backdrop
        drawCircle(
            color = CareBlueSoft,
            radius = w * 0.42f,
            center = Offset(w * 0.52f, h * 0.52f)
        )

        // Medical clipboard / card
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.24f, h * 0.16f),
            size = Size(w * 0.52f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
            color = CareBlueDark,
            topLeft = Offset(w * 0.24f, h * 0.16f),
            size = Size(w * 0.52f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = w * 0.025f)
        )

        // Top clip
        drawRoundRect(
            color = CareBlue,
            topLeft = Offset(w * 0.40f, h * 0.11f),
            size = Size(w * 0.20f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )

        // Medical cross badge
        drawCircle(
            color = CareBlue,
            radius = w * 0.13f,
            center = Offset(w * 0.50f, h * 0.41f)
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.50f, h * 0.34f),
            end = Offset(w * 0.50f, h * 0.48f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.43f, h * 0.41f),
            end = Offset(w * 0.57f, h * 0.41f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )

        // Lines representing health records
        drawLine(
            color = CareBlue.copy(alpha = 0.45f),
            start = Offset(w * 0.34f, h * 0.62f),
            end = Offset(w * 0.66f, h * 0.62f),
            strokeWidth = w * 0.03f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = CareBlue.copy(alpha = 0.30f),
            start = Offset(w * 0.34f, h * 0.71f),
            end = Offset(w * 0.58f, h * 0.71f),
            strokeWidth = w * 0.03f,
            cap = StrokeCap.Round
        )
    }
}
