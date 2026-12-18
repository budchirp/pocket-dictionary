package dev.cankolay.pocketdictionary.android.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.cankolay.pocketdictionary.android.data.repository.DictionaryRepositoryImpl
import dev.cankolay.pocketdictionary.android.domain.repository.DictionaryRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindDictionaryRepository(
        implementation: DictionaryRepositoryImpl,
    ): DictionaryRepository
}
