package no.uio.ifi.in2000.gruppe40.prosjekt

import android.graphics.Bitmap
import android.graphics.Canvas
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.maps.android.compose.*
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.BoatViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherArrow
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherPoint
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.loadMapStyle
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.text.font.FontWeight
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import no.uio.ifi.in2000.gruppe40.prosjekt.data.boat.Boat
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.home.bitmapDescriptorFromVector


@Composable
fun ShowBoats(
    context: Context,
    boats: List<Boat>
) {
    boats.forEach { boat ->
        if (boat.latitude != 0.0 && boat.longitude != 0.0) {
            val iconRes = when (boat.shipType?.toInt()) {
                30      -> R.drawable.fishboat
                31      -> R.drawable.purpleboat
                36      -> R.drawable.orangeboat
                35, 55  -> R.drawable.greenboat
                in 60..66, in 70..99 -> R.drawable.whiteboat
                58      -> R.drawable.redboat
                3, 34   -> R.drawable.blackboat
                else    -> R.drawable.whiteboat
            }

            MarkerInfoWindowContent(
                state    = MarkerState(position = LatLng(boat.latitude, boat.longitude)),
                icon     = bitmapDescriptorFromVector(context, iconRes),
                rotation = boat.courseOverGround?.toFloat() ?: 0f,
                anchor   = Offset(0.5f, 0.5f)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(text = boat.name ?: "Ukjent", fontWeight = FontWeight.Bold)
                    Text("Fart: ${boat.speedOverGround ?: "?"} kn")
                    Text("Kurs: ${boat.courseOverGround ?: "?"}°")
                    Text("MMSI: ${boat.mmsi ?: "?"}")
                    Text("Sist posisjon: ${boat.latitude.format(5)} / ${boat.longitude.format(5)}")
                }
            }
        }
    }
}

fun Double.format(digits: Int) = "%.${digits}f".format(this)
