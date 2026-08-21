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

    override val supermarketSelected = validatePriceSupermarket

    override val saveChanges = savePrice(priceRepository)

    override val deletePrice = deletePrice(priceRepository)

    override val saveChangesResultSuccess =
        sideEffect<PriceFormUiState, PriceFormIntent> { _, _ -> PriceFormIntent.NavigateBack }

    override val deletePriceResultSuccess =
        sideEffect<PriceFormUiState, PriceFormIntent> { _, _ -> PriceFormIntent.NavigateBack }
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
            state.amountInput.isBlank() -> "Enter a price."
            parseEurosToCents(state.amountInput) == null -> "Enter a valid amount (e.g. 3 or 3.50)."
            else -> null
        }
        PriceFormIntent.AmountValidationError(error)
    }

val validatePriceSupermarket =
    sideEffect<PriceFormUiState, PriceFormIntent> { state, _ ->
        val error = if (state.selectedSupermarketId.isNullOrBlank()) {
            "Select a supermarket."
        } else {
            null
        }
        PriceFormIntent.SupermarketValidationError(error)
    }

fun loadPriceForm(
    supermarketRepository: SupermarketRepository,
    priceRepository: PriceRepository,
) = sideEffect<PriceFormUiState, PriceFormIntent> { _, intent ->
    intent as PriceFormIntent.LoadPriceForm
    try {
        val supermarkets = supermarketRepository.getAll()
        if (supermarkets.isEmpty()) {
            return@sideEffect PriceFormIntent.LoadPriceFormResult.Failure(
                error = AppError.Unknown(Exception("Add a supermarket first before recording prices.")),
            )
        }
        val options = supermarkets.map { it.toOption() }
        val priceId = intent.priceId
        if (priceId == null) {
            return@sideEffect PriceFormIntent.LoadPriceFormResult.Success(
                supermarkets = options,
                selectedSupermarketId = options.firstOrNull()?.id,
                amountInput = "",
                recordedAtLabel = null,
                isEditMode = false,
            )
        }
        val price = priceRepository.getById(priceId)
            ?: return@sideEffect PriceFormIntent.LoadPriceFormResult.Failure(
                error = AppError.Unknown(Exception("Price not found."))
            )
        val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        PriceFormIntent.LoadPriceFormResult.Success(
            supermarkets = options,
            selectedSupermarketId = price.supermarketId,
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
                error = AppError.Unknown(Exception("Invalid price amount."))
            )
        val supermarketId = state.selectedSupermarketId
            ?: return@sideEffect PriceFormIntent.SaveChangesResult.Failure(
                error = AppError.Unknown(Exception("Select a supermarket."))
            )
        val productId = state.productId
        if (productId.isBlank()) {
            return@sideEffect PriceFormIntent.SaveChangesResult.Failure(
                error = AppError.Unknown(Exception("Missing product."))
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
                        error = AppError.Unknown(Exception("Price not found."))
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
                error = AppError.Unknown(Exception("Missing price to delete."))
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
