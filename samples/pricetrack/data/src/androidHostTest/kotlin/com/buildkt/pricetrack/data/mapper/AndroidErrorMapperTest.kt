package com.buildkt.pricetrack.data.mapper

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteFullException
import com.buildkt.pricetrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AndroidErrorMapperTest {

    @Test
    fun `maps SQLiteFullException to Local DISK_FULL`() {
        val error = SQLiteFullException("Disk full").toAppError()
        assertTrue(error is AppError.Data.Local)
        assertEquals(AppError.Data.LocalType.DISK_FULL, error.type)
    }

    @Test
    fun `maps SQLiteConstraintException to Local CONSTRAINT_VIOLATION`() {
        val error = SQLiteConstraintException("Unique constraint").toAppError()
        assertTrue(error is AppError.Data.Local)
        assertEquals(AppError.Data.LocalType.CONSTRAINT_VIOLATION, error.type)
    }
}
