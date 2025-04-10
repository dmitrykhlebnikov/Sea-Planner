package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng
import no.uio.ifi.in2000.gruppe40.prosjekt.AlertPolygon
import no.uio.ifi.in2000.gruppe40.prosjekt.Feature
import no.uio.ifi.in2000.gruppe40.prosjekt.RetrofitClient
import no.uio.ifi.in2000.gruppe40.prosjekt.generateRandomWeatherData

class WeatherViewModel : ViewModel() {
    var selectedOption by mutableStateOf("Velg visning av værforhold")
        private set

    var weatherData by mutableStateOf(WeatherData(emptyList(), emptyList()))
        private set

    var alertPolygons by mutableStateOf<List<AlertPolygon>>(emptyList())
        private set

    var selectedAlerts by mutableStateOf<List<Feature>>(emptyList())
        private set

    fun updateSelectedOption(option: String) {
        selectedOption = option
        weatherData = generateRandomWeatherData(option) // Update weather data
    }

    suspend fun fetchMetalerts() {
        try {
            val result = RetrofitClient.api.getMetalerts()

            // Håndterer parsing av polygonene fra features
            alertPolygons = result.features.mapNotNull { feature ->
                try {
                    val coords = mutableListOf<LatLng>()

                    when (feature.geometry.type) {
                        "Polygon" -> {
                            // Håndterer Polygon som en liste med koordinater [ [ [lon, lat], ... ] ]
                            val coordinates = feature.geometry.coordinates as? List<List<List<Double>>>
                            coordinates?.firstOrNull()?.forEach { coord ->
                                if (coord.size >= 2) {
                                    val lon = coord[0]
                                    val lat = coord[1]
                                    coords.add(LatLng(lat, lon))
                                }
                            }
                        }

                        "MultiPolygon" -> {
                            // Håndterer MultiPolygon som en liste med flere polygoner [ [ [ [lon, lat], ... ] ] ]
                            val coordinates = feature.geometry.coordinates as? List<List<List<List<Double>>>>
                            coordinates?.firstOrNull()?.firstOrNull()?.forEach { coord ->
                                if (coord.size >= 2) {
                                    val lon = coord[0]
                                    val lat = coord[1]
                                    coords.add(LatLng(lat, lon))
                                }
                            }
                        }

                        else -> return@mapNotNull null // Ukjent type
                    }

                    // Lag en AlertPolygon hvis vi har koordinater
                    if (coords.isNotEmpty()) {
                        AlertPolygon(feature, coords)
                    } else null
                } catch (e: Exception) {
                    Log.e("WeatherViewModel", "Feil ved parsing av polygon: ${e.message}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e("WeatherViewModel", "Feil ved henting av farevarsler: ${e.message}")
        }
    }

    fun updateSelectedAlerts(alerts: List<Feature>) {
        selectedAlerts = alerts
    }
}