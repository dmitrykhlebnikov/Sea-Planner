package no.uio.ifi.in2000.gruppe40.prosjekt

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.NotificationDetailDialog
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.WeatherArrow
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.WeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.WeatherPoint
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.WeatherViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.parseRiskMatrixColor
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MapView(viewModel: WeatherViewModel) {
    val context = LocalContext.current
    var mapProperties by remember { mutableStateOf(MapProperties(isMyLocationEnabled = false)) }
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
    val weatherData = viewModel.weatherData // Get data from ViewModel
    val alertPolygons = viewModel.alertPolygons
    val selectedAlerts = viewModel.selectedAlerts
    var selectedAlert by remember { mutableStateOf<Feature?>(null) }
    var showOverlappingAlertsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mapProperties = mapProperties.copy(isMyLocationEnabled = true)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        try {
            val result = RetrofitClient.api.getMetalerts()
            viewModel.setAlertPolygonsFromFeatures(result.features) { feature ->
                viewModel.addSelectedAlert(feature)
            }
        } catch (e: Exception) {
            Log.e("MapView", "Feil ved henting av farevarsler: ${e.message}")
        }
    }

    data class BoundingBox(val left: Double, val right: Double, val top: Double, val bottom: Double)

    fun List<LatLng>.boundingBox(): BoundingBox {
        val lats = this.map { it.latitude }
        val lngs = this.map { it.longitude }
        return BoundingBox(
            left = lngs.minOrNull() ?: 0.0,
            right = lngs.maxOrNull() ?: 0.0,
            top = lats.maxOrNull() ?: 0.0,
            bottom = lats.minOrNull() ?: 0.0
        )
    }

    fun boundingBoxesOverlap(coordsA: List<LatLng>, coordsB: List<LatLng>): Boolean {
        val boxA = coordsA.boundingBox()
        val boxB = coordsB.boundingBox()

        return boxA.left < boxB.right &&
                boxA.right > boxB.left &&
                boxA.top > boxB.bottom &&
                boxA.bottom < boxB.top
    }

    fun isOverlap(coordsA: List<LatLng>, coordsB: List<LatLng>): Boolean {
        val boxA = coordsA.boundingBox()
        val boxB = coordsB.boundingBox()

        return boxA.left < boxB.right &&
                boxA.right > boxB.left &&
                boxA.top > boxB.bottom &&
                boxA.bottom < boxB.top
    }

    // Funksjon for å finne overlappende varsler basert på geografisk plassering
    fun findOverlappingAlerts(alertPolygons: List<AlertPolygon>): List<Feature> {
        val overlapping = mutableListOf<Feature>()
        for (i in alertPolygons.indices) {
            for (j in i + 1 until alertPolygons.size) {
                val alertA = alertPolygons[i]
                val alertB = alertPolygons[j]
                // Her antar vi at vi ser på enkle koordinater for overlapp - juster logikken etter behov
                if (isOverlap(alertA.coordinates, alertB.coordinates)) {
                    if (alertA.feature !in overlapping) overlapping.add(alertA.feature)
                    if (alertB.feature !in overlapping) overlapping.add(alertB.feature)
                }
            }
        }
        return overlapping
    }

    LaunchedEffect(alertPolygons) {
        val overlappingAlerts = findOverlappingAlerts(alertPolygons)
        if (overlappingAlerts.size > 1) {
            showOverlappingAlertsDialog = true
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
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

            alertPolygons.forEach { alertPolygon ->
                val fillColor =
                    parseRiskMatrixColor(alertPolygon.feature.properties.riskMatrixColor)
                Polygon(
                    points = alertPolygon.coordinates,
                    fillColor = fillColor.copy(alpha = 0.4f),  // Halvtransparent farge
                    strokeColor = fillColor,
                    strokeWidth = 3f,
                    clickable = true,
                    onClick = {
                        val overlapping = alertPolygons.filter { other ->
                            other.feature != alertPolygon.feature &&
                                    isOverlap(alertPolygon.coordinates, other.coordinates)
                        }.map { it.feature }

                        if (overlapping.isNotEmpty()) {
                            // Vis kun overlapp-dialog, IKKE detaljdialog
                            viewModel.updateSelectedAlerts(overlapping + alertPolygon.feature)
                            selectedAlert = null // <- VIKTIG: reset denne
                            showOverlappingAlertsDialog = true
                        } else {
                            // Hvis ingen overlapp, vis kun detaljdialog
                            viewModel.updateSelectedAlerts(listOf(alertPolygon.feature))
                            selectedAlert = alertPolygon.feature
                            showOverlappingAlertsDialog = false
                        }
                    }
                )
            }

            if (showOverlappingAlertsDialog && selectedAlerts.size > 1) {
                OverlappingAlertList(
                    alerts = selectedAlerts,
                    onDismiss = {
                        showOverlappingAlertsDialog = false  // Lukk dialogen
                    },
                    onSelect = { alert ->
                        selectedAlert = alert
                    }
                )
            }

            if (selectedAlert != null) {
                NotificationDetailDialog(
                    feature = selectedAlert!!,
                    onDismiss = { selectedAlert = null }  // Hvis brukeren lukker dialogen
                )
            }
        }
    }
}

@Composable
fun OverlappingAlertList(alerts: List<Feature>, onDismiss: () -> Unit, onSelect: (Feature) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Flere overlappende varsler") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                alerts.forEach { alert ->
                    TextButton(onClick = { onSelect(alert) }) { // Oppdaterer selectedAlert ved klikk, men lukker ikke dialogen
                        Text("Varsel: ${alert.properties.title}")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Lukk")
            }
        }
    )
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






