package com.buildkt.pricetrack.feature.supermarketform

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = SupermarketFormUiState::class)
class SupermarketFormSideEffectsImpl @Inject constructor(private val repository: SupermarketRepository,) :
    SupermarketFormSideEffectMap() {

    override val mapsLinkChanged = validateSupermarketMapsLink
    override val nameChanged = validateSupermarketName

    override val loadSupermarket = loadSupermarket(repository)
    override val saveChanges = saveSupermarket(repository)
}

val validateSupermarketName =
    sideEffect<SupermarketFormUiState, SupermarketFormIntent> { state, _ ->
        val error = if (state.name.isBlank()) NameValidationErrorType.REQUIRED else null
        SupermarketFormIntent.NameValidationError(error)
    }

val validateSupermarketMapsLink =
    sideEffect<SupermarketFormUiState, SupermarketFormIntent> { state, _ ->
        val error = if (state.mapsLink.isBlank()) MapsLinkValidationErrorType.REQUIRED else null
        SupermarketFormIntent.MapsLinkValidationError(error)
    }

fun loadSupermarket(repository: SupermarketRepository) =
    sideEffect<SupermarketFormUiState, SupermarketFormIntent> { _, intent ->
        intent as SupermarketFormIntent.LoadSupermarket
        val id = intent.supermarketId ?: return@sideEffect null
        try {
            val supermarket = repository.getById(id)
                ?: return@sideEffect SupermarketFormIntent.LoadSupermarketResult.Failure(
                    AppError.Data.Local(AppError.Data.LocalType.UNKNOWN)
                )
            SupermarketFormIntent.LoadSupermarketResult.Success(
                name = supermarket.name,
                logoUri = supermarket.logoUri,
                mapsLink = supermarket.mapsLink,
            )
        } catch (e: AppErrorException) {
            SupermarketFormIntent.LoadSupermarketResult.Failure(e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            SupermarketFormIntent.LoadSupermarketResult.Failure(AppError.Unknown(e))
        }
    }

fun saveSupermarket(repository: SupermarketRepository) =
    sideEffect<SupermarketFormUiState, SupermarketFormIntent> { state, _ ->
        if (!state.isFormValid) {
            return@sideEffect SupermarketFormIntent.SaveChangesResult.FieldsValidationError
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
            SupermarketFormIntent.SaveChangesResult.Success
        } catch (e: AppErrorException) {
            SupermarketFormIntent.SaveChangesResult.Failure(e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            SupermarketFormIntent.SaveChangesResult.Failure(AppError.Unknown(e))
        }
    }
