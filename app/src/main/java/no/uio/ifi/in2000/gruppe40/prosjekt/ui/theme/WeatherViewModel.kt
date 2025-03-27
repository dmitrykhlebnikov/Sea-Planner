package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.generateRandomWeatherData

class WeatherViewModel : ViewModel() {
    private val _selectedOption = mutableStateOf("Velg visning av værforhold")
    val selectedOption: State<String> = _selectedOption

    private val _weatherData = mutableStateOf(WeatherData(emptyList(), emptyList()))
    val weatherData: State<WeatherData> = _weatherData

    fun updateSelectedOption(option: String) {
        _selectedOption.value = option
        _weatherData.value = generateRandomWeatherData(option)
    }
}