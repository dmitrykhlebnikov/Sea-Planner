package no.uio.ifi.in2000.gruppe40.prosjekt

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.home.HomeScreenViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.AppNavigator
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.Gruppe_40_prosjektTheme

class MainActivity : ComponentActivity() {
    @SuppressLint("ViewModelConstructorInComposable")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Gruppe_40_prosjektTheme {
                val homeScreenViewModel = HomeScreenViewModel()
                AppNavigator(homeScreenViewModel)
            }
        }
    }
}



