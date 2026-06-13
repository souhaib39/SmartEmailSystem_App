package com.souhaib.smartmail.di

import com.souhaib.smartmail.data.repository.MailRepositoryImpl
import com.souhaib.smartmail.domain.repository.MailRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMailRepository(
        mailRepositoryImpl: MailRepositoryImpl
    ): MailRepository
}
