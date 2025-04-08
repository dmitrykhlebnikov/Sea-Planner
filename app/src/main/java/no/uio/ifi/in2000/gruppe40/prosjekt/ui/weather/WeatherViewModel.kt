package no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.home.generateRandomWeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherData

class WeatherViewModel : ViewModel() {
    var selectedOption by mutableStateOf("Velg visning av værforhold")
        private set

    var weatherData by mutableStateOf(WeatherData(emptyList(), emptyList()))
        private set

    fun updateSelectedOption(option: String) {
        selectedOption = option
        weatherData = generateRandomWeatherData(option) // Update weather data
    }
}