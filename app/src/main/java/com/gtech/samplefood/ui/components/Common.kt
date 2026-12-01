package com.gtech.samplefood.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens

/** Bundled food photo loaded off the main thread by Coil, with a crossfade. */
@Composable
fun FoodImage(@DrawableRes res: Int, contentDescription: String?, modifier: Modifier = Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current).data(res).crossfade(250).build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.background(BrandColors.Shimmer),
    )
}

fun Modifier.shimmer(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = -400f, targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart), label = "x",
    )
    background(
        Brush.linearGradient(
            listOf(BrandColors.Shimmer, BrandColors.ShimmerHighlight, BrandColors.Shimmer),
            start = Offset(x, 0f), end = Offset(x + 400f, 200f),
        ),
    )
}

@Composable
fun SkeletonBox(modifier: Modifier, radius: androidx.compose.ui.unit.Dp = Dimens.RadiusM) {
    Box(modifier.clip(RoundedCornerShape(radius)).shimmer())
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = Dimens.ScreenPadding),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = BrandColors.TextDark)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted) }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = BrandColors.AccentDark)
            }
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    trailing: String? = null,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.height(Dimens.ButtonHeight),
        shape = RoundedCornerShape(Dimens.RadiusM),
        colors = ButtonDefaults.buttonColors(
            containerColor = BrandColors.Primary,
            contentColor = Color.White,
            disabledContainerColor = BrandColors.Outline,
            disabledContentColor = BrandColors.TextMuted,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Dimens.SpaceXL),
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.5.dp)
        } else {
            if (trailing != null) {
                Text(trailing, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.weight(1f))
                Text(text, style = MaterialTheme.typography.labelLarge)
                icon?.let { Icon(it, null, Modifier.padding(start = 6.dp).size(Dimens.IconM)) }
            } else {
                icon?.let { Icon(it, null, Modifier.padding(end = 8.dp).size(Dimens.IconM)) }
                Text(text, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(Dimens.ButtonHeight),
        shape = RoundedCornerShape(Dimens.RadiusM),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandColors.Primary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandColors.Primary),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Dimens.SpaceM),
    ) {
        icon?.let { Icon(it, null, Modifier.padding(end = 8.dp).size(Dimens.IconM)) }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Saffron-outlined ADD pill used on every food card. */
@Composable
fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, compact: Boolean = false) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(if (compact) 32.dp else 36.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) Color.White else BrandColors.Background,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (enabled) BrandColors.Accent else BrandColors.Outline),
        shadowElevation = if (enabled) 2.dp else 0.dp,
    ) {
        Row(
            Modifier.padding(horizontal = if (compact) 14.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                if (enabled) "ADD" else "SOLD OUT",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (enabled) BrandColors.Primary else BrandColors.TextMuted,
            )
            if (enabled) Icon(Icons.Rounded.Add, null, Modifier.padding(start = 2.dp).size(14.dp), tint = BrandColors.Accent)
        }
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    canIncrease: Boolean = true,
) {
    val height = if (large) 48.dp else 34.dp
    Row(
        modifier
            .height(height)
            .background(BrandColors.Primary, RoundedCornerShape(10.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onDecrease, modifier = Modifier.size(height)) {
            Icon(Icons.Rounded.Remove, "Decrease quantity", tint = Color.White, modifier = Modifier.size(if (large) 22.dp else 16.dp))
        }
        Text(
            quantity.toString(),
            modifier = Modifier.widthIn(min = if (large) 28.dp else 18.dp),
            textAlign = TextAlign.Center,
            style = if (large) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge,
            color = Color.White,
        )
        IconButton(onClick = onIncrease, enabled = canIncrease, modifier = Modifier.size(height)) {
            Icon(Icons.Rounded.Add, "Increase quantity", tint = if (canIncrease) Color.White else Color.White.copy(alpha = 0.4f), modifier = Modifier.size(if (large) 22.dp else 16.dp))
        }
    }
}

@Composable
fun FavouriteButton(isFavourite: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, onImage: Boolean = true) {
    Surface(
        onClick = onToggle,
        modifier = modifier.size(36.dp),
        shape = CircleShape,
        color = if (onImage) Color.White.copy(alpha = 0.92f) else BrandColors.Background,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isFavourite) "Remove from favourites" else "Add to favourites",
                tint = if (isFavourite) BrandColors.NonVeg else BrandColors.TextDark,
                modifier = Modifier.size(Dimens.IconM),
            )
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = Dimens.SpaceXXXL, vertical = Dimens.SpaceXXXL),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(112.dp).background(BrandColors.PrimaryTint, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(80.dp).background(BrandColors.Secondary, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(40.dp), tint = BrandColors.Primary)
            }
        }
        Spacer(Modifier.height(Dimens.SpaceXL))
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Dimens.SpaceS))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(Dimens.SpaceXL))
            PrimaryButton(actionLabel, onAction, Modifier.widthIn(min = 200.dp))
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    dismissLabel: String = "Cancel",
    icon: ImageVector? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = icon?.let { { Icon(it, null, tint = if (destructive) BrandColors.Error else BrandColors.Primary) } },
        title = { Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (destructive) BrandColors.Error else BrandColors.Primary, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissLabel, color = BrandColors.TextMuted) } },
        containerColor = Color.White,
        shape = RoundedCornerShape(Dimens.RadiusL),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted) }
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandColors.Background),
    )
}

@Composable
fun PriceRow(label: String, value: String, modifier: Modifier = Modifier, emphasise: Boolean = false, valueColor: Color = BrandColors.TextDark, note: String? = null) {
    Row(modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                label,
                style = if (emphasise) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                color = if (emphasise) BrandColors.TextDark else BrandColors.TextMuted,
            )
            note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = BrandColors.Success) }
        }
        Text(
            value,
            style = if (emphasise) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
            color = valueColor,
        )
    }
}

/** White rounded content card used throughout the app. */
@Composable
fun AppCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, padding: androidx.compose.ui.unit.Dp = Dimens.SpaceL, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(Dimens.RadiusL)
    Column(
        modifier
            .clip(shape)
            .background(BrandColors.Surface)
            .border(1.dp, BrandColors.Divider, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun CardTitle(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(modifier.padding(bottom = Dimens.SpaceM), verticalAlignment = Alignment.CenterVertically) {
        icon?.let {
            Box(Modifier.size(32.dp).background(BrandColors.PrimaryTint, CircleShape), contentAlignment = Alignment.Center) {
                Icon(it, null, Modifier.size(18.dp), tint = BrandColors.Primary)
            }
            Spacer(Modifier.width(Dimens.SpaceM))
        }
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(BrandColors.Divider))
}

@Composable
fun IconCircle(icon: ImageVector, modifier: Modifier = Modifier, tint: Color = BrandColors.Primary, background: Color = BrandColors.PrimaryTint, size: androidx.compose.ui.unit.Dp = 40.dp) {
    Box(modifier.size(size).background(background, CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(size * 0.5f), tint = tint)
    }
}

@Composable
fun BorderedSurface(selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.RadiusM),
        color = if (selected) BrandColors.PrimaryTint else Color.White,
        border = androidx.compose.foundation.BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) BrandColors.Primary else BrandColors.Divider),
        content = content,
    )
}


@Composable
fun AppSnackbar(data: androidx.compose.material3.SnackbarData) {
    androidx.compose.material3.Snackbar(
        snackbarData = data,
        shape = RoundedCornerShape(Dimens.RadiusM),
        containerColor = BrandColors.TextDark,
        contentColor = Color.White,
        actionColor = BrandColors.Accent,
    )
}
