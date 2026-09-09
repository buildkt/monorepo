package com.buildkt.supermarket.feature.orders

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.supermarket.domain.repository.OrderRepository
import javax.inject.Inject

@MviSideEffects(uiState = OrdersUiState::class)
class OrdersSideEffects @Inject constructor(
    private val orderRepository: OrderRepository,
) : OrdersSideEffectMap {

    override val paneLaunched = loadOrders(orderRepository)
    override val refresh = loadOrders(orderRepository)
    override val backClicked = navigateToEvent(NavigationEvent.PopBack)

    override val orderClicked = null
    override val loadResultSuccess = null
    override val loadResultFailure = null
}
