package com.gtech.samplefood.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.CheckoutDraft
import com.gtech.samplefood.domain.model.Coupon
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.PaymentMethod
import com.gtech.samplefood.domain.model.PriceBreakdown
import com.gtech.samplefood.domain.model.Restaurant
import com.gtech.samplefood.domain.usecase.CheckoutValidator
import com.gtech.samplefood.domain.usecase.PriceCalculator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Instruction(val label: String) { LEAVE_AT_DOOR("Leave at door"), CALL_BEFORE("Call before delivery"), NO_CUTLERY("No cutlery") }

data class CheckoutForm(
    val orderType: OrderType = OrderType.DELIVERY,
    val selectedAddressId: Long? = null,
    val instructions: Set<Instruction> = emptySet(),
    val otherInstructions: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.COD,
    val placing: Boolean = false,
    val error: String? = null,
)

data class CheckoutUiState(
    val loaded: Boolean = false,
    val form: CheckoutForm = CheckoutForm(),
    val lines: List<CartLine> = emptyList(),
    val addresses: List<Address> = emptyList(),
    val breakdown: PriceBreakdown = PriceBreakdown.Empty,
    val restaurant: Restaurant? = null,
) {
    val selectedAddress: Address? get() = addresses.firstOrNull { it.id == form.selectedAddressId } ?: addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()
}

sealed interface CheckoutEvent {
    data class OrderPlaced(val orderId: String) : CheckoutEvent
    data object GoToPayment : CheckoutEvent
}

class CheckoutViewModel(private val container: AppContainer) : ViewModel() {
    private val form = MutableStateFlow(CheckoutForm())
    private val _events = Channel<CheckoutEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private data class Inputs(val lines: List<CartLine>, val coupon: Coupon?, val addresses: List<Address>, val restaurant: Restaurant)

    val state: StateFlow<CheckoutUiState> = combine(
        combine(container.cartRepository.lines, container.cartRepository.appliedCoupon, container.addressRepository.addresses, container.menuRepository.restaurant, ::Inputs),
        form,
    ) { inputs, f ->
        CheckoutUiState(
            loaded = true,
            form = f,
            lines = inputs.lines,
            addresses = inputs.addresses,
            breakdown = PriceCalculator.calculate(inputs.lines, inputs.coupon, f.orderType, inputs.restaurant),
            restaurant = inputs.restaurant,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CheckoutUiState())

    fun setOrderType(type: OrderType) = form.update { it.copy(orderType = type, error = null) }
    fun selectAddress(id: Long) = form.update { it.copy(selectedAddressId = id, error = null) }
    fun toggleInstruction(i: Instruction) = form.update { f -> f.copy(instructions = if (i in f.instructions) f.instructions - i else f.instructions + i) }
    fun setOtherInstructions(text: String) = form.update { it.copy(otherInstructions = text.take(160), error = null) }
    fun setPayment(method: PaymentMethod) = form.update { it.copy(paymentMethod = method, error = null) }
    fun dismissError() = form.update { it.copy(error = null) }

    private fun validate(s: CheckoutUiState): String? {
        val restaurant = s.restaurant ?: return "Restaurant information unavailable"
        return CheckoutValidator.validate(s.lines, s.breakdown.subtotal, s.form.orderType, s.selectedAddress != null, restaurant)
    }

    fun placeOrder() {
        val s = state.value
        if (s.form.placing) return
        validate(s)?.let { error -> form.update { it.copy(error = error) }; return }
        val instructions = buildList {
            if (s.form.orderType == OrderType.DELIVERY) addAll(s.form.instructions.map { it.label })
            s.form.otherInstructions.trim().takeIf { it.isNotEmpty() }?.let { add(it) }
        }.joinToString(" • ")
        val draft = CheckoutDraft(s.lines, s.breakdown, s.form.orderType, s.selectedAddress, instructions, s.form.paymentMethod)

        if (draft.paymentMethod == PaymentMethod.COD) {
            form.update { it.copy(placing = true) }
            viewModelScope.launch {
                val order = container.orderRepository.placeOrder(draft, paid = false)
                container.cartRepository.clear()
                _events.send(CheckoutEvent.OrderPlaced(order.id))
            }
        } else {
            container.pendingCheckout = draft
            viewModelScope.launch { _events.send(CheckoutEvent.GoToPayment) }
        }
    }
}
