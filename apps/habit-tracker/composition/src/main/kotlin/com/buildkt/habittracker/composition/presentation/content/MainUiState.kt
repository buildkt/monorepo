package com.buildkt.habittracker.composition.presentation.content

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MainUiState(
    val isAuthenticated: Boolean? = null,
    val showBottomBar: Boolean = false,
    val selectedTab: String = "habits"
) : Parcelable
