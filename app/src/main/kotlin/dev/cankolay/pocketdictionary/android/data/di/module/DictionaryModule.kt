package dev.cankolay.pocketdictionary.android.data.di.module

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.cankolay.pocketdictionary.android.data.di.DictionaryDirectory
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DictionaryModule {
    @Provides
    @Singleton
    @DictionaryDirectory
    fun provideDictionaryDirectory(
        @ApplicationContext context: Context,
    ): File = File(context.filesDir, "dictionary")
}
