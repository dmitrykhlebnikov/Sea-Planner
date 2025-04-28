package no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather

import android.health.connect.datatypes.units.Temperature
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import no.uio.ifi.in2000.gruppe40.prosjekt.R
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.InstantDetails
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.HourlyWeather
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherDay
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherForecast
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/*
@Composable
fun WeatherList(forecasts: List<WeatherForecast>) {
    LazyColumn {
        items(forecasts) { forecast ->
            Text(text = "Tid: ${forecast.dato}, Temperatur: ${forecast.temperatur} °C")
        }
    }
}

@Composable
fun WeatherScreen() {
    val forecasts = remember { mutableStateOf(listOf<WeatherForecast>()) }

    // Dummy data for testing UI
    val dummyData = listOf(
        WeatherForecast(dato = "2025-04-10", temperatur = 15.0),
        WeatherForecast(dato = "2025-04-11", temperatur = 17.5),
        WeatherForecast(dato = "2025-04-12", temperatur = 13.0)
    )

    forecasts.value = dummyData

    WeatherList(forecasts = forecasts.value)
}
*/

@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    //val forecast by viewModel.weatherListe
    val forecast by viewModel.weatherListe.collectAsState()
    val context = LocalContext.current

    val locationNavn = viewModel.locationNavn.value
    val errorMessage = viewModel.errorMessage.value

    var expanded by remember { mutableStateOf(false) }
    var valgtGreie by remember { mutableStateOf("Din posisjon") }

    val locationAccessDenied = viewModel.locationAccessDenied.value

    // markers:

    val markers by viewModel.the_markers.collectAsState()
    //val markers = viewModel.the_markers

    val alternatives = buildList {
        if (!locationAccessDenied) add("Din posisjon")
        add("Oslo")
        add("Bergen")
        add("Stavanger")
        add("Trondheim")
        add("Kristiansand")
        addAll(markers.map { it.name })
    }


    LaunchedEffect(valgtGreie) {
        when (valgtGreie) {
            "Oslo" -> viewModel.hentWeatherForLocation(59.9133, 10.7389, "Oslo")
            "Bergen" -> viewModel.hentWeatherForLocation(60.39299, 5.32415, "Bergen")
            "Stavanger" -> viewModel.hentWeatherForLocation(58.9700, 5.7314, "Stavanger")
            "Trondheim" -> viewModel.hentWeatherForLocation(63.4297, 10.3933, "Trondheim")
            "Kristiansand" -> viewModel.hentWeatherForLocation(58.1472, 7.9972, "Kristiansand")
            "Din posisjon" -> viewModel.hentWeatherForBruker(context)
            else -> {
                val valgt = markers.find { it.name == valgtGreie }
                valgt?.let {
                    viewModel.hentWeatherForLocation(
                        it.position.latitude,
                        it.position.longitude
                    )
                }
            }
        }
    }

    Column (modifier = Modifier
        .padding(16.dp)
    ) {
        Box {
            OutlinedButton(onClick = { expanded = true }) {
                Text("Sted: ${valgtGreie}")
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            alternatives.forEach { alternative ->
                val blocked = alternative == "Din posisjon" && locationAccessDenied
                DropdownMenuItem(
                    text = { Text(alternative) },
                    onClick = {
                        if (!blocked) {
                            valgtGreie = alternative
                            expanded = false
                        }
                    },
                    enabled = !blocked
                )

            }
        }
            /*
            DropdownMenuItem(
                text = { Text("Din posisjon") },
                onClick = {
                    valgtGreie = "Din posisjon"
                    expanded = false
                },
                enabled = !locationAccessDenied
            )
            DropdownMenuItem(
                text = { Text("Bergen") },
                onClick = {
                    valgtGreie = "Bergen"
                    expanded = false
                }
            )
        }*/


        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Vær for: ${valgtGreie}",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(bottom = 10.dp)
        )

        //Feilskjerm
        if (errorMessage != null) {
            Text(
                "${errorMessage}",
                Modifier.padding(16.dp)
            )
        }



        LazyColumn() {
            items(forecast) { item ->
                WeatherCard(
                    dato = item.dato,
                    temperatur = item.temperatur,
                    symbolCode = item.symbolCode
                )

            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.hentWeatherForBruker(context)
    }

}

/*
@Composable
fun WeatherItem(forecast: WeatherForecast) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text=forecast.dato)
        Text(text="${forecast.temperatur ?: "N/A"} °C")
    }
}
*/

@Composable
fun WeatherCard(dato: String, temperatur: Double, symbolCode: String) {
    val iconRes = when (symbolCode) {
        "clearsky_day" -> R.drawable.sun
        "fair_day" -> R.drawable.sun
        "cloudy" -> R.drawable.cloudy_1_
        "partlycloudy_day" -> R.drawable.day_partial_cloud
        "rain" -> R.drawable.heavy_rain
        "fog" -> R.drawable.fog
        "lightrain" -> R.drawable.heavy_rain
        "heavyrain" -> R.drawable.heavy_rain
        "clearsky_night" -> R.drawable.justnight
        "partlycloudy_night" -> R.drawable.cloud_night
        "fair_night" -> R.drawable.cloud_night


        else -> R.drawable.warning
    }

    val timeFormatted = try {
        val parsed = Instant.parse(dato)
        val formatter = DateTimeFormatter.ofPattern("dd.MM : HH:mm")
            .withZone(ZoneId.systemDefault())
        formatter.format(parsed)
    } catch (e: Exception) {
        dato
    }
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFBBDEFB)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("${timeFormatted}", fontSize = 20.sp)
                Text("${temperatur}°C", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = symbolCode,
                modifier = Modifier.size(100.dp)
            )
        }
    }
}

