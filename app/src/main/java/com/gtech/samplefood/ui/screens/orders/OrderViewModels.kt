package com.gtech.samplefood.ui.screens.orders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.ui.components.countLabel
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.usecase.ReorderResult
import com.gtech.samplefood.domain.usecase.ReorderUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface OrderLoad {
    data object Loading : OrderLoad
    data object NotFound : OrderLoad
    data class Loaded(val order: Order) : OrderLoad
}

/** Used by the confirmation and tracking screens. */
class OrderDetailViewModel(container: AppContainer, savedState: SavedStateHandle) : ViewModel() {
    private val orders = container.orderRepository
    private val reorderUseCase = ReorderUseCase(container.menuRepository, container.cartRepository)
    private val menu = container.menuRepository
    val orderId: String = savedState.get<String>("orderId").orEmpty()

    val state: StateFlow<OrderLoad> = orders.order(orderId)
        .map { if (it == null) OrderLoad.NotFound else OrderLoad.Loaded(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrderLoad.Loading)

    fun imageFor(foodId: String): Int? = menu.food(foodId)?.imageRes

    fun advance() { viewModelScope.launch { orders.advance(orderId) } }
    fun cancel() { viewModelScope.launch { orders.cancel(orderId) } }
    fun reorder(onDone: (ReorderResult) -> Unit) {
        val order = (state.value as? OrderLoad.Loaded)?.order ?: return
        viewModelScope.launch { onDone(reorderUseCase(order)) }
    }
}

enum class OrdersTab(val label: String) { CURRENT("Current"), COMPLETED("Completed"), CANCELLED("Cancelled") }

data class OrdersUiState(val loaded: Boolean = false, val byTab: Map<OrdersTab, List<Order>> = emptyMap())

class OrdersViewModel(container: AppContainer) : ViewModel() {
    private val reorderUseCase = ReorderUseCase(container.menuRepository, container.cartRepository)
    private val menu = container.menuRepository

    val state: StateFlow<OrdersUiState> = container.orderRepository.orders.map { all ->
        OrdersUiState(
            loaded = true,
            byTab = mapOf(
                OrdersTab.CURRENT to all.filter { it.isActive },
                OrdersTab.COMPLETED to all.filter { it.isCompleted },
                OrdersTab.CANCELLED to all.filter { it.isCancelled },
            ),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrdersUiState())

    fun imageFor(foodId: String): Int? = menu.food(foodId)?.imageRes

    fun reorder(order: Order, onDone: (ReorderResult) -> Unit) {
        viewModelScope.launch { onDone(reorderUseCase(order)) }
    }
}

fun ReorderResult.message(): String = when {
    added == 0 -> "These items are currently unavailable"
    unavailable.isEmpty() -> "${countLabel(added, "item")} added to your cart"
    else -> "${countLabel(added, "item")} added. Unavailable: ${unavailable.joinToString()}"
}
