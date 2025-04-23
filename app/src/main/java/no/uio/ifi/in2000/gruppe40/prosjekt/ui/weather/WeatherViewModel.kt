package no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather

import android.content.Context
import android.location.Location
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.tasks.OnSuccessListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.gruppe40.prosjekt.data.map.GeocodingDataSource.hentLatLngFraSted
import no.uio.ifi.in2000.gruppe40.prosjekt.data.map.InteractableMarkers
import no.uio.ifi.in2000.gruppe40.prosjekt.data.map.MarkerRepository
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.AlertPolygon
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.Feature
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.RetrofitClient
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.WeatherInstanceRF
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.home.generateRandomWeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherForecast
import java.time.LocalDate

class WeatherViewModel : ViewModel() {
    //henter vær
    private val _weatherListe = MutableStateFlow<List<WeatherForecast>>(emptyList())
    val weatherListe: StateFlow<List<WeatherForecast>> = _weatherListe

    //πosisjoner for værskjerm som vil vise vær
    private val _locationNavn = mutableStateOf("Din posisjon")
    val locationNavn: State<String> = _locationNavn

    //Feilmelding
    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    //Tillattelse for å vise brukerens posisjon
    private val _locationAccessDenied = mutableStateOf(false)
    val locationAccessDenied: State<Boolean> = _locationAccessDenied

    //for søkefeltet
    private val _initialZoomPosition = MutableStateFlow<LatLng?>(null)
    val initialZoomPosition: StateFlow<LatLng?> = _initialZoomPosition

    val bareNorge = LatLngBounds(
        LatLng(57.0, 4.0),  //grense på sør-vest
        LatLng(71.5, 31.0) //grense på nord-øst
    )

    fun settZoomPostion(sted: String, context: Context) {
        viewModelScope.launch {
            val result = hentLatLngFraSted(sted, context, bareNorge)
            _initialZoomPosition.value = result
        }

    }

    /*
    // markers mk1:

    private val repository = MarkerRepository()

    val bruker_markers = repository.markers

    fun leggTilMarkoer(markoer: InteractableMarkers) {
        repository.leggTilMarker(markoer)
    }
    fun oppdaterMarkoerer(nyListe: List<InteractableMarkers>) {
        repository.settMarker(nyListe)
    }
    */
    //markers mk2:
    //val the_markers = MarkerRepository.markers

    //henter markører fra MarkerRepository
    val the_markers: StateFlow<List<InteractableMarkers>> = MarkerRepository.markers



    fun leggTilMarkor(mark: InteractableMarkers) {
        MarkerRepository.leggTil(mark)

    }

    fun fjernEtMarkor(mark: InteractableMarkers) {
        MarkerRepository.fjern(mark)
    }

    fun fjernAlleMarkorer() {
        MarkerRepository.fjernAlle()
    }

/*
    init {
        locationHelper = LocationHelper()
    }*/

    fun hentWeatherForBruker(context: Context) {
        hentBrukerLocation(context) { latitude, longitude ->
            hentWeatherFraBruker(latitude, longitude)
        }
    }

    /*
    fun loadDummyData() {
        val dummyForecast = WeatherForecast(dato = "2025-04-10", temperatur = 15.0)
        _weatherListe.value = listOf(dummyForecast)
    }*/

    //henter vær fra brukerens location
    private fun hentWeatherFraBruker(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _locationNavn.value = "User location"
            try {
                val response = WeatherInstanceRF.api.getForecast(
                    lat = latitude,
                    lon =longitude
                )
                //_weatherListe.value = response.properties.timeseries
                    //.filter { it.time.contains("12:00") }

                val now = LocalDate.now()
                val innenToDager = now.plusDays(2)
                val toDagerForecast = response.properties.timeseries.filter {
                    val forecastData = LocalDate.parse(it.time.substring(0, 10))
                    forecastData in now..innenToDager
                }
                    _weatherListe.value = toDagerForecast.map {
                        val temperatur = it.data.instant.details.air_temperature
                        val symbolCode = it.data.next_1_hours?.summary?.symbol_code ?: "clearsky_day"
                    //Log.e("WeatherVM", "Tid: ${it.time}, Temperatur: $temperatur")
                        //Log.e("Location", "Location er satt: ${latitude}, ${longitude}")
                    WeatherForecast(
                        dato = it.time,
                        temperatur = temperatur,
                        symbolCode = symbolCode
                    )
                }
            }
            catch (e: Exception) {
                Log.e("WeatherVM", "Feil ved å hente data: ${e.localizedMessage}")
            }
        }
    }

    //henter vær fra et spesifikt sted dersom bruker location ikke er tillatt
    fun hentWeatherForLocation(latitude: Double, longitude: Double, stedNavn: String = "Ukjent") {
        viewModelScope.launch {
            _locationNavn.value = stedNavn
            _errorMessage.value = null
            try {
                val response = WeatherInstanceRF.api.getForecast(
                    lat = latitude,
                    lon =longitude
                )
                //_weatherListe.value = response.properties.timeseries
                    val now = LocalDate.now()
                    val innenToDager = now.plusDays(2)
                    val toDagerForecast = response.properties.timeseries.filter {
                        val forecastData = LocalDate.parse(it.time.substring(0, 10))
                        forecastData in now..innenToDager
                    }
                    _weatherListe.value = toDagerForecast.map {
                        val temperatur = it.data.instant.details.air_temperature
                        val symbolCode = it.data.next_1_hours?.summary?.symbol_code ?: "clearsky_day"
                        WeatherForecast(
                            dato = it.time,
                            temperatur = temperatur,
                            symbolCode = symbolCode
                        )
                    }
            }
            catch (e: Exception) {
                Log.e("WeatherVM", "Feil ved å hente data: ${e.localizedMessage}")

            }
        }
    }

    private fun hentBrukerLocation(context: Context, onLocationReady: (Double, Double) -> Unit) {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        try {
            fusedClient.lastLocation
                .addOnSuccessListener { location ->
                    if(location != null) {
                        onLocationReady(location.latitude, location.longitude)
                    } else {
                        Log.e("WeatherVM", "Ingen locations er tilgjengelig...")
                    }
                }
                .addOnFailureListener {
                    _errorMessage.value = "Fikk ikke tilgang til posisjon... Vennligst tillatt tilgang til bruker location for å vise vær for din posisjon"
                    Log.e("WeatherVM", "Feil ved å hente location ${it.message}")
                    _locationAccessDenied.value = true
                }
        } catch (e: SecurityException) {
            Log.e("WeatherVM", "Mangler tillattelse ${e.message}")
        }
    }


    //Dzaner?
    var selectedOption by mutableStateOf("Velg visning av værforhold")
        private set

    var weatherData by mutableStateOf(WeatherData(emptyList(), emptyList()))
        private set

    fun updateSelectedOption(option: String) {
        selectedOption = option
        weatherData = generateRandomWeatherData(option) // Update weather data
    }

    var alertPolygons by mutableStateOf<List<AlertPolygon>>(emptyList())
        private set

    var selectedAlerts by mutableStateOf<List<Feature>>(emptyList())
        private set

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