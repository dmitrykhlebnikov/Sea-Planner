package no.uio.ifi.in2000.gruppe40.prosjekt.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition
import no.uio.ifi.in2000.gruppe40.prosjekt.R
import no.uio.ifi.in2000.gruppe40.prosjekt.data.map.InteractableMarkers
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherArrow
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherPoint
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.loadMapStyle
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import androidx.compose.runtime.getValue

import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.OverlappingAlertList
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.boat.ShowBoats
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.Feature
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.findOverlappingAlerts
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.isOverlap
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.boat.BoatViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.NotificationDetailDialog
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.parseRiskMatrixColor



fun bitmapDescriptorFromVector(context: Context, @DrawableRes vectorResId: Int): BitmapDescriptor {
    val vectorDrawable = ContextCompat.getDrawable(context, vectorResId)!!
    val width = 50
    val height = 50

    vectorDrawable.setBounds(0, 0, width, height)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    vectorDrawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}


@Composable
fun MapView(viewModel: WeatherViewModel = viewModel() ) {

    val alertPolygons = viewModel.alertPolygons
    val selectedAlerts = viewModel.selectedAlerts
    var selectedAlert by remember { mutableStateOf<Feature?>(null) }
    var showOverlappingAlertsDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val boatViewModel: BoatViewModel = viewModel()


    // Boats:
    val allBoats        by boatViewModel.allBoats.collectAsState()
    val fishingBoats    by boatViewModel.fishingBoats.collectAsState()
    val towingBoats     by boatViewModel.towingBoats.collectAsState()
    val sailingBoats    by boatViewModel.sailingBoats.collectAsState()
    val enforcementBoats by boatViewModel.enforcementBoats.collectAsState()
    val commercialBoats by boatViewModel.commercialBoats.collectAsState()
    val medicalBoats    by boatViewModel.medicalBoats.collectAsState()
    val divingBoats     by boatViewModel.divingBoats.collectAsState()



    val initialZoomPosition by viewModel.initialZoomPosition.collectAsState()

    //load the MapStyle
    val mapStyle = loadMapStyle()

    //User on the map:
    val userLoc = remember {LocationServices.getFusedLocationProviderClient(context)}

    // Toggle-Button for the markers
    var markerMode by remember { mutableStateOf(false) }
    val markers by viewModel.the_markers.collectAsState()
    var selectedMarker by remember { mutableStateOf<InteractableMarkers?>(null) }

    val keyController = LocalSoftwareKeyboardController.current

    var mapProperties by remember { mutableStateOf(
        MapProperties(
            isMyLocationEnabled = false,
            // limits the map to show only Norway
            latLngBoundsForCameraTarget = viewModel.justNorway,
            minZoomPreference = 6f,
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

    LaunchedEffect(Unit, alertPolygons) {
        viewModel.fetchMetalerts()

        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mapProperties = mapProperties.copy(isMyLocationEnabled = true)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        val overlappingAlerts = findOverlappingAlerts(alertPolygons)
        if (overlappingAlerts.size > 1) {
            showOverlappingAlertsDialog = true
        }
    }

    //Searchbar result will move the map to the desired area
    LaunchedEffect(initialZoomPosition) {
        initialZoomPosition?.let {
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(it, 12f),
                durationMs = 1000
            )
        }
    }

    var menuExpanded     by remember { mutableStateOf(false) }
    var showAll          by remember { mutableStateOf(false) }
    var showFishing      by remember { mutableStateOf(false) }
    var showTowing       by remember { mutableStateOf(false) }
    var showSailing      by remember { mutableStateOf(false) }
    var showEnforcement  by remember { mutableStateOf(false) }
    var showCommercial   by remember { mutableStateOf(false) }
    var showMedical      by remember { mutableStateOf(false) }
    var showDiving       by remember { mutableStateOf(false) }

    val boatsToShow = when {
        showAll         -> allBoats
        showFishing     -> fishingBoats
        showTowing      -> towingBoats
        showSailing     -> sailingBoats
        showEnforcement -> enforcementBoats
        showCommercial  -> commercialBoats
        showMedical     -> medicalBoats
        showDiving      -> divingBoats
        else            -> emptyList()
    }



    val weatherData = viewModel.weatherData // Get data from ViewModel

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {

            GoogleMap(
                properties = mapProperties,
                cameraPositionState = cameraPositionState,
                //removes the default Google Maps button to recenter the map to the user
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = false
                ),
                onMapClick = {
                    latLng ->
                    keyController?.hide()
                    if (markerMode) {

                        val newMarker = InteractableMarkers(
                            id = 0,
                            position = latLng,
                            name = "Marker_${markers.size + 1}"
                        )
                        viewModel.addMarker(newMarker)

                    }
                }
            ) {
                markers.forEach { marker ->
                    Marker(
                        title = marker.name,
                        state = MarkerState(position = marker.position),
                        onClick = {
                            if (!markerMode) {
                                selectedMarker = marker
                                viewModel.fetchWeatherByLocation(
                                    marker.position.latitude,
                                    marker.position.longitude
                                )
                            }
                            true
                        }
                    )
                }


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
                            clickable = !markerMode,
                            onClick = {
                                val overlapping = alertPolygons.filter { other ->
                                    other.feature != alertPolygon.feature &&
                                            isOverlap(alertPolygon.coordinates, other.coordinates)
                                }.map { it.feature }

                                if (overlapping.isNotEmpty()) {
                                    viewModel.updateSelectedAlerts(overlapping + alertPolygon.feature)
                                    selectedAlert = null
                                    showOverlappingAlertsDialog = true
                                } else {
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
                            viewModel.updateSelectedAlerts(emptyList())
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

                ShowBoats(context = context, boats = boatsToShow)
            }

            // --- Shows boats + Dropdown ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 130.dp),
                contentAlignment = Alignment.TopEnd
            ) {

                Column {
                    //Button that recenters the map to the user
                    findUser(
                        onClick = {
                            userLoc.lastLocation.addOnSuccessListener { position ->
                                if(position != null) {
                                    val userLatLng = LatLng(position.latitude, position.longitude)
                                    cameraPositionState.move(
                                        CameraUpdateFactory.newLatLng(userLatLng))
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Button(
                        onClick = { menuExpanded = !menuExpanded },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2))
                    ) {

                        Image(
                            painter = painterResource(R.drawable.sailing_boat),
                            contentDescription = "Show boat",
                            modifier = Modifier.size(50.dp)
                        )
                    }

                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier
                        .width(300.dp)
                        .background(Color.White, RoundedCornerShape(8.dp))
                ) {
                    @Composable
                    fun FilterRow(
                        label: String,
                        imageResId: Int,
                        checked: Boolean,
                        onToggle: (Boolean) -> Unit

                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = checked, onCheckedChange = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(label)
                                    Image(
                                        painter = painterResource(id =imageResId),
                                        contentDescription = null,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            },
                            onClick = { onToggle(!checked) }
                        )
                    }

                    FilterRow("Vis alle båter", imageResId = R.drawable.towingboaticon, showAll) {
                        showAll = it
                        if (it) {
                            showFishing = false; showTowing = false
                            showSailing = false; showEnforcement = false
                            showCommercial = false; showMedical = false
                            showDiving = false
                        }
                    }

                    Divider()
                    FilterRow("Fiskebåter", imageResId = R.drawable.fishboat, showFishing) {
                        showFishing = it; if (it) showAll = false
                    }

                    FilterRow("Slepebåter", imageResId = R.drawable.purpleboat, showTowing) {
                        showTowing = it; if (it) showAll = false
                    }
                    FilterRow("Seilbåter", imageResId = R.drawable.orangeboat, showSailing) {
                        showSailing = it; if (it) showAll = false
                    }
                    FilterRow("Patrulje/militære", imageResId = R.drawable.greenboat, showEnforcement) {
                        showEnforcement = it; if (it) showAll = false
                    }
                    FilterRow("Kommersielle", imageResId = R.drawable.whiteboat, showCommercial) {
                        showCommercial = it; if (it) showAll = false
                    }
                    FilterRow("Medisinske", imageResId = R.drawable.redboat, showMedical) {
                        showMedical = it; if (it) showAll = false
                    }
                    FilterRow("Dykkebåter", imageResId = R.drawable.blackboat, showDiving) {
                        showDiving = it; if (it) showAll = false
                    }
                }

            }

            // The buttons for Markers and removing them
            Box(modifier = Modifier
                .fillMaxWidth()
                .padding(top = 130.dp),
                contentAlignment = Alignment.TopStart) {

            Column {
                //Toggle markers
            ToggleButtonForMarker(
                isActive = markerMode,
                onToggle = {
                    markerMode = !markerMode
                    selectedMarker = null
                },
                modifier = Modifier
            )
                Spacer(modifier = Modifier.height(5.dp))
                //Button to remove all Markers
                if (markers.isEmpty()) {
                    Button(
                        onClick = {

                        },
                        modifier = Modifier
                    ) {
                        Image(
                            painter = painterResource(R.drawable.bin),
                            contentDescription = "Kan ikke fjerne noen markers",
                            modifier = Modifier.size(50.dp)
                        )
                    }
                }
                else {
                    Button(
                        onClick = {
                            viewModel.removeAllMarkers()
                        },
                        modifier = Modifier
                    ) {
                        Image(
                            painter = painterResource(R.drawable.bin2),
                            contentDescription = "Fjerner alle markers",
                            modifier = Modifier.size(50.dp)
                        )
                    }
                }
                }
                }


            //selecting an existing marker; grants user option to inspect a marker,
            // renaming it, or deleting it
            selectedMarker?.let {
                thisMarker ->
                if (!markerMode) {
                    var newName by remember { mutableStateOf(thisMarker.name) }
                    Card (
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ){
                        Column (modifier = Modifier.padding(16.dp)){
                            Text("Valgt markør: ${thisMarker.name}")
                            Text("Lat: ${thisMarker.position.latitude}")
                            Text("Lng: ${thisMarker.position.longitude}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Rediger navn?")
                            OutlinedTextField(
                                value = newName,
                                onValueChange = {newName = it},
                                label = {Text("Navn")}
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row {
                                Button(onClick = {
                                    thisMarker.name = newName
                                    selectedMarker = null
                                }) {
                                    Text("Lagre")
                                }
                                Button(onClick = {
                                    viewModel.removeMarker(thisMarker)
                                    selectedMarker = null
                                }) {
                                    Image(
                                        painter = painterResource(R.drawable.bin2),
                                        contentDescription = "Fjern marker",
                                        modifier = Modifier.size(50.dp)
                                    )
                                }
                            }
                            Button(onClick = {selectedMarker = null}) {
                                Text("Lukk")
                            }

                        }
                    }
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

// toggle on/off function for the markers
@Composable
fun ToggleButtonForMarker(
    modifier: Modifier,
    onToggle: (Boolean) -> Unit,
    isActive: Boolean
) {
    var isAddMarkerMode by remember { mutableStateOf(false) }
    var selectedMarker by remember { mutableStateOf(false) }


    Button(
        onClick = {
            isAddMarkerMode = !isAddMarkerMode
            onToggle(isAddMarkerMode)
                  },
    ) {

        if (isAddMarkerMode) {
            Image(
                painter = painterResource(id = R.drawable.mapmarker),
                contentDescription = "Can add a marker",
                modifier = Modifier
                    .size(50.dp)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.mapmarkerred),
                contentDescription = "Can NOT add a marker",
                modifier = Modifier
                    .size(50.dp)
            )
        }
    }
}

@Composable
fun rememberMapProperties(): Pair<MapProperties, CameraPositionState> {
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

    LaunchedEffect(Unit) {
        // Request location permission if needed
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mapProperties = mapProperties.copy(isMyLocationEnabled = true)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    return Pair(mapProperties, cameraPositionState)
}
@Composable
fun findUser(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick
    ) {
        Image(
            painter = painterResource(R.drawable.location),
            contentDescription = "Finner bruker på kartet",
            modifier.size(50.dp)
        )
    }

}



