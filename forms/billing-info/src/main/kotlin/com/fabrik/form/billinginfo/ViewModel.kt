package com.fabrik.form.billinginfo

import com.fabrik.mvi.ViewModel
import com.fabrik.mvi.Middleware
import com.fabrik.mvi.Reducer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BillingInfoViewModel @Inject constructor(
    reducer: Reducer<BillingInfoUiState, BillingInfoIntent>,
    @BillingInfoMiddleware middlewares: Set<@JvmSuppressWildcards Middleware<BillingInfoUiState, BillingInfoIntent, *>>
) : ViewModel<BillingInfoUiState, BillingInfoIntent>(
    initialUiState = BillingInfoUiState(),
    reducer = reducer,
    middlewares = middlewares
)