package com.gtech.samplefood.ui.screens.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.model.FoodTag
import com.gtech.samplefood.domain.model.SpiceLevel
import com.gtech.samplefood.ui.common.LocalFoodActions
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.BorderedSurface
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.FavouriteButton
import com.gtech.samplefood.ui.components.FoodGridCard
import com.gtech.samplefood.ui.components.FoodImage
import com.gtech.samplefood.ui.components.Hairline
import com.gtech.samplefood.ui.components.LightStatusBarIcons
import com.gtech.samplefood.ui.components.PrimaryButton
import com.gtech.samplefood.ui.components.QuantityStepper
import com.gtech.samplefood.ui.components.RatingBadge
import com.gtech.samplefood.ui.components.VegLabel
import com.gtech.samplefood.ui.components.rupees
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.launch

@Composable
fun FoodDetailScreen(onBack: () -> Unit, onCart: () -> Unit) {
    val vm = appViewModel { c, s -> FoodDetailViewModel(c, s) }
    val state by vm.state.collectAsStateWithLifecycle()
    val food = state.food
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()

    if (food == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            EmptyState(Icons.Rounded.SearchOff, "Dish not found", "This dish is no longer on the menu.", actionLabel = "Go back", onAction = onBack)
        }
        return
    }
    val listState = rememberLazyListState()
    val collapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    LightStatusBarIcons(enabled = !collapsed)

    Box(Modifier.fillMaxSize().background(BrandColors.Background)) {
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 120.dp)) {
            item(key = "image") {
                Box(Modifier.fillMaxWidth().height(Dimens.DetailImageHeight)) {
                    FoodImage(
                        food.imageRes, food.name,
                        Modifier.fillMaxSize().graphicsLayer {
                            translationY = listState.firstVisibleItemScrollOffset * 0.4f
                        },
                    )
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x80000000), Color.Transparent, Color.Transparent))))
                }
            }
            item(key = "content") {
                DetailContent(
                    state = state,
                    onVariant = vm::selectVariant,
                    onAddOn = vm::toggleAddOn,
                    onSpice = vm::selectSpice,
                )
            }
            if (state.related.isNotEmpty()) item(key = "related") { RelatedRow(state.related) }
        }

        TopOverlay(food.name, collapsed, state.isFavourite, onBack, vm::toggleFavourite)

        BottomAddBar(
            quantity = state.selection.quantity,
            total = state.total,
            available = food.isAvailable,
            onDecrease = vm::decrement,
            onIncrease = vm::increment,
            onAdd = {
                vm.addToCart { message ->
                    onBack()
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        if (snackbar.showSnackbar(message, "VIEW CART", duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) onCart()
                    }
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun TopOverlay(title: String, collapsed: Boolean, isFavourite: Boolean, onBack: () -> Unit, onFavourite: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (collapsed) BrandColors.Background else Color.Transparent)
            .statusBarsPadding()
            .padding(horizontal = Dimens.SpaceM, vertical = Dimens.SpaceS),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(onClick = onBack, shape = CircleShape, color = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandColors.TextDark) }
        }
        Text(
            if (collapsed) title else "",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f).padding(horizontal = Dimens.SpaceM),
            maxLines = 1,
        )
        FavouriteButton(isFavourite, onFavourite, Modifier.size(40.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    state: FoodDetailUiState,
    onVariant: (com.gtech.samplefood.domain.model.Variant) -> Unit,
    onAddOn: (com.gtech.samplefood.domain.model.AddOn) -> Unit,
    onSpice: (SpiceLevel) -> Unit,
) {
    val food = state.food ?: return
    Column(
        Modifier
            .offset(y = (-28).dp)
            .fillMaxWidth()
            .background(BrandColors.Background, RoundedCornerShape(topStart = Dimens.RadiusXL, topEnd = Dimens.RadiusXL))
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceXL),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VegLabel(food.isVeg)
            Spacer(Modifier.weight(1f))
            val tag = when {
                FoodTag.BESTSELLER in food.tags -> "BESTSELLER"
                FoodTag.TODAYS_SPECIAL in food.tags -> "TODAY'S SPECIAL"
                else -> null
            }
            tag?.let {
                Text(
                    it, style = MaterialTheme.typography.labelSmall, color = BrandColors.AccentDark,
                    modifier = Modifier.background(BrandColors.AccentTint, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Text(food.name, style = MaterialTheme.typography.displaySmall, color = BrandColors.Primary, modifier = Modifier.padding(top = Dimens.SpaceS))
        Text(state.categoryName, style = MaterialTheme.typography.labelMedium, color = BrandColors.TextMuted)
        Row(Modifier.padding(top = Dimens.SpaceM), verticalAlignment = Alignment.CenterVertically) {
            Text(rupees(food.price), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(Dimens.SpaceM))
            RatingBadge(food.rating, count = food.ratingCount)
        }
        Text(food.description, style = MaterialTheme.typography.bodyLarge, color = BrandColors.TextMuted, modifier = Modifier.padding(top = Dimens.SpaceM))

        if (!food.isAvailable) {
            Row(
                Modifier.padding(top = Dimens.SpaceL).fillMaxWidth().background(BrandColors.ErrorTint, RoundedCornerShape(Dimens.RadiusM)).padding(Dimens.SpaceM),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.WarningAmber, null, tint = BrandColors.Error)
                Text("This dish is currently unavailable. Please check back later.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = Dimens.SpaceS))
            }
        }

        Row(Modifier.padding(top = Dimens.SpaceXL), horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)) {
            InfoTile(Icons.Rounded.Schedule, "Prep time", "${food.prepTimeMinutes} min", Modifier.weight(1f))
            InfoTile(Icons.Rounded.RestaurantMenu, "Portion", food.portion, Modifier.weight(1f))
            InfoTile(Icons.Rounded.LocalFireDepartment, "Spice", state.selection.spice?.label ?: "None", Modifier.weight(1f))
        }

        SectionTitle("Ingredients")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS), verticalArrangement = Arrangement.spacedBy(Dimens.SpaceS)) {
            food.ingredients.forEach {
                Text(
                    it, style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.background(Color.White, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        if (food.variants.size > 1) {
            SectionTitle("Choose size", "Required")
            food.variants.forEach { v ->
                OptionRow(
                    title = v.name,
                    subtitle = v.description.ifBlank { null },
                    price = if (v.priceDelta == 0) "" else (if (v.priceDelta > 0) "+" else "") + rupees(v.priceDelta),
                    selected = state.selection.variant == v,
                    radio = true,
                    onClick = { onVariant(v) },
                )
            }
        }
        if (food.addOns.isNotEmpty()) {
            SectionTitle("Add-ons", "Optional")
            food.addOns.forEach { a ->
                OptionRow(a.name, null, "+" + rupees(a.price), a in state.selection.addOns, radio = false) { onAddOn(a) }
            }
        }
        if (food.spiceLevel != null) {
            SectionTitle("Spice level")
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)) {
                SpiceLevel.entries.forEach { level ->
                    BorderedSurface(state.selection.spice == level, onClick = { onSpice(level) }, modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(vertical = Dimens.SpaceM), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row { repeat(level.ordinal + 1) { Icon(Icons.Rounded.LocalFireDepartment, null, Modifier.size(16.dp), tint = BrandColors.NonVeg) } }
                            Text(level.label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, hint: String? = null) {
    Row(Modifier.padding(top = Dimens.SpaceXXL, bottom = Dimens.SpaceM), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleLarge)
        hint?.let {
            Text(
                it, style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted,
                modifier = Modifier.padding(start = Dimens.SpaceS).background(BrandColors.Divider, CircleShape).padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun InfoTile(icon: ImageVector, label: String, value: String, modifier: Modifier) {
    Column(
        modifier.background(Color.White, RoundedCornerShape(Dimens.RadiusM)).padding(Dimens.SpaceM),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = BrandColors.Accent)
        Text(value, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp), maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted)
    }
}

@Composable
private fun OptionRow(title: String, subtitle: String?, price: String, selected: Boolean, radio: Boolean, onClick: () -> Unit) {
    BorderedSurface(selected, onClick, Modifier.fillMaxWidth().padding(bottom = Dimens.SpaceS)) {
        Row(Modifier.padding(horizontal = Dimens.SpaceS, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            if (radio) {
                RadioButton(selected, onClick, colors = RadioButtonDefaults.colors(selectedColor = BrandColors.Primary))
            } else {
                Checkbox(selected, { onClick() }, colors = CheckboxDefaults.colors(checkedColor = BrandColors.Primary))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted) }
            }
            Text(price, style = MaterialTheme.typography.titleSmall, color = BrandColors.TextMuted, modifier = Modifier.padding(end = Dimens.SpaceM))
        }
    }
}

@Composable
private fun RelatedRow(related: List<FoodItem>) {
    val actions = LocalFoodActions.current
    Column {
        Hairline(Modifier.padding(horizontal = Dimens.ScreenPadding))
        Text("You may also like", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(Dimens.ScreenPadding))
        LazyRow(contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding), horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
            items(related, key = { it.id }) { food ->
                FoodGridCard(
                    food, actions.isFavourite(food), onClick = { actions.open(food) }, onAdd = { actions.add(food) },
                    onToggleFavourite = { actions.toggleFavourite(food) }, modifier = Modifier.width(Dimens.FoodCardWidth),
                )
            }
        }
    }
}

@Composable
private fun BottomAddBar(
    quantity: Int,
    total: Int,
    available: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier,
) {
    Surface(modifier.fillMaxWidth(), color = Color.White, shadowElevation = 16.dp, shape = RoundedCornerShape(topStart = Dimens.RadiusL, topEnd = Dimens.RadiusL)) {
        Row(
            Modifier.navigationBarsPadding().padding(Dimens.SpaceL).widthIn(max = Dimens.ContentMaxWidth),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuantityStepper(quantity, onDecrease, onIncrease, large = true, canIncrease = available)
            Spacer(Modifier.width(Dimens.SpaceM))
            AnimatedContent(
                total,
                transitionSpec = { (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut()) },
                label = "price",
                modifier = Modifier.weight(1f),
            ) { amount ->
                PrimaryButton(
                    text = if (available) "Add to Cart" else "Unavailable",
                    trailing = if (available) rupees(amount) else null,
                    onClick = onAdd,
                    enabled = available,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
