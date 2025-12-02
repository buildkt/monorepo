package com.buildkt.app.data

import com.buildkt.material3.components.TopAppBar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TopAppBarRepository @Inject constructor() {

    private val appTopAppBars = mutableMapOf<String, MutableStateFlow<TopAppBar>>()

    private val defaultTopAppBar: TopAppBar = TopAppBar.Default

    fun update(appId: String, topAppBar: TopAppBar) {
        val flow = schemeFlow(appId)
        flow.value = topAppBar
    }

    fun topAppBar(appId: String) : Flow<TopAppBar> = schemeFlow(appId)

    private fun schemeFlow(appId: String): MutableStateFlow<TopAppBar> =
        appTopAppBars.getOrPut(key = appId) { MutableStateFlow(value = defaultTopAppBar) }
}
