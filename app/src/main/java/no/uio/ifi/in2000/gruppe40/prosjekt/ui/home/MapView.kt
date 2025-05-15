package no.uio.ifi.in2000.gruppe40.prosjekt.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.gruppe40.prosjekt.R
import no.uio.ifi.in2000.gruppe40.prosjekt.data.marker.InteractableMarkers
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.Feature
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Current
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Waves
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Wind
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherArrow
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherPoint
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.boat.BoatViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.boat.ShowBoats
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.NotificationDetailDialog
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.OverlappingAlertList
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.findOverlappingAlerts
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification.isOverlap
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.loadMapStyle
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.parseRiskMatrixColor
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherViewModel
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random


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
fun MapView(viewModel: WeatherViewModel = viewModel(), homeScreenViewModel: HomeScreenViewModel) {

    val alertPolygons = viewModel.alertPolygons
    val selectedAlerts = viewModel.selectedAlerts
    var selectedAlert by remember { mutableStateOf<Feature?>(null) }
    var showOverlappingAlertsDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val boatViewModel: BoatViewModel = viewModel()
    val gribRepository by homeScreenViewModel.gribRepositoryState.collectAsState()
    var osloGribObjectList = gribRepository.osloList
    var westNorGribObjectList = gribRepository.westNorList
    val searchMode by homeScreenViewModel.searchMode.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var boatMenuExpanded by  remember { mutableStateOf(false) }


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

    //fetches the boats
    LaunchedEffect(Unit) {
        boatViewModel.fetchBoats()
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


    var menuExpanded     by rememberSaveable { mutableStateOf(false) }
    var showAll          by rememberSaveable { mutableStateOf(false) }
    var showFishing      by rememberSaveable { mutableStateOf(false) }
    var showTowing       by rememberSaveable { mutableStateOf(false) }
    var showSailing      by rememberSaveable { mutableStateOf(false) }
    var showEnforcement  by rememberSaveable { mutableStateOf(false) }
    var showCommercial   by rememberSaveable { mutableStateOf(false) }
    var showMedical      by rememberSaveable { mutableStateOf(false) }
    var showDiving       by rememberSaveable { mutableStateOf(false) }


    val boatsToShow = when {
        showAll -> allBoats
        else -> buildList {
            if(showFishing) addAll(fishingBoats)
            if(showTowing) addAll(towingBoats)
            if(showSailing) addAll(sailingBoats)
            if(showEnforcement) addAll(enforcementBoats)
            if(showCommercial) addAll(commercialBoats)
            if(showMedical) addAll(medicalBoats)
            if(showDiving) addAll(divingBoats)
        }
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
                //removes the default Google Maps buttons 1: recenter, 2: zoom buttons
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = false,
                    zoomControlsEnabled = false
                ),
                onMapClick = { latLng ->
                    keyController?.hide()
                    selectedMarker = null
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

                val todayDateAndTime: Calendar = Calendar.getInstance()
                var coordinateStep = 0.30

                val higherGribValue = homeScreenViewModel.upperValue.value

                val osloWind = osloGribObjectList.getOrNull(1) as? Wind
                val westNorWind = westNorGribObjectList.getOrNull(1) as? Wind


                // Draw heatmaps for rain and wave height
                if (viewModel.selectedOption == "nedbør" && osloWind != null && westNorWind != null) {
                    homeScreenViewModel.maxSliderValue.value = 2f

                    var lat = 58.9

                    while (lat <= 60.0) {
                        var lon = 9.8
                        while (lon <= 11.2) {
                            val precipation =
                                osloWind.getTotalPrecipitation(todayDateAndTime, "TGL", lat, lon)
                            if (precipation > 0 && precipation < 100) {
                                PrecipationHeatMap(osloWind, todayDateAndTime, lat, lon)
                                if (precipation > higherGribValue) {
                                    DangerZone(lat, lon)
                                }
                            }
                            lon += coordinateStep
                        }
                        lat += coordinateStep
                    }

                    lat = 57.9
                    while (lat <= 63.0) {
                        var lon = 4.45
                        while (lon <= 7.0) {
                            val precipation =
                                westNorWind.getTotalPrecipitation(todayDateAndTime, "TGL", lat, lon)
                            if (precipation > 0 && precipation < 100) {
                                PrecipationHeatMap(westNorWind, todayDateAndTime, lat, lon)
                                if (precipation > higherGribValue) {
                                    DangerZone(lat, lon)
                                }
                            }
                            lon += coordinateStep
                        }
                        lat += coordinateStep
                    }
                }

                if (viewModel.selectedOption == "bølgehøyde") {
                    var osloWaves = osloGribObjectList.get(2) as Waves
                    var westNorWaves = westNorGribObjectList.get(2) as Waves

                    homeScreenViewModel.maxSliderValue.value = 2f

                    var lat = 58.9

                    while (lat <= 60.0) {
                        var lon = 9.8
                        while (lon <= 11.2) {
                            val waves = osloWaves.getWaveHeight(todayDateAndTime, "TGL", lat, lon)
                            if (waves > 0 && waves < 100) {
                                WavesHeatMap(osloWaves, todayDateAndTime, lat, lon)
                                if (waves > higherGribValue) {
                                    DangerZone(lat, lon)
                                }
                            }
                            lon += coordinateStep
                        }
                        lat += coordinateStep
                    }

                    lat = 57.9
                    while (lat <= 63.0) {
                        var lon = 4.45
                        while (lon <= 7.0) {
                            val waves =
                                westNorWaves.getWaveHeight(todayDateAndTime, "TGL", lat, lon)
                            if (waves > 0 && waves < 100) {
                                WavesHeatMap(westNorWaves, todayDateAndTime, lat, lon)
                                if (waves > higherGribValue) {
                                    DangerZone(lat, lon)
                                }
                            }

                            lon += coordinateStep
                        }
                        lat += coordinateStep
                    }
                }


                // Draw arrows for wind and current
                if (viewModel.selectedOption == "vind") {
                    var osloWind = osloGribObjectList.get(1) as Wind
                    var westNorWind = westNorGribObjectList.get(1) as Wind
                    coordinateStep = 0.30
                    homeScreenViewModel.maxSliderValue.value = 60f

                    var lat = 58.9

                    while (lat <= 60.0) {
                        var lon = 9.8
                        while (lon <= 11.2) {
                            val wind = osloWind.getWindSpeed(todayDateAndTime, "TGL", lat, lon)
                            if (wind < higherGribValue) {
                                WindArrow(context, osloWind, todayDateAndTime, lat, lon)
                                if (wind > higherGribValue) {
                                    DangerZone(lat, lon)
                                }
                            }
                            lon += coordinateStep
                        }
                        lat += coordinateStep
                    }


                    lat = 57.9
                    while (lat <= 63.0) {
                        var lon = 4.45
                        while (lon <= 7.0) {
                            val wind = westNorWind.getWindSpeed(todayDateAndTime, "TGL", lat, lon)
                            if (wind > 0 && wind < 30) {
                                WindArrow(context, westNorWind, todayDateAndTime, lat, lon)
                                if (wind > higherGribValue) {
                                    DangerZone(lat, lon)
                                }
                            }
                            lon += coordinateStep
                        }
                        lat += coordinateStep
                    }
                }

                if (viewModel.selectedOption == "strøm") {
                    var osloCurrent = osloGribObjectList.get(0) as Current
                    var westNorCurrent = westNorGribObjectList.get(0) as Current

                    homeScreenViewModel.maxSliderValue.value = 2f

                    var lat = 58.9
                    coordinateStep = 0.30


                    while (lat <= 60.0) {
                        var lon = 9.8
                        while (lon <= 11.2) {
                            val speed =
                                osloCurrent.getCurrentSpeed(todayDateAndTime, "DBSL", lat, lon)
                            if (speed > 0 && speed < 100) {
                                WaterArrow(context, osloCurrent, todayDateAndTime, lat, lon)
                                if (speed > higherGribValue) {
                                    DangerZone(lat, lon)
                                }
                            }
                            lon += coordinateStep
                        }
                        lat += coordinateStep
                    }

                    lat = 57.9
                    while (lat <= 63.0) {
                        var lon = 4.45
                        while (lon <= 7.0) {
                            val speed =
                                westNorCurrent.getCurrentSpeed(todayDateAndTime, "DBSL", lat, lon)
                            if (speed > -2 && speed < 15) {
                                WaterArrow(context, westNorCurrent, todayDateAndTime, lat, lon)
                                if (speed > higherGribValue) {
                                    DangerZone(lat, lon)
                                }
                            }
                            lon += coordinateStep
                        }
                        lat += coordinateStep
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

                ShowBoats(context = context, boats = boatsToShow, onToggle = markerMode)
            }
            //buttons below:

            if (!isLandscape) {
                // The buttons for searching + markers + removing markers
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    //.padding(top = 130.dp),
                    contentAlignment = Alignment.TopStart
                ) {

                    Column {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                        Button(onClick = {
                            homeScreenViewModel.toggleSearchMode()
                        }) {
                            if (searchMode) {
                                Image(
                                    painter = painterResource(R.drawable.searchicon2),
                                    contentDescription = "Search icon",
                                    modifier = Modifier.size(40.dp)
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.searchicon),
                                    contentDescription = "Search icon",
                                    modifier = Modifier.size(40.dp)
                                )
                            }

                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        //Toggle markers
                        ToggleButtonForMarker(
                            isActive = markerMode,
                            onToggle = {
                                markerMode = !markerMode
                                selectedMarker = null
                            },
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        //Spacer(modifier = Modifier.height(5.dp))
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
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.removeAllMarkers()
                                },
                                modifier = Modifier
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.bin2),
                                    contentDescription = "Fjerner alle markers",
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }
                }

                // --- info + Recenter + Shows boats + Dropdown ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    //.padding(top = 130.dp),
                    contentAlignment = Alignment.TopEnd
                ) {

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {

                        Box(
                            modifier = Modifier
                                //.fillMaxWidth()
                                .height(120.dp)
                        )
                        showHelp(modifier = Modifier.size(50.dp))
                        //Button that recenters the map to the user
                        findUser(modifier = Modifier.size(40.dp),
                            onClick = {
                                userLoc.lastLocation.addOnSuccessListener { position ->
                                    if (position != null) {
                                        val userLatLng =
                                            LatLng(position.latitude, position.longitude)
                                        cameraPositionState.move(
                                            CameraUpdateFactory.newLatLng(userLatLng)
                                        )
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Button(
                            onClick = { boatMenuExpanded = !boatMenuExpanded },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2)),
                        ) {

                            Image(
                                painter = painterResource(R.drawable.sailing_boat),
                                contentDescription = "Show boat",
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    // Custom made zoom buttons
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        customMadeZoomButtons(cameraPositionState)
                    }
                }
            } else {
                // The buttons for searching + markers + removing markers
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    //.padding(top = 130.dp),
                    contentAlignment = Alignment.TopStart
                ) {

                    Column {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        )
                        Button(onClick = {
                            homeScreenViewModel.toggleSearchMode()
                        }) {
                            if (searchMode) {
                                Image(
                                    painter = painterResource(R.drawable.searchicon2),
                                    contentDescription = "Search icon",
                                    modifier = Modifier.size(30.dp)
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.searchicon),
                                    contentDescription = "Search icon",
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                        }
                        Spacer(modifier = Modifier.height(5.dp))

                        //Toggle markers


                        ToggleButtonForMarker(
                            isActive = markerMode,
                            onToggle = {
                                markerMode = !markerMode
                                selectedMarker = null
                            },
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        //Spacer(modifier = Modifier.height(5.dp))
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
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.removeAllMarkers()
                                },
                                modifier = Modifier
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.bin2),
                                    contentDescription = "Fjerner alle markers",
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }

                // --- info + Recenter + Shows boats + Dropdown ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    //.padding(top = 130.dp),
                    contentAlignment = Alignment.TopEnd
                ) {

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {

                        Box(
                            modifier = Modifier
                                //.fillMaxWidth()
                                .height(100.dp)
                        )
                        showHelp(modifier = Modifier.size(40.dp))
                        //Button that recenters the map to the user
                        findUser(modifier = Modifier.size(30.dp),
                            onClick = {
                                userLoc.lastLocation.addOnSuccessListener { position ->
                                    if (position != null) {
                                        val userLatLng =
                                            LatLng(position.latitude, position.longitude)
                                        cameraPositionState.move(
                                            CameraUpdateFactory.newLatLng(userLatLng)
                                        )
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Button(
                            onClick = { boatMenuExpanded = !boatMenuExpanded },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2)),
                        ) {

                            Image(
                                painter = painterResource(R.drawable.sailing_boat),
                                contentDescription = "Show boat",
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }

            DropdownMenu(
                expanded = boatMenuExpanded,
                onDismissRequest = { boatMenuExpanded = false },
                modifier = Modifier
                    .width(300.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
            ) {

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



            //selecting an existing marker; grants user option to inspect a marker,
            // renaming it, or deleting it
            selectedMarker?.let { thisMarker ->
                if (!markerMode) {
                    var newName by remember { mutableStateOf(thisMarker.name) }
                    var offsetX by remember { mutableStateOf(0f) }
                    var offsetY by remember { mutableStateOf(0f) }
                    var showTextField by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .offset { (IntOffset(offsetX.roundToInt(), offsetY.roundToInt())) }
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        offsetX += dragAmount.x
                                        offsetY += dragAmount.y
                                    }
                                }
                                .padding(16.dp),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (showTextField) {
                                    OutlinedTextField(
                                        value = newName,
                                        onValueChange = { newName = it },
                                        label = { Text("Navn") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions.Default.copy(
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                thisMarker.name = newName
                                                keyController?.hide()
                                                showTextField = false
                                            }
                                        )
                                    )
                                } else {
                                    Text(text = "${thisMarker.name}",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            showTextField = true
                                        })
                                }


                                Divider()
                                Text("Lat: ${roundLatLng(thisMarker.position.latitude)}")
                                Text("Lng: ${roundLatLng(thisMarker.position.longitude)}")

                                Spacer(modifier = Modifier.height(8.dp))

                                Row {
                                    CopyValuesFromButton("${thisMarker.position.latitude}, ${thisMarker.position.longitude}")
                                    Button(onClick = {
                                        viewModel.removeMarker(thisMarker)
                                        selectedMarker = null
                                    }) {
                                        Image(
                                            painter = painterResource(R.drawable.bin2),
                                            contentDescription = "remove the marker",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Button(onClick = { selectedMarker = null }) {
                                        Image(
                                            painter = painterResource(R.drawable.close),
                                            contentDescription = "close the card",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }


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
    isActive: Boolean,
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
                modifier = modifier
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.mapmarkerred),
                contentDescription = "Can NOT add a marker",
                modifier = modifier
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
    modifier: Modifier
) {
    Button(
        onClick = onClick,
    ) {
        Image(
            painter = painterResource(R.drawable.location),
            contentDescription = "Finner bruker på kartet",
            modifier = modifier
        )
    }

}

@Composable
fun CopyValuesFromButton(text: String) {
    val clipboardManager = LocalClipboardManager.current

    Button(onClick = {
        clipboardManager.setText(AnnotatedString(text))
    }) {
        Image(
            painter = painterResource(R.drawable.copy),
            contentDescription = "copy the values",
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun customMadeZoomButtons(cameraPositionState: CameraPositionState) {
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .padding(16.dp)

    ) {
        Button(
            onClick = {
                coroutineScope.launch {
                    val currentZoom = cameraPositionState.position.zoom
                    cameraPositionState.animate(CameraUpdateFactory.zoomTo(currentZoom + 1))
                }

            }
        ) {
            Text("+")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                coroutineScope.launch {
                    val currentZoom = cameraPositionState.position.zoom
                    cameraPositionState.animate(CameraUpdateFactory.zoomTo(currentZoom -1))
                }
            }
        ) {
            Text("-")
        }
    }
}

@Composable
fun showHelp(
    modifier: Modifier
) {
    var showHelpDialog by remember { mutableStateOf(false) }
    val scroller = rememberScrollState()
    Button (
        onClick = {
            showHelpDialog = true
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.Unspecified
        )
    ) {
            Image(
                painter = painterResource(R.drawable.info),
                contentDescription = "Help",
                modifier = modifier
                    .size(60.dp)
                    .clickable {
                        showHelpDialog = true
                    }
            )


        if (showHelpDialog) {
            AlertDialog(
                onDismissRequest = {showHelpDialog = false},
                confirmButton = {
                    Button(
                        onClick = {showHelpDialog = false}
                    ) {
                        Text("Lukk")
                    }
                },
                text = {
                    Column(
                        Modifier.verticalScroll(scroller)
                    ) {
                        Row {
                            accessableImage(R.drawable.searchicon, "Searchbar")
                            Text("Activates the searchbar")
                        }
                        Divider()
                        Row {
                            accessableImage(R.drawable.mapmarkerred, "Markermode")
                            Text("toggle marker mode")
                        }
                        Divider()
                        Row {
                            accessableImage(R.drawable.bin, "bin")
                            Text("deletes the markers")
                        }
                        Divider()
                        Row {
                            accessableImage(R.drawable.location, "location")
                            Text("recenters the map to the user")
                        }
                        Divider()
                        Row {
                            accessableImage(R.drawable.sailing_boat, "boat")
                            Text("shows list of different boates")
                        }
                        Divider()
                    }

                }
            )
        }
    }
}

@Composable
fun FilterRow(
    label: String,
    imageResId: Int,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,

) {
    DropdownMenuItem(
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checked, onCheckedChange = null)
                Spacer(Modifier.width(8.dp))
                Text(label, color = Color.Black)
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

fun roundLatLng(latLng: Double): Double {
    return String.format("%.4f", latLng).toDouble()
}

@Composable
fun accessableImage(imageResId: Int, contentDesc: String?) {
    val fontScale = LocalDensity.current.fontScale
    val imageSize = 20.dp * fontScale

    Image(
        painter = painterResource(id = imageResId),
        contentDescription = contentDesc,
        modifier = Modifier.size(imageSize)
    )
}