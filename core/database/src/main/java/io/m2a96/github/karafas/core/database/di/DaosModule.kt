package io.m2a96.github.karafas.core.database.di

import com.squareup.anvil.annotations.ContributesTo
import dagger.Module
import dagger.Provides
import io.m2a96.github.karafas.core.database.KarafsDatabase
import io.m2a96.github.karafas.core.database.dao.FoodLogDao
import ir.miare.androidcodechallenge.core.di.scope.AppScope

@Module
@ContributesTo(AppScope::class)
object DaosModule {
    @Provides
    fun providesTopicsDao(
        database: KarafsDatabase,
    ): FoodLogDao = database.foodLogDao()
}