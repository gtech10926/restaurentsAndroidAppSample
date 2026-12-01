package com.gtech.samplefood.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens

private val CardShape = RoundedCornerShape(Dimens.RadiusL)

private fun Modifier.cardFrame() = this
    .clip(CardShape)
    .background(BrandColors.Surface)
    .border(1.dp, BrandColors.Divider, CardShape)

private fun Modifier.unavailable(food: FoodItem) = graphicsLayer { alpha = if (food.isAvailable) 1f else 0.55f }

/** Vertical card for horizontal carousels and grids. */
@Composable
fun FoodGridCard(
    food: FoodItem,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.cardFrame().clickable(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
            FoodImage(food.imageRes, food.name, Modifier.fillMaxSize().unavailable(food))
            FavouriteButton(isFavourite, onToggleFavourite, Modifier.align(Alignment.TopEnd).padding(8.dp))
            RatingBadge(food.rating, Modifier.align(Alignment.BottomStart).padding(8.dp))
            if (!food.isAvailable) UnavailableTag(Modifier.align(Alignment.Center))
        }
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VegIndicator(food.isVeg, size = 12.dp)
                Spacer(Modifier.width(6.dp))
                Text(food.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                food.description,
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextMuted,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(rupees(food.price), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                AddButton(onAdd, enabled = food.isAvailable, compact = true)
            }
        }
    }
}

/** Horizontal row card for menu lists, search results and favourites. */
@Composable
fun FoodListCard(
    food: FoodItem,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier,
    categoryName: String? = null,
) {
    Row(modifier.cardFrame().clickable(onClick = onClick).padding(12.dp)) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VegIndicator(food.isVeg, size = 13.dp)
                if (food.tags.isNotEmpty()) {
                    val tag = when {
                        com.gtech.samplefood.domain.model.FoodTag.BESTSELLER in food.tags -> "Bestseller"
                        com.gtech.samplefood.domain.model.FoodTag.TODAYS_SPECIAL in food.tags -> "Today's special"
                        com.gtech.samplefood.domain.model.FoodTag.POPULAR in food.tags -> "Popular"
                        else -> null
                    }
                    tag?.let {
                        Text(
                            it.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandColors.AccentDark,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
            Text(food.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(rupees(food.price), style = MaterialTheme.typography.titleSmall)
                categoryName?.let {
                    Text("  •  $it", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                }
            }
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                RatingBadge(food.rating, filled = false)
                Icon(Icons.Rounded.Schedule, null, Modifier.padding(start = 10.dp).size(13.dp), tint = BrandColors.TextMuted)
                Text(" ${food.prepTimeMinutes} min", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted)
            }
            Text(
                food.description,
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        Box(Modifier.width(124.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(124.dp, 112.dp).clip(RoundedCornerShape(Dimens.RadiusM))) {
                    FoodImage(food.imageRes, food.name, Modifier.fillMaxSize().unavailable(food))
                    FavouriteButton(isFavourite, onToggleFavourite, Modifier.align(Alignment.TopEnd).padding(6.dp).size(32.dp))
                }
                Column(Modifier.pullUp(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AddButton(onAdd, enabled = food.isAvailable)
                    if (food.hasCustomisation && food.isAvailable) {
                        Text("Customisable", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

/** Large, image-led card used for "Today's Special". */
@Composable
fun FeatureFoodCard(food: FoodItem, onClick: () -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier, eyebrow: String) {
    Box(modifier.clip(CardShape).clickable(onClick = onClick)) {
        FoodImage(food.imageRes, food.name, Modifier.fillMaxWidth().height(220.dp))
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC0F2C25)), startY = 150f),
            ),
        )
        Text(
            eyebrow,
            style = MaterialTheme.typography.labelSmall,
            color = BrandColors.TextDark,
            modifier = Modifier.padding(14.dp).background(BrandColors.Accent, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Row(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VegIndicator(food.isVeg, size = 13.dp)
                    Spacer(Modifier.width(8.dp))
                    RatingBadge(food.rating, count = food.ratingCount)
                }
                Text(food.name, style = MaterialTheme.typography.headlineMedium, color = Color.White, modifier = Modifier.padding(top = 6.dp))
                Text(
                    food.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 12.dp)) {
                Text(rupees(food.price), style = MaterialTheme.typography.titleLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                AddButton(onAdd, enabled = food.isAvailable)
            }
        }
    }
}

@Composable
private fun UnavailableTag(modifier: Modifier = Modifier) {
    Text(
        "Currently unavailable",
        modifier.background(BrandColors.TextDark.copy(alpha = 0.85f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
    )
}

@Composable
fun FoodGridCardSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.cardFrame()) {
        SkeletonBox(Modifier.fillMaxWidth().aspectRatio(4f / 3f), radius = 0.dp)
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonBox(Modifier.fillMaxWidth(0.7f).height(14.dp), 4.dp)
            SkeletonBox(Modifier.fillMaxWidth().height(10.dp), 4.dp)
            SkeletonBox(Modifier.fillMaxWidth(0.5f).height(18.dp), 4.dp)
        }
    }
}

@Composable
fun FoodListCardSkeleton(modifier: Modifier = Modifier) {
    Row(modifier.cardFrame().padding(12.dp)) {
        Column(Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonBox(Modifier.size(14.dp), 3.dp)
            SkeletonBox(Modifier.fillMaxWidth(0.7f).height(16.dp), 4.dp)
            SkeletonBox(Modifier.fillMaxWidth(0.3f).height(14.dp), 4.dp)
            SkeletonBox(Modifier.fillMaxWidth().height(10.dp), 4.dp)
        }
        SkeletonBox(Modifier.size(124.dp, 112.dp))
    }
}

/** Draws the content [by] higher and shrinks its reported height, so it overlaps the element above without leaving a gap below. */
private fun Modifier.pullUp(by: androidx.compose.ui.unit.Dp) = this.then(
    Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val dy = by.roundToPx()
        layout(placeable.width, (placeable.height - dy).coerceAtLeast(0)) { placeable.place(0, -dy) }
    },
)
