package no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    val forecast by viewModel.weatherList.collectAsState()
    val context = LocalContext.current
    val errorMessage = viewModel.errorMessage.value

    var expanded by remember { mutableStateOf(false) }
    var choosenItem by remember { mutableStateOf("Din posisjon") }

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


    LaunchedEffect(choosenItem) {
        when (choosenItem) {
            "Oslo" -> viewModel.fetchWeatherByLocation(59.9133, 10.7389, "Oslo")
            "Bergen" -> viewModel.fetchWeatherByLocation(60.39299, 5.32415, "Bergen")
            "Stavanger" -> viewModel.fetchWeatherByLocation(58.9700, 5.7314, "Stavanger")
            "Trondheim" -> viewModel.fetchWeatherByLocation(63.4297, 10.3933, "Trondheim")
            "Kristiansand" -> viewModel.fetchWeatherByLocation(58.1472, 7.9972, "Kristiansand")
            "Din posisjon" -> viewModel.fetchWeatherForUser(context)
            else -> {
                val item = markers.find { it.name == choosenItem }
                item?.let {
                    viewModel.fetchWeatherByLocation(
                        it.position.latitude,
                        it.position.longitude
                    )
                }
            }
        }
    }

    Column (modifier = Modifier
        //.padding(16.dp)
    ) {
        Text("Hourly Forecast",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(10.dp))
        Divider()
        Row(
            modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .padding(10.dp),
        ) {
                Text(
                    "${choosenItem}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                )


            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier
                    .size(30.dp),
                contentPadding = PaddingValues(0.dp),
                shape = RectangleShape
                ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown arrow"
                )
            }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .border(1.dp, Color.Black, RoundedCornerShape(8.dp))

        ) {
            alternatives.forEach { alternative ->
                val blocked = alternative == "Din posisjon" && locationAccessDenied
                DropdownMenuItem(
                    text = { Text(alternative) },
                    onClick = {
                        if (!blocked) {
                            choosenItem = alternative
                            expanded = false
                        }
                    },
                    enabled = !blocked
                )

            }
        }
        }




        Divider()

        //Errorscreen
        if (errorMessage != null) {
            Text(
                "${errorMessage}",
                Modifier.padding(16.dp)
            )
        }



        LazyColumn() {
            items(forecast) { item ->
                WeatherCard(
                    date = item.date,
                    temperature = item.temperature,
                    symbolCode = item.symbolCode,
                    windSpeed = item.windSpeed,
                    windDirection = item.windDirection
                )

            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.fetchWeatherForUser(context)
    }

}

@Composable
fun WeatherCard(
    date: String, temperature: Double,
    symbolCode: String,
    windSpeed: Double,
    windDirection: Double) {
    val iconRes = when (symbolCode) {
        //clear-sky
        "clearsky_day" -> R.drawable.sun
        "clearsky_night" -> R.drawable.justnight

        //fair
        "fair_day" -> R.drawable.sun
        "fair_night" -> R.drawable.cloud_night

        //partlycloudy
        "partlycloudy_day" -> R.drawable.day_partial_cloud
        "partlycloudy_night" -> R.drawable.cloud_night

        //fog
        "fog" -> R.drawable.fog

        //cloudy
        "cloudy" -> R.drawable.cloudy_1_

        //rain
        "lightrain" -> R.drawable.heavy_rain
        "rain" -> R.drawable.heavy_rain
        "heavyrain" -> R.drawable.heavy_rain

        //sleet
        "lightsleet" -> R.drawable.sleet
        "sleet" -> R.drawable.sleet
        "heavtsleet" -> R.drawable.sleet

        //snow
        "lightsnow" -> R.drawable.snow
        "snow" -> R.drawable.snow
        "heavysnow" -> R.drawable.snow

        //rain-shower
        "lightrainshowers_day" -> R.drawable.heavy_rain
        "lightrainshowers_night" -> R.drawable.heavy_rain
        "rainshowers_day" -> R.drawable.heavy_rain
        "rainshowers_night" -> R.drawable.heavy_rain
        "heavyrainshowers_day" -> R.drawable.heavy_rain
        "heavyrainshowers_night" -> R.drawable.heavy_rain

        //sleet-shower
        "lightsleetshowers_day" -> R.drawable.sleet
        "lightsleetshowers_night" -> R.drawable.sleet
        "sleetshowers_day" -> R.drawable.sleet
        "sleetshowers_night" -> R.drawable.sleet
        "heavysleetshowers_day" -> R.drawable.sleet
        "heavysleetshowers_night" -> R.drawable.sleet

        //snow-shower
        "lightsnowshowers_day" -> R.drawable.snow
        "lightsnowshowers_night" -> R.drawable.snow
        "snowshowers_day" -> R.drawable.snow
        "snowshowers_night" -> R.drawable.snow
        "heavysnowshowers_day" -> R.drawable.snow
        "heavysnowshowers_night" -> R.drawable.snow

        //add more later
        //light rain shower + thunder
        //"lightrainshowersandthunder_day" -> R.drawable.






        else -> R.drawable.warning
    }

    val timeFormatted = try {
        val parsed = Instant.parse(date)
        val formatter = DateTimeFormatter.ofPattern("dd.MM : HH:mm")
            .withZone(ZoneId.systemDefault())
        formatter.format(parsed)
    } catch (e: Exception) {
        date
    }
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),

    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("${timeFormatted}", fontSize = 20.sp)
                Text("${temperature}°C", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = symbolCode,
                modifier = Modifier.size(100.dp)
            )
            Text("${windSpeed}")
            Image(
                painter = painterResource(R.drawable.windy),
                contentDescription = "icon indicating wind",
                modifier = Modifier.size(20.dp)
            )
            rotatableWindArrow(windDirection)
        }
    }
}

@Composable
fun rotatableWindArrow(direction: Double) {
    Image(
        painter = painterResource(R.drawable.arrow),
        contentDescription = "icon indicating wind direction",
        modifier = Modifier.size(20.dp)
            .graphicsLayer (
                rotationZ = direction.toFloat()
            )
    )
}