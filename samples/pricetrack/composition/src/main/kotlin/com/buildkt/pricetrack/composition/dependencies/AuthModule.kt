package com.buildkt.pricetrack.composition.dependencies

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.credentials.CredentialManager
import com.buildkt.activityprovider.ActivityProvider
import com.buildkt.googlesignin.CredentialManagerGoogleSignIn
import com.buildkt.googlesignin.GoogleSignIn
import com.buildkt.pricetrack.composition.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AuthModule {

    @Provides
    @Singleton
    fun provideBiometricManager(@ApplicationContext context: Context): BiometricManager =
        BiometricManager.from(context)

    @Provides
    @Singleton
    fun provideCredentialManager(@ApplicationContext context: Context): CredentialManager =
        CredentialManager.create(context)

    @Provides
    @Singleton
    fun provideGoogleSignIn(credentialManager: CredentialManager, activityProvider: ActivityProvider): GoogleSignIn =
        CredentialManagerGoogleSignIn(
            credentialManager = credentialManager,
            activityProvider = activityProvider,
            webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
        )
}
