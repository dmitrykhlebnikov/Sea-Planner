package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.gruppe40.prosjekt.R
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.NotificationScreen2
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherScreen
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigator() {
    val navController = rememberNavController()
    val viewModel: WeatherViewModel = viewModel()


    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { HomeScreen(viewModel) }
            composable("notifications") { NotificationScreen() }
        ) {
            composable("home") { HomeScreen() }
            composable("notifications") { NotificationScreen2() }
            composable("weather") { WeatherScreen() }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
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
                    contentDescription = "Vær",
                    modifier = Modifier.size(24.dp)
                )
            }
        )

        NavigationBarItem(
            label = { Text("Hjem") },
            selected = false,
            onClick = { navController.navigate("home") {
                launchSingleTop = true
                restoreState = true
            } },
            icon = { Icon(Icons.Outlined.Home, contentDescription = "Hjem") }
        )

        NavigationBarItem(
            label = { Text("Varsler") },
            selected = false,
            onClick = { navController.navigate("notifications") },
            icon = { Icon(Icons.Outlined.Notifications, contentDescription = "Varsler") }
        )
    }
}