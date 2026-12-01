package com.gtech.samplefood.ui.screens.splash

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.domain.repository.SessionRepository
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.DemoChip
import com.gtech.samplefood.ui.components.LightStatusBarIcons
import com.gtech.samplefood.ui.components.BrandLogoMark
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.SerifDisplay
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SplashViewModel(private val session: SessionRepository) : ViewModel() {
    suspend fun isOnboarded(): Boolean = session.onboardingCompleted.first()
}

@Composable
fun SplashScreen(onFinished: (onboarded: Boolean) -> Unit) {
    val vm = appViewModel { c, _ -> SplashViewModel(c.sessionRepository) }
    val logoScale = remember { Animatable(0.6f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffset = remember { Animatable(24f) }
    LightStatusBarIcons()

    LaunchedEffect(Unit) {
        coroutineScope {
            val onboarded = async { vm.isOnboarded() }
            launch { logoAlpha.animateTo(1f, tween(500)) }
            logoScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
            launch { textOffset.animateTo(0f, tween(500, easing = FastOutSlowInEasing)) }
            textAlpha.animateTo(1f, tween(500))
            delay(900)
            onFinished(onboarded.await())
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(BrandColors.PrimaryLight, BrandColors.Primary, BrandColors.PrimaryDark), radius = 1400f)),
    ) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            BrandLogoMark(
                112.dp,
                Modifier.graphicsLayer { scaleX = logoScale.value; scaleY = logoScale.value; alpha = logoAlpha.value },
                tile = BrandColors.PrimaryDark,
            )
            Spacer(Modifier.height(28.dp))
            Column(
                Modifier.graphicsLayer { alpha = textAlpha.value; translationY = textOffset.value },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(BrandConfig.WORDMARK_TITLE, fontFamily = SerifDisplay, fontSize = 42.sp, color = BrandColors.Secondary, textAlign = TextAlign.Center)
                Text(BrandConfig.WORDMARK_SUBTITLE, style = MaterialTheme.typography.labelMedium, letterSpacing = 8.sp, color = BrandColors.Accent)
                Spacer(Modifier.height(18.dp))
                Text(
                    MockData.restaurant.tagline,
                    style = MaterialTheme.typography.bodyLarge,
                    color = BrandColors.Secondary.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                )
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp).graphicsLayer { alpha = textAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DemoChip(onDark = true, text = BrandConfig.DEMO_LABEL)
            Text("Built by ${BrandConfig.DEVELOPER}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.65f))
        }
    }
}
