package no.uio.ifi.in2000.gruppe40.prosjekt.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Button
import android.widget.ToggleButton
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.layout.FlowRowScopeInstance.weight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLngBounds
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

  
@Composable
fun MapView(viewModel: WeatherViewModel = viewModel()) {
    val context = LocalContext.current
    //laster opp kart stil
    val mapStyle = loadMapStyle()
    // begrenset kart bare for Norge
    val bareNorge = LatLngBounds(
        LatLng(57.0, 4.0),  //grense på sør-vest
        LatLng(71.5, 31.0) //grense på nord-øst
    )
    // knapp for å legge til markører
    var markerMode by remember { mutableStateOf(false) }
    // markører som blir husket
    //val markerListe = remember { mutableStateListOf<InteractableMarkers>() }
    //val markers = viewModel.the_markers
    val markers by viewModel.the_markers.collectAsState()
    var valgtMarker by remember { mutableStateOf<InteractableMarkers?>(null) }
    //var markerCount by remember { mutableIntStateOf(1) }
    var isDisposable by remember { mutableStateOf(false) }


    var mapProperties by remember { mutableStateOf(
        MapProperties(
            isMyLocationEnabled = false,
            // begrenser kartet til bare Norge
            latLngBoundsForCameraTarget = bareNorge,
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
        Box {

            GoogleMap(
                //modifier = Modifier.weight(1f),
                properties = mapProperties,
                cameraPositionState = cameraPositionState,
                onMapClick = { latLng ->
                    if (markerMode) {

                        val newMarker = InteractableMarkers(
                            id = 0,
                            position = latLng,
                            name = "Marker_${markers.size + 1}"
                        )
                        //markerListe.add(newMarker)
                        //viewModel.leggTilMarkoer(newMarker)
                        viewModel.leggTilMarkor(newMarker)

                    }
                }
            ) {
                markers.forEach { marker ->
                    Marker(
                        title = marker.name,
                        state = MarkerState(position = marker.position),
                        onClick = {
                            if (!markerMode) {
                                valgtMarker = marker
                                viewModel.hentWeatherForLocation(marker.position.latitude, marker.position.longitude)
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
            }

            ToggleButtonForMarker(
                erAktiv = markerMode,
                onToggle = {
                    markerMode = !markerMode
                    valgtMarker = null
                },
                modifier = Modifier
                    .padding(5.dp)
                    .align(Alignment.TopStart)
            )

            valgtMarker?.let {
                thisMarker ->
                if (!markerMode) {
                    var nyttNavn by remember { mutableStateOf(thisMarker.name) }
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
                                value = nyttNavn,
                                onValueChange = {nyttNavn = it},
                                label = {Text("Navn")}
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row {
                                Button(onClick = {
                                    thisMarker.name = nyttNavn
                                    valgtMarker = null
                                }) {
                                    Text("Lagre")
                                }
                                Button(onClick = {
                                    //markerListe.remove(thisMarker)
                                    viewModel.fjernEtMarkor(thisMarker)
                                    valgtMarker = null
                                }) {
                                    Image(
                                        painter = painterResource(R.drawable.bin2),
                                        contentDescription = "Fjern marker",
                                        modifier = Modifier.size(50.dp)
                                    )
                                }
                            }
                            Button(onClick = {valgtMarker = null}) {
                                Text("Lukk")
                            }

                        }
                    }
                }
            }
            if (markers.isEmpty()) {
            Button(
                onClick = {

                },
                modifier = Modifier
                    //.align(Alignment.TopStart)
                    .padding(top = 70.dp)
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
                        //markerListe.clear()
                        viewModel.fjernAlleMarkorer()
                    },
                    modifier = Modifier
                        .padding(top = 70.dp)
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

// knapp toggle on/off funksjoner
@Composable
fun ToggleButtonForMarker(
    modifier: Modifier,
    onToggle: (Boolean) -> Unit,
    erAktiv: Boolean
) {
    var isAddMarkerMode by remember { mutableStateOf(false) }
    var valgtMarker by remember { mutableStateOf(false) }


    Button(
        onClick = {
            isAddMarkerMode = !isAddMarkerMode
            onToggle(isAddMarkerMode)
                  },
    ) {

        if (isAddMarkerMode) {
            Image(
                painter = painterResource(id = R.drawable.mapmarker),
                contentDescription = "Legge til marker",
                modifier = Modifier
                    .size(50.dp)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.mapmarkerred),
                contentDescription = "Legge IKKE til marker",
                modifier = Modifier
                    .size(50.dp)
            )
        }
    }
}





