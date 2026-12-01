package com.gtech.samplefood.ui.components

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.SerifDisplay

/**
 * Default brand symbol: a serving bowl with three rising lines of steam,
 * set on a forest-green tile. Drawn in code so it scales crisply everywhere.
 */
@Composable
fun BrandLogoMark(size: Dp, modifier: Modifier = Modifier, tile: Color = BrandColors.Primary) {
    val customLogo = BrandConfig.LOGO_RES
    if (customLogo != null) {
        androidx.compose.foundation.Image(
            androidx.compose.ui.res.painterResource(customLogo),
            contentDescription = "${BrandConfig.APP_NAME} logo",
            modifier = modifier.size(size),
        )
        return
    }
    Canvas(modifier.size(size).semantics { contentDescription = "${BrandConfig.APP_NAME} logo" }) {
        val s = this.size.minDimension
        drawRoundRect(tile, cornerRadius = CornerRadius(s * 0.28f), size = Size(s, s))
        val stroke = s * 0.065f
        // Steam
        for (i in -1..1) {
            val x = s * 0.5f + i * s * 0.14f
            val path = Path().apply {
                moveTo(x, s * 0.47f)
                cubicTo(x - s * 0.06f, s * 0.40f, x + s * 0.06f, s * 0.33f, x, s * 0.24f)
            }
            drawPath(path, BrandColors.Secondary, style = Stroke(width = stroke, cap = StrokeCap.Round))
        }
        // Bowl
        val bowl = Path().apply {
            moveTo(s * 0.2f, s * 0.55f)
            lineTo(s * 0.8f, s * 0.55f)
            cubicTo(s * 0.78f, s * 0.72f, s * 0.64f, s * 0.80f, s * 0.5f, s * 0.80f)
            cubicTo(s * 0.36f, s * 0.80f, s * 0.22f, s * 0.72f, s * 0.2f, s * 0.55f)
            close()
        }
        drawPath(bowl, BrandColors.Accent)
        drawLine(BrandColors.Accent, Offset(s * 0.16f, s * 0.55f), Offset(s * 0.84f, s * 0.55f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    onDark: Boolean = false,
    titleSize: TextUnit = 22.sp,
    showSubtitle: Boolean = true,
) {
    Column(modifier) {
        Text(
            BrandConfig.WORDMARK_TITLE,
            fontFamily = SerifDisplay,
            fontSize = titleSize,
            color = if (onDark) BrandColors.Secondary else BrandColors.Primary,
        )
        if (showSubtitle) {
            Text(
                BrandConfig.WORDMARK_SUBTITLE,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = (titleSize.value * 0.18f).sp,
                color = if (onDark) BrandColors.Accent else BrandColors.AccentDark,
            )
        }
    }
}

@Composable
fun BrandLogo(modifier: Modifier = Modifier, markSize: Dp = 40.dp, onDark: Boolean = false, titleSize: TextUnit = 20.sp) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BrandLogoMark(markSize)
        BrandWordmark(onDark = onDark, titleSize = titleSize)
    }
}
