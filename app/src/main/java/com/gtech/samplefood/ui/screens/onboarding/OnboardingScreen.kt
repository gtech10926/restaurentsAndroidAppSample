package com.gtech.samplefood.ui.screens.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.R
import com.gtech.samplefood.domain.repository.SessionRepository
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.DemoChip
import com.gtech.samplefood.ui.components.FoodImage
import com.gtech.samplefood.ui.components.LightStatusBarIcons
import com.gtech.samplefood.ui.components.PagerDots
import com.gtech.samplefood.ui.components.PrimaryButton
import com.gtech.samplefood.ui.components.BrandLogo
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingPage(@DrawableRes val image: Int, val eyebrow: String, val title: String, val body: String)

private val pages = listOf(
    OnboardingPage(R.drawable.hero_thali, "DISCOVER", "Discover Delicious Food", "Explore a handcrafted menu of North Indian classics, biryanis, South Indian favourites and more."),
    OnboardingPage(R.drawable.food_butter_chicken, "ORDER", "Order Your Favourite Meals", "Customise portions, add-ons and spice level, then check out in a few taps."),
    OnboardingPage(R.drawable.hero_tandoor, "ENJOY", "Enjoy Easy Pickup and Delivery", "Choose home delivery or pick up from the restaurant, and track every step of your order."),
)

class OnboardingViewModel(private val session: SessionRepository) : ViewModel() {
    fun complete(then: () -> Unit) {
        viewModelScope.launch {
            session.setOnboardingCompleted()
            then()
        }
    }
}

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val vm = appViewModel { c, _ -> OnboardingViewModel(c.sessionRepository) }
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val isLast = pager.currentPage == pages.lastIndex
    LightStatusBarIcons()

    Box(Modifier.fillMaxSize().background(BrandColors.Background)) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { index ->
            val page = pages[index]
            val pageOffset = (pager.currentPage - index + pager.currentPageOffsetFraction).absoluteValue
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().weight(0.58f)) {
                    FoodImage(page.image, null, Modifier.fillMaxSize().graphicsLayer { scaleX = 1f + pageOffset * 0.15f; scaleY = scaleX })
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x66000000), Color.Transparent, Color.Transparent))))
                }
                Spacer(Modifier.weight(0.42f))
            }
        }

        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceS),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandLogo(markSize = 34.dp, onDark = true)
            Spacer(Modifier.weight(1f))
            if (!isLast) {
                TextButton(onClick = { vm.complete(onDone) }) {
                    Text("Skip", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.47f)
                .background(BrandColors.Background, RoundedCornerShape(topStart = Dimens.RadiusXL, topEnd = Dimens.RadiusXL))
                .navigationBarsPadding()
                .padding(horizontal = Dimens.SpaceXXL, vertical = Dimens.SpaceXXL),
        ) {
            AnimatedContent(pager.currentPage, label = "onboardingText") { index ->
                val page = pages[index]
                Column {
                    Text(page.eyebrow, style = MaterialTheme.typography.labelMedium, color = BrandColors.AccentDark)
                    Spacer(Modifier.height(Dimens.SpaceS))
                    Text(page.title, style = MaterialTheme.typography.displaySmall, color = BrandColors.Primary)
                    Spacer(Modifier.height(Dimens.SpaceM))
                    Text(page.body, style = MaterialTheme.typography.bodyLarge, color = BrandColors.TextMuted)
                }
            }
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PagerDots(pages.size, pager.currentPage)
                Spacer(Modifier.weight(1f))
                DemoChip()
            }
            Spacer(Modifier.height(Dimens.SpaceXL))
            PrimaryButton(
                text = if (isLast) "Get Started" else "Next",
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                trailing = null,
                onClick = {
                    if (isLast) vm.complete(onDone) else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                },
                modifier = Modifier.fillMaxWidth().widthIn(max = Dimens.ContentMaxWidth),
            )
        }
    }
}

