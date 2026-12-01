package com.gtech.samplefood.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Central spacing, sizing and corner radius tokens. */
object Dimens {
    val SpaceXXS = 2.dp
    val SpaceXS = 4.dp
    val SpaceS = 8.dp
    val SpaceM = 12.dp
    val SpaceL = 16.dp
    val SpaceXL = 20.dp
    val SpaceXXL = 24.dp
    val SpaceXXXL = 32.dp
    val ScreenPadding = 20.dp
    val SectionSpacing = 28.dp

    val RadiusS = 10.dp
    val RadiusM = 14.dp
    val RadiusL = 20.dp
    val RadiusXL = 28.dp

    val IconS = 16.dp
    val IconM = 20.dp
    val IconL = 24.dp
    val TouchTarget = 48.dp
    val ButtonHeight = 54.dp

    val CardElevation = 2.dp
    val FoodCardWidth = 176.dp
    val FoodCardImageHeight = 128.dp
    val ListThumb = 96.dp
    val CategoryImage = 64.dp
    val BannerHeight = 184.dp
    val DetailImageHeight = 320.dp
    val BottomBarHeight = 72.dp
    val CartBarHeight = 60.dp
    val ContentMaxWidth = 640.dp
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(Dimens.RadiusS / 2),
    small = RoundedCornerShape(Dimens.RadiusS),
    medium = RoundedCornerShape(Dimens.RadiusM),
    large = RoundedCornerShape(Dimens.RadiusL),
    extraLarge = RoundedCornerShape(Dimens.RadiusXL),
)
