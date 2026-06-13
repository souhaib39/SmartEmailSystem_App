package com.souhaib.smartmail.di

import android.app.Application
import com.souhaib.smartmail.domain.auth.GoogleAuthClient
import com.souhaib.smartmail.domain.repository.MailRepository 
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideGoogleAuthClient(
        app: Application,
        repository: MailRepository 
    ): GoogleAuthClient {
        return GoogleAuthClient(
            context = app,
            webClientClientId = "386118320490-0ge77ps5vjq8sdgrq6evuee8s2hi2mqi.apps.googleusercontent.com",
            repository = repository 
        )
    }
}
