package no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import no.uio.ifi.in2000.gruppe40.prosjekt.R
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.HourlyWeather
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.WeatherDay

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