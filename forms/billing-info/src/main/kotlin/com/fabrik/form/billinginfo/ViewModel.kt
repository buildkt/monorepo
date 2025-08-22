package com.fabrik.form.billinginfo

import com.fabrik.mvi.ViewModel
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffectHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BillingInfoViewModel @Inject constructor(
    reducer: Reducer<BillingInfoUiState, BillingInfoIntent, BillingInfoSideEffect>,
    sideEffectHandler: SideEffectHandler<BillingInfoUiState, BillingInfoIntent, BillingInfoSideEffect>,
) : ViewModel<BillingInfoUiState, BillingInfoIntent, BillingInfoSideEffect>(
    initialState = BillingInfoUiState(),
    reducer = reducer,
    sideEffectHandler = sideEffectHandler
)