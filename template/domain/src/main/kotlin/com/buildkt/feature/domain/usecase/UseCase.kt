package com.buildkt.feature.domain.usecase

import com.buildkt.feature.domain.Domain
import com.buildkt.feature.domain.repository.Repository

/**
 * Examples:
 * class CreateAccount(private val repository: AccountRepository) {
 *
 *     operator suspend fun invoke(
 *         firstName: String,
 *         lastName: String,
 *         email: String,
 *     )
 * }
 */
class UseCase(
    private val repository: Repository
) {

    suspend operator fun invoke(domain: Domain) {
        repository.crudAction(domain)
    }
}