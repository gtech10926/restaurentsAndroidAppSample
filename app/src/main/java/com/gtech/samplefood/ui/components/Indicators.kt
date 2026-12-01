package com.gtech.samplefood.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens

/** Standard Indian veg (green dot) / non-veg (red triangle) food mark. */
@Composable
fun VegIndicator(isVeg: Boolean, modifier: Modifier = Modifier, size: Dp = 14.dp) {
    val color = if (isVeg) BrandColors.Veg else BrandColors.NonVeg
    Box(
        modifier
            .size(size)
            .background(Color.White, RoundedCornerShape(2.dp))
            .border(1.3.dp, color, RoundedCornerShape(2.dp))
            .semantics { contentDescription = if (isVeg) "Vegetarian" else "Non-vegetarian" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(size * 0.5f)) {
            if (isVeg) {
                drawCircle(color)
            } else {
                val path = Path().apply {
                    moveTo(this@Canvas.size.width / 2, 0f)
                    lineTo(this@Canvas.size.width, this@Canvas.size.height)
                    lineTo(0f, this@Canvas.size.height)
                    close()
                }
                drawPath(path, color)
            }
        }
    }
}

@Composable
fun VegLabel(isVeg: Boolean, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        VegIndicator(isVeg)
        Text(
            if (isVeg) "Vegetarian" else "Non-vegetarian",
            style = MaterialTheme.typography.labelMedium,
            color = if (isVeg) BrandColors.Veg else BrandColors.NonVeg,
        )
    }
}

@Composable
fun RatingBadge(rating: Double, modifier: Modifier = Modifier, count: Int? = null, filled: Boolean = true) {
    Row(
        modifier
            .background(if (filled) BrandColors.Primary else BrandColors.PrimaryTint, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Star, null, Modifier.size(12.dp), tint = if (filled) BrandColors.Accent else BrandColors.AccentDark)
        Text(
            " " + "%.1f".format(rating) + (count?.let { " ($it)" } ?: ""),
            style = MaterialTheme.typography.labelSmall,
            color = if (filled) Color.White else BrandColors.Primary,
        )
    }
}

/** Small persistent marker that this build runs on sample data. */
@Composable
fun DemoChip(modifier: Modifier = Modifier, onDark: Boolean = false, text: String = "DEMO") {
    Row(
        modifier
            .background(if (onDark) BrandColors.Accent else BrandColors.AccentTint, CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Science, null, Modifier.size(11.dp), tint = if (onDark) BrandColors.TextDark else BrandColors.AccentDark)
        Text(
            " $text",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (onDark) BrandColors.TextDark else BrandColors.AccentDark,
        )
    }
}

/** Full-width demo label + disclaimer used on demo-only screens. */
@Composable
fun DemoNotice(modifier: Modifier = Modifier, showDisclaimer: Boolean = true) {
    androidx.compose.foundation.layout.Column(
        modifier
            .background(BrandColors.AccentTint, RoundedCornerShape(Dimens.RadiusM))
            .border(1.dp, BrandColors.Accent.copy(alpha = 0.4f), RoundedCornerShape(Dimens.RadiusM))
            .padding(Dimens.SpaceM),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Science, null, Modifier.size(Dimens.IconS), tint = BrandColors.AccentDark)
            Text(
                "  " + MockData.DEMO_LABEL,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = BrandColors.AccentDark,
            )
        }
        if (showDisclaimer) {
            Text(
                MockData.DEMO_DISCLAIMER,
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextDark,
                modifier = Modifier.padding(top = Dimens.SpaceXS),
            )
        }
    }
}

@Composable
fun OrderStatusChip(order: Order, modifier: Modifier = Modifier) {
    val (bg, fg) = when {
        order.isCancelled -> BrandColors.ErrorTint to BrandColors.Error
        order.isCompleted -> BrandColors.SuccessTint to BrandColors.Success
        else -> BrandColors.AccentTint to BrandColors.AccentDark
    }
    Text(
        order.status.label(order.type),
        modifier.background(bg, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall,
        color = fg,
    )
}

@Composable
fun PagerDots(count: Int, current: Int, modifier: Modifier = Modifier, activeColor: Color = BrandColors.Primary, inactive: Color = BrandColors.Outline) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { i ->
            val active = i == current
            Box(
                Modifier
                    .size(width = if (active) 22.dp else 7.dp, height = 7.dp)
                    .background(if (active) activeColor else inactive, CircleShape),
            )
        }
    }
}

