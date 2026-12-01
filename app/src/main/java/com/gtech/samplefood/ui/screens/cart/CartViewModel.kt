package com.gtech.samplefood.ui.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.Coupon
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.PriceBreakdown
import com.gtech.samplefood.domain.model.Restaurant
import com.gtech.samplefood.domain.usecase.CouponResult
import com.gtech.samplefood.domain.usecase.PriceCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CouponFeedback(val message: String, val success: Boolean)

data class CartUiState(
    val loaded: Boolean = false,
    val lines: List<CartLine> = emptyList(),
    val breakdown: PriceBreakdown = PriceBreakdown.Empty,
    val coupons: List<Coupon> = emptyList(),
    val couponInput: String = "",
    val couponFeedback: CouponFeedback? = null,
    val restaurant: Restaurant? = null,
) {
    val isEmpty get() = loaded && lines.isEmpty()
}

class CartViewModel(container: AppContainer) : ViewModel() {
    private val cart = container.cartRepository
    private val menu = container.menuRepository
    private val couponInput = MutableStateFlow("")
    private val feedback = MutableStateFlow<CouponFeedback?>(null)

    val state: StateFlow<CartUiState> = combine(cart.lines, cart.appliedCoupon, menu.restaurant, couponInput, feedback) { lines, coupon, restaurant, input, fb ->
        CartUiState(
            loaded = true,
            lines = lines,
            breakdown = PriceCalculator.calculate(lines, coupon, OrderType.DELIVERY, restaurant),
            coupons = menu.coupons.filter { it.isActive },
            couponInput = input,
            couponFeedback = fb,
            restaurant = restaurant,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartUiState())

    fun setCouponInput(value: String) {
        // Keep the raw text so the keyboard's composing state is not disturbed; normalise on apply.
        couponInput.value = value.take(20)
        feedback.value = null
    }

    fun applyCoupon(code: String = couponInput.value) {
        viewModelScope.launch {
            val subtotal = state.value.breakdown.subtotal
            feedback.value = when (val result = cart.applyCoupon(code.filter { !it.isWhitespace() }.uppercase(), subtotal)) {
                is CouponResult.Valid -> {
                    couponInput.value = ""
                    null // the applied-coupon banner already confirms success
                }
                is CouponResult.Invalid -> CouponFeedback(result.message, false)
            }
        }
    }

    fun removeCoupon() {
        viewModelScope.launch { cart.removeCoupon(); feedback.update { null } }
    }

    fun changeQuantity(line: CartLine, delta: Int) {
        viewModelScope.launch { cart.updateQuantity(line.id, line.quantity + delta) }
    }

    fun remove(line: CartLine) {
        viewModelScope.launch { cart.remove(line.id) }
    }

    fun restore(line: CartLine) {
        viewModelScope.launch { cart.add(line.food, line.variant, line.addOns, line.spiceLevel, line.quantity) }
    }

    fun clear() {
        viewModelScope.launch { cart.clear() }
    }
}
