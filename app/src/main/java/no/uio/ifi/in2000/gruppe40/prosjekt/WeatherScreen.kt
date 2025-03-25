package no.uio.ifi.in2000.gruppe40.prosjekt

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

@Composable
fun WeatherScreen() {
    val weatherData = listOf(
        WeatherDay("Monday 25 March", "13° / 6°", R.drawable.sun, "5 m/s"),
        WeatherDay("Tuesday 26 March", "12° / 2°", R.drawable.day_partial_cloud, "3 m/s"),
        WeatherDay("Wednesday 27 March", "13° / 3°", R.drawable.cloudy_1_, "3 m/s")
    )
    var selectedDay by remember { mutableStateOf<WeatherDay?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Weather Forecast", fontSize = 24.sp, fontWeight = FontWeight.Bold)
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

data class WeatherDay(val date: String, val temperature: String, val icon: Int, val wind: String)

@Composable
fun WeatherItem(day: WeatherDay, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = day.icon), contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(day.date, fontSize = 18.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(day.temperature, fontSize = 18.sp, color = Color.Red)
            Text(day.wind, fontSize = 14.sp, color = Color.Gray)
        }
    }
    Divider()
}

@Composable
fun WeatherDetailPopup(day: WeatherDay, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().padding(16.dp), shape = MaterialTheme.shapes.medium) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Details for ${day.date}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                val hourlyData = listOf(
                    "12:00 - 9°",
                    "13:00 - 10°",
                    "14:00 - 11°",
                    "15:00 - 12°",
                    "16:00 - 13°",
                    "17:00 - 13°",
                    "18:00 - 12°",
                    "19:00 - 10°",
                    "20:00 - 9°",
                    "21:00 - 7°",
                    "22:00 - 7°",
                    "23:00 - 6°"
                )
                hourlyData.forEach { hour ->
                    Text(hour, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Close")
                }
            }
        }
    }
}
