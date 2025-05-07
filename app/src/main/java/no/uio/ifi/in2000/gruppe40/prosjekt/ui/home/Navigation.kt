package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme

import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.gruppe40.prosjekt.R
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.home.HomeScreen
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.home.HomeScreenViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.NotificationScreen2
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherScreen
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigator(homeScreenViewModel: HomeScreenViewModel) {
    val navController = rememberNavController()
    val weatherviewModel: WeatherViewModel = viewModel()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { HomeScreen(weatherviewModel, homeScreenViewModel) }
            composable("notifications") {NotificationScreen2()}
            composable("weather") { WeatherScreen(weatherviewModel) }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (!isLandscape) {
        NavigationBar {

            NavigationBarItem(
                label = { Text("Vær") },
                selected = false,
                onClick = { navController.navigate("weather") {
                    //sikrer at skjermen ikke starter på nytt
                    launchSingleTop = true
                    restoreState = true
                } },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.day_partial_cloud),
                        contentDescription = "Weather",
                        modifier = Modifier.size(24.dp)
                    )
                }
            )

            NavigationBarItem(
                label = { Text("Home") },
                selected = false,
                onClick = { navController.navigate("home") {
                    launchSingleTop = true
                    restoreState = true
                } },
                icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") }
            )

            NavigationBarItem(
                label = { Text("Varsler") },
                selected = false,
                onClick = { navController.navigate("notifications") },
                icon = { Icon(Icons.Outlined.Notifications, contentDescription = "Varsler") }
            )
        }
    }

}