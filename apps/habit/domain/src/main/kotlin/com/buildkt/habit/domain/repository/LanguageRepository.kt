package com.buildkt.habit.domain.repository

import com.buildkt.habit.domain.Language
import kotlinx.coroutines.flow.Flow

interface LanguageRepository {
    
    val language: Flow<Language>

    suspend fun setLanguage(language: Language)
}
