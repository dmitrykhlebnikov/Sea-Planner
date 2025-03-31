package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.generateRandomWeatherData

/*
class WeatherViewModel : ViewModel() {
    var selectedOption by mutableStateOf("Velg visning av værforhold")
        private set

    fun updateSelectedOption(option: String) {
        selectedOption = option
    }
}*/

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





/*
    private val _selectedOption = mutableStateOf("Velg visning av værforhold")
    val selectedOption: State<String> = _selectedOption

    private val _weatherData = mutableStateOf(WeatherData(emptyList(), emptyList()))
    val weatherData: State<WeatherData> = _weatherData

    fun updateSelectedOption(option: String) {
        _selectedOption.value = option
        _weatherData.value = generateRandomWeatherData(option)
    }*/

/*
private val _selectedOption = mutableStateOf("Velg visning av værforhold")
val selectedOption: State<String> get() = _selectedOption

fun updateSelectedOption(option: String) {
    _selectedOption.value = option
}*/