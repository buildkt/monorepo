package com.buildkt.fieldservice.composition.dependencies

import android.content.Context
import androidx.room.Room
import com.buildkt.fieldservice.data.local.ClientDao
import com.buildkt.fieldservice.data.local.FieldServiceDatabase
import com.buildkt.fieldservice.data.local.JobDao
import com.buildkt.fieldservice.data.local.ProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object LocalModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FieldServiceDatabase =
        Room.databaseBuilder(
            context,
            FieldServiceDatabase::class.java,
            "fieldservice_db"
        ).build()

    @Provides
    fun provideJobDao(database: FieldServiceDatabase): JobDao = database.jobDao()

    @Provides
    fun provideClientDao(database: FieldServiceDatabase): ClientDao = database.clientDao()

    @Provides
    fun provideProfileDao(database: FieldServiceDatabase): ProfileDao = database.profileDao()
}
