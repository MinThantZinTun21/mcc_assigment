package uk.ncc.wellfitness.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uk.ncc.wellfitness.data.repository.ActivityRepositoryImpl
import uk.ncc.wellfitness.data.repository.AuthRepositoryImpl
import uk.ncc.wellfitness.domain.repository.ActivityRepository
import uk.ncc.wellfitness.domain.repository.AuthRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindActivityRepository(impl: ActivityRepositoryImpl): ActivityRepository
}