/*
@Composable
fun WeatherScreen() {
    val weatherData = listOf(
        WeatherDay("Mandag 24 Mars", "13° / 6°", R.drawable.sun, "5 m/s", R.drawable.windy),
        WeatherDay(
            "Tirsdag 25 Mars",
            "12° / 2°",
            R.drawable.day_partial_cloud,
            "3 m/s",
            R.drawable.windy
        ),
        WeatherDay("Onsdag 26 Mars", "13° / 3°", R.drawable.cloudy_1_, "3 m/s", R.drawable.windy)
    )
    var selectedDay by remember { mutableStateOf<WeatherDay?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Værvarsel", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(weatherData) { day ->
                WeatherItem(day) { selectedDay = day }
            }
        }
    }

    selectedDay?.let { day ->
        WeatherDetailPopup(day) { selectedDay = null }
    }
}

@Composable
fun WeatherItem(day: WeatherDay, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = day.icon), contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(day.date, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(day.temperature, fontSize = 18.sp, color = Color.Red)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(id = day.windIcon), contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(day.wind, fontSize = 14.sp, color = Color.Gray)
            }
        }
    }
    HorizontalDivider()
}

@Composable
fun WeatherDetailPopup(day: WeatherDay, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp), shape = MaterialTheme.shapes.medium) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(day.date, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tid", fontWeight = FontWeight.SemiBold)
                    Text("Vær", fontWeight = FontWeight.SemiBold)
                    Text("Temp.", fontWeight = FontWeight.SemiBold)
                    Text("Nedbør mm", fontWeight = FontWeight.SemiBold)
                    Text("Vind(kast) m/s", fontWeight = FontWeight.SemiBold)
                }
                val hourlyData = listOf(
                    HourlyWeather("12:00", R.drawable.sun, "9°", "0 mm", "3 m/s"),
                    HourlyWeather("13:00", R.drawable.cloudy_1_, "10°", "0 mm", "3 m/s"),
                    HourlyWeather("14:00", R.drawable.sun, "11°", "0 mm", "3 m/s"),
                    HourlyWeather("15:00", R.drawable.sun, "12°", "0 mm", "3 m/s"),
                    HourlyWeather("16:00", R.drawable.cloudy_1_, "13°", "0 mm", "2 m/s"),
                    HourlyWeather("17:00", R.drawable.day_partial_cloud, "13°", "0 mm", "2 m/s"),
                    HourlyWeather("18:00", R.drawable.day_partial_cloud, "12°", "0 mm", "2 m/s"),
                    HourlyWeather("19:00", R.drawable.heavy_rain, "6°", "25 mm", "5 m/s"),
                    HourlyWeather("20:00", R.drawable.heavy_rain, "6°", "30 mm", "4 m/s")
                )
                hourlyData.forEach { hour ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(hour.time)
                        Image(painter = painterResource(id = hour.icon), contentDescription = null, modifier = Modifier.size(24.dp))
                        Text(hour.temperature)
                        Text(hour.rain)
                        Text(hour.wind)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Lukk")
                }
            }
        }
    }
}
 */