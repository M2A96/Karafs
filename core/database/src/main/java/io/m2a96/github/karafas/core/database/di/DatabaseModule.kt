package io.m2a96.github.karafas.core.database.di

import android.content.Context
import androidx.room.Room
import com.squareup.anvil.annotations.ContributesTo
import dagger.Module
import dagger.Provides
import io.m2a96.github.karafas.core.database.KarafsDatabase
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import javax.inject.Singleton

@Module
@ContributesTo(AppScope::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun providesNiaDatabase(
     context: Context,
    ): KarafsDatabase = Room.databaseBuilder(
        context,
        KarafsDatabase::class.java,
        "karafas-database",
    ).build()
}