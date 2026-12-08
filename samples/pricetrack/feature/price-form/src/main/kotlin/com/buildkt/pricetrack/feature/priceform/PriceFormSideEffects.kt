package com.buildkt.pricetrack.feature.priceform

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import java.text.DateFormat
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = PriceFormUiState::class)
class PriceFormSideEffectsImpl @Inject constructor(
    private val supermarketRepository: SupermarketRepository,
    private val priceRepository: PriceRepository,
) : PriceFormSideEffectMap() {

    override val loadPriceForm = loadPriceForm(supermarketRepository, priceRepository)

    override val amountChanged = validatePriceAmount

    override val saveChanges = savePrice(priceRepository)

    override val deletePrice = deletePrice(priceRepository)
}

fun parseEurosToCents(input: String): Long? {
    val normalized = input.trim().replace(',', '.')
    val value = normalized.toBigDecimalOrNull() ?: return null
    if (value < java.math.BigDecimal.ZERO) return null
    return value.movePointRight(2).toLong()
}

val validatePriceAmount =
    sideEffect<PriceFormUiState, PriceFormIntent> { state, _ ->
        val error = when {
            state.amountInput.isBlank() -> AmountValidationErrorType.REQUIRED
            parseEurosToCents(state.amountInput) == null -> AmountValidationErrorType.INVALID_FORMAT
            else -> null
        }
        PriceFormIntent.AmountValidationError(error)
    }

fun loadPriceForm(
    supermarketRepository: SupermarketRepository,
    priceRepository: PriceRepository,
) = sideEffect<PriceFormUiState, PriceFormIntent> { state, intent ->
    intent as PriceFormIntent.LoadPriceForm
    try {
        val supermarkets = supermarketRepository.getAll()
        if (supermarkets.isEmpty()) {
            return@sideEffect PriceFormIntent.LoadPriceFormResult.Failure(
                error = AppError.Data.Local(AppError.Data.LocalType.UNKNOWN),
            )
        }
        val options = supermarkets.map { it.toOption() }
        val priceId = intent.priceId ?: return@sideEffect PriceFormIntent.LoadPriceFormResult.Success(
            supermarkets = options,
            selectedSupermarket = state.selectedSupermarket ?: options.first(),
            amountInput = "",
            recordedAtLabel = null,
            isEditMode = false,
        )
        val price = priceRepository.getById(priceId) ?: return@sideEffect PriceFormIntent.LoadPriceFormResult.Failure(
            error = AppError.Data.Local(AppError.Data.LocalType.UNKNOWN)
        )
        val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

        PriceFormIntent.LoadPriceFormResult.Success(
            supermarkets = options,
            selectedSupermarket = options.first { it.id == price.supermarketId },
            amountInput = formatEuros(price.amountCents).removePrefix("€"),
            recordedAtLabel = dateFormat.format(Date(price.recordedAtMillis)),
            isEditMode = true,
        )
    } catch (e: AppErrorException) {
        PriceFormIntent.LoadPriceFormResult.Failure(error = e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        PriceFormIntent.LoadPriceFormResult.Failure(error = AppError.Unknown(e))
    }
}

fun savePrice(priceRepository: PriceRepository) =
    sideEffect<PriceFormUiState, PriceFormIntent> { state, _ ->
        if (!state.isFormValid) {
            return@sideEffect PriceFormIntent.SaveChangesResult.FieldsValidationError
        }
        val cents = parseEurosToCents(state.amountInput)
            ?: return@sideEffect PriceFormIntent.SaveChangesResult.Failure(
                error = AppError.Data.Local(AppError.Data.LocalType.UNKNOWN)
            )
        val supermarketId = state.selectedSupermarket?.id
            ?: return@sideEffect PriceFormIntent.SaveChangesResult.Failure(
                error = AppError.Data.Local(AppError.Data.LocalType.UNKNOWN)
            )
        val productId = state.productId
        if (productId.isBlank()) {
            return@sideEffect PriceFormIntent.SaveChangesResult.Failure(
                error = AppError.Data.Local(AppError.Data.LocalType.UNKNOWN)
            )
        }
        val priceId = state.editingPriceId
        try {
            if (priceId == null) {
                priceRepository.create(
                    ProductPrice(
                        id = "",
                        productId = productId,
                        supermarketId = supermarketId,
                        amountCents = cents,
                        recordedAtMillis = System.currentTimeMillis(),
                    ),
                )
            } else {
                val existing = priceRepository.getById(priceId)
                    ?: return@sideEffect PriceFormIntent.SaveChangesResult.Failure(
                        error = AppError.Data.Local(AppError.Data.LocalType.UNKNOWN)
                    )
                priceRepository.update(
                    existing.copy(
                        supermarketId = supermarketId,
                        amountCents = cents,
                        recordedAtMillis = System.currentTimeMillis(),
                    ),
                )
            }
            PriceFormIntent.SaveChangesResult.Success
        } catch (e: AppErrorException) {
            PriceFormIntent.SaveChangesResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            PriceFormIntent.SaveChangesResult.Failure(error = AppError.Unknown(e))
        }
    }

fun deletePrice(priceRepository: PriceRepository) =
    sideEffect<PriceFormUiState, PriceFormIntent> { state, _ ->
        val priceId = state.editingPriceId
            ?: return@sideEffect PriceFormIntent.DeletePriceResult.Failure(
                error = AppError.Data.Local(AppError.Data.LocalType.UNKNOWN)
            )
        try {
            priceRepository.delete(priceId)
            PriceFormIntent.DeletePriceResult.Success
        } catch (e: AppErrorException) {
            PriceFormIntent.DeletePriceResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            PriceFormIntent.DeletePriceResult.Failure(error = AppError.Unknown(e))
        }
    }

fun formatEuros(amountCents: Long): String = "€%.2f".format(amountCents / 100.0)
