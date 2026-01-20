package com.buildkt.feature.domain.repository

import com.buildkt.feature.domain.Domain

interface Repository {

    suspend fun crudAction(domain: Domain)
}