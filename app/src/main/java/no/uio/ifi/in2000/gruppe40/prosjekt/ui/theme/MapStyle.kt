package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme


import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.model.MapStyleOptions
import no.uio.ifi.in2000.gruppe40.prosjekt.R


@Composable
fun loadMapStyle(): MapStyleOptions? {
    // Leser JSON filen
    val context = LocalContext.current
    return try {
        val json = context.resources.openRawResource(R.raw.stil1).bufferedReader().use {it.readText().trimIndent()}
        // Laster inn JSON-stilen
        Log.e("Mapstyle", "Loaded JSON: $json")
        MapStyleOptions(json)
    } catch (e: Exception) {
        Log.e("Mapstyle", "Stilen funker ikke as..", e)
        null
    }
}