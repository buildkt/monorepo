package com.buildkt.pricetrack.feature.editsupermarket

import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import com.buildkt.mvi.sideEffect

val validateSupermarketName =
    sideEffect<EditSupermarketUiState, EditSupermarketIntent> { state, _ ->
        val error = if (state.name.isBlank()) "Name is required." else null
        EditSupermarketIntent.NameValidationError(error)
    }

val validateSupermarketMapsLink =
    sideEffect<EditSupermarketUiState, EditSupermarketIntent> { state, _ ->
        val error = if (state.mapsLink.isBlank()) "Google Maps link is required." else null
        EditSupermarketIntent.MapsLinkValidationError(error)
    }

fun loadSupermarket(repository: SupermarketRepository) =
    sideEffect<EditSupermarketUiState, EditSupermarketIntent> { _, intent ->
        intent as EditSupermarketIntent.PaneLaunched
        val id = intent.supermarketId ?: return@sideEffect null
        val supermarket = repository.getById(id)
            ?: return@sideEffect EditSupermarketIntent.LoadSupermarketResult.Failure("Supermarket not found.")
        EditSupermarketIntent.LoadSupermarketResult.Success(
            name = supermarket.name,
            logoUri = supermarket.logoUri,
            mapsLink = supermarket.mapsLink,
        )
    }

fun saveSupermarket(repository: SupermarketRepository) =
    sideEffect<EditSupermarketUiState, EditSupermarketIntent> { state, _ ->
        if (!state.isFormValid) {
            return@sideEffect EditSupermarketIntent.SaveResult.Failure("Fix the form errors first.")
        }
        try {
            val supermarketId = state.editingSupermarketId
            val model = Supermarket(
                id = supermarketId.orEmpty(),
                name = state.name.trim(),
                logoUri = state.logoUri.trim(),
                mapsLink = state.mapsLink.trim(),
            )
            if (supermarketId == null) {
                repository.create(model)
            } else {
                repository.update(model)
            }
            EditSupermarketIntent.SaveResult.Success
        } catch (e: Exception) {
            EditSupermarketIntent.SaveResult.Failure(e.message.orEmpty())
        }
    }
