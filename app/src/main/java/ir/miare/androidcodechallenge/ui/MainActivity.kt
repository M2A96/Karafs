package ir.miare.androidcodechallenge.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import ir.miare.androidcodechallenge.core.design.theme.KarafsTheme
import ir.miare.androidcodechallenge.di.getMainScreenComponentFactory
import javax.inject.Inject

class MainActivity : ComponentActivity() {

    @Inject
    lateinit var viewModelProviderFactory: ViewModelProvider.Factory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applicationContext.getMainScreenComponentFactory()
            .create()
            .inject(this)
        enableEdgeToEdge()
        setContent {
            KarafsTheme {
                MiareAppScreen(viewModelProviderFactory)
            }
        }
    }
}
