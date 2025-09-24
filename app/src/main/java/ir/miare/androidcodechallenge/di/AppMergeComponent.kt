package ir.miare.androidcodechallenge.di

import android.content.Context
import com.squareup.anvil.annotations.MergeComponent
import dagger.BindsInstance
import dagger.Component
import ir.miare.androidcodechallenge.app.MiareApp
import ir.miare.androidcodechallenge.core.di.component.AppComponent
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import javax.inject.Singleton

@Singleton
@MergeComponent(AppScope::class)
interface AppMergeComponent : AppComponent {
    fun inject(app: MiareApp)

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun application(application: MiareApp): Builder

        @BindsInstance
        fun context(context: Context): Builder

        fun build(): AppMergeComponent
    }
}