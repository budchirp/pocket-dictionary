package dev.cankolay.pocketdictionary.android.data.di.module

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.cankolay.pocketdictionary.android.data.repository.local.DictionaryRepositoryImpl
import dev.cankolay.pocketdictionary.android.data.repository.network.DictionaryNetworkRepositoryImpl
import dev.cankolay.pocketdictionary.android.domain.repository.local.DictionaryRepository
import dev.cankolay.pocketdictionary.android.domain.repository.network.DictionaryNetworkRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindDictionaryRepository(
        implementation: DictionaryRepositoryImpl,
    ): DictionaryRepository

    @Binds
    abstract fun bindDictionaryNetworkRepository(
        implementation: DictionaryNetworkRepositoryImpl,
    ): DictionaryNetworkRepository
}
