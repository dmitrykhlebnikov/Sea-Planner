package no.uio.ifi.in2000.gruppe40.prosjekt

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.*
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.WeatherArrow
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.WeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.WeatherPoint
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.WeatherViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.loadMapStyle
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

  
@Composable
fun MapView(viewModel: WeatherViewModel) {
    val context = LocalContext.current
    //laster opp kart stil
    val mapStyle = loadMapStyle()
    // begrenset kart bare for Norge
    val bareNorge = LatLngBounds(
        LatLng(57.9, 4.0),  // Sørvest (Lindesnes)
        LatLng(71.3, 31.0)  // Nordøst (Kirkenes)
    )

    var mapProperties by remember { mutableStateOf(
        MapProperties(
            isMyLocationEnabled = false,
            // begrenser kartet til bare Norge
            latLngBoundsForCameraTarget = bareNorge,
            minZoomPreference = 7f,
            maxZoomPreference = 15f,
            mapStyleOptions = mapStyle
        )) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(60.405892, 5.273913), 12f)
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            mapProperties = mapProperties.copy(isMyLocationEnabled = true)
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mapProperties = mapProperties.copy(isMyLocationEnabled = true)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val weatherData = viewModel.weatherData // Get data from ViewModel

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GoogleMap(
            modifier = Modifier.weight(1f),
            properties = mapProperties,
            cameraPositionState = cameraPositionState
        ) {
            // Draw heatmaps for rain and wave height
            if (viewModel.selectedOption == "nedbør" || viewModel.selectedOption == "bølgehøyde") {
                weatherData.points.forEach { point ->
                    Circle(
                        center = point.latLng,
                        radius = 250.0,
                        fillColor = Color(0x550000FF),
                        strokeWidth = 0f
                    )
                }
            }

            // Draw arrows for wind and current
            if (viewModel.selectedOption == "vind" || viewModel.selectedOption == "strøm") {
                weatherData.arrows.forEach { arrow ->
                    Polyline(
                        points = arrow.path,
                        color = Color.Red,
                        width = 5f
                    )
                }
            }
        }
    }
}


fun generateRandomWeatherData(option: String): WeatherData {
    val points = mutableListOf<WeatherPoint>()
    val arrows = mutableListOf<WeatherArrow>()

    for (i in 1..10) {
        val latLng = LatLng(60.40 + Random.nextDouble(-0.05, 0.05), 5.27 + Random.nextDouble(-0.05, 0.05))

        if (option == "nedbør" || option == "bølgehøyde") {
            points.add(WeatherPoint(latLng, Random.nextDouble(5.0, 10.0)))
        }

        if (option == "vind" || option == "strøm") {
            val direction = Random.nextDouble(0.0, 360.0)
            val strength = Random.nextDouble(1.0, 10.0)
            val endLatLng = LatLng(
                latLng.latitude + 0.01 * cos(Math.toRadians(direction)),
                latLng.longitude + 0.01 * sin(Math.toRadians(direction))
            )
            arrows.add(WeatherArrow(listOf(latLng, endLatLng), strength))
        }
    }

    return WeatherData(points, arrows)
}






