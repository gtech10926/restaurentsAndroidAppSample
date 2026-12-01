package com.gtech.samplefood.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.CheckoutDraft
import com.gtech.samplefood.domain.model.PaymentMethod
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class PaymentPhase { READY, PROCESSING, FAILED }

data class PaymentUiState(val draft: CheckoutDraft?, val phase: PaymentPhase = PaymentPhase.READY)

/**
 * Simulated payment. No gateway is contacted and no card / UPI details are collected or stored.
 */
class PaymentViewModel(private val container: AppContainer) : ViewModel() {
    private val _state = MutableStateFlow(PaymentUiState(container.pendingCheckout))
    val state: StateFlow<PaymentUiState> = _state
    private val _orderPlaced = Channel<String>(Channel.BUFFERED)
    val orderPlaced = _orderPlaced.receiveAsFlow()

    fun simulate(success: Boolean) {
        val draft = _state.value.draft ?: return
        if (_state.value.phase == PaymentPhase.PROCESSING) return
        _state.value = _state.value.copy(phase = PaymentPhase.PROCESSING)
        viewModelScope.launch {
            delay(PROCESSING_MS)
            if (success) place(draft, paid = true) else _state.value = _state.value.copy(phase = PaymentPhase.FAILED)
        }
    }

    fun retry() { _state.value = _state.value.copy(phase = PaymentPhase.READY) }

    fun payWithCashInstead() {
        val draft = _state.value.draft ?: return
        _state.value = _state.value.copy(phase = PaymentPhase.PROCESSING)
        viewModelScope.launch { place(draft.copy(paymentMethod = PaymentMethod.COD), paid = false) }
    }

    private suspend fun place(draft: CheckoutDraft, paid: Boolean) {
        val order = container.orderRepository.placeOrder(draft, paid)
        container.cartRepository.clear()
        container.pendingCheckout = null
        _orderPlaced.send(order.id)
    }

    private companion object {
        const val PROCESSING_MS = 2200L
    }
}
