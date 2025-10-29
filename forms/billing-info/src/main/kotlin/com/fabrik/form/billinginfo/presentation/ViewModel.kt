package com.fabrik.form.billinginfo.presentation

import com.fabrik.mvi.ViewModel
import com.fabrik.mvi.Reducer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BillingInfoViewModel @Inject constructor(
    reducer: Reducer<BillingInfoUiState, BillingInfoIntent>,
) : ViewModel<BillingInfoUiState, BillingInfoIntent>(
    initialState = BillingInfoUiState(),
    reducer = reducer,
)