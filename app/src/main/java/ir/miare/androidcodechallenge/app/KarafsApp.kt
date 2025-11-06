package ir.miare.androidcodechallenge.app

import android.app.Application
import ir.miare.androidcodechallenge.core.di.component.AppComponent
import ir.miare.androidcodechallenge.core.di.component.AppComponentProvider
import ir.miare.androidcodechallenge.di.DaggerAppMergeComponent


class KarafsApp : Application(), AppComponentProvider {
    private lateinit var appComponent: AppComponent

    override fun get(): AppComponent = appComponent

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppMergeComponent.builder()
            .application(this)
            .context(this)
            .build()
    }
}