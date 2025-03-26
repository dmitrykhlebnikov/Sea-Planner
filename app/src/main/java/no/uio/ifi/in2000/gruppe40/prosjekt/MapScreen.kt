package no.uio.ifi.in2000.gruppe40.prosjekt

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*


/*
class MapScreen(private val activity: AppCompatActivity) : OnMapReadyCallback {
    private lateinit var map: GoogleMap

    fun setupMap() {
        val options = GoogleMapOptions().mapId("f76a3359b8f9f0dd")
        val mapFragment = SupportMapFragment.newInstance(options)

        activity.supportFragmentManager.beginTransaction()
            .replace(R.id.map_fragment, mapFragment)
            .commit()

        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(kart: GoogleMap) {
        map = kart
        val bergen = LatLng(60.405892, 5.273913)
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(bergen, 12f))
    }
}*/

@Composable
fun MapScreen() {
    val context = LocalContext.current
    var mapProperties by remember { mutableStateOf(MapProperties(isMyLocationEnabled = false)) }


    val cameraPositionState = rememberCameraPositionState {
        position = com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(
            LatLng(60.405892, 5.273913), 12f
        )
    }

    //val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            mapProperties = mapProperties.copy(isMyLocationEnabled = true)
        }
    }

    fun moveToUserLocation() {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, 1000
            ).setWaitForAccurateLocation(true)
                .setMinUpdateIntervalMillis(500)
                .setMaxUpdateDelayMillis(1000)
                .build()

            val locationCallback = object : com.google.android.gms.location.LocationCallback() {
                override fun onLocationResult(locationResult: com.google.android.gms.location.LocationResult) {
                    locationResult.lastLocation?.let { location ->
                        val userLatLng = LatLng(location.latitude, location.longitude)
                        cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                    }

                    // Remove the callback after the first update
                    LocationServices.getFusedLocationProviderClient(context).removeLocationUpdates(this)
                }
            }

            val locationProvider = LocationServices.getFusedLocationProviderClient(context)
            locationProvider.requestLocationUpdates(locationRequest, locationCallback, null)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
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
        )

        /*
        Button(
            onClick = { moveToUserLocation() },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Go to My Location")
        }*/
    }
}




