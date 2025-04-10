package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.gruppe40.prosjekt.model.notification.NotificationDataDummy

val Context.dataStore by preferencesDataStore(name = "notifications")
import no.uio.ifi.in2000.gruppe40.prosjekt.Feature
import no.uio.ifi.in2000.gruppe40.prosjekt.RetrofitClient
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NotificationScreen() {

    var notifications by remember { mutableStateOf<List<Feature>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedNotification by remember { mutableStateOf<Feature?>(null) }

    LaunchedEffect(Unit) {
        try {
            val result = RetrofitClient.api.getMetalerts()
            notifications = result.features
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            errorMessage = "Feil ved henting av data: ${e.message}"
        }
    }

    if (isLoading) {
        Text("Henter data...")
    } else if (errorMessage != null) {
        Text("Feil: $errorMessage")
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Text(text = "Pågående farevarsler", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Text("Henter data...")
            } else if (errorMessage != null) {
                Text("Error: $errorMessage")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications) { feature ->
                        NotificationCard(
                            feature = feature,
                            eventAwarenessName = feature.properties.eventAwarenessName,
                            area = feature.properties.area,
                            time = feature.properties.eventEndingTime,
                            onClick = { selectedNotification = feature }
                        )
                    }
                }
            }
        }
    }

    selectedNotification?.let { feature ->
        NotificationDetailDialog(
            feature = feature,
            onDismiss = { selectedNotification = null } // Nullstiller ved lukking
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NotificationCard(
    feature: Feature,
    eventAwarenessName: String?,
    area: String?,
    time: String?,
    onClick: () -> Unit
) {

    val backgroundColor = parseRiskMatrixColor(feature.properties.riskMatrixColor)

    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp).clickable{onClick()},
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    append(eventAwarenessName)
                    append(", ")
                    append(area)
                },
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Sluttidspunkt: ")
                    }
                    append(formatDateTime(time))
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NotificationDetailDialog(feature: Feature, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = feature.properties.eventAwarenessName ?: "Ukjent tittel") },
        text = {
            Column (
                modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 400.dp).verticalScroll(rememberScrollState())
            ){
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Område: ")
                        }
                        append(feature.properties.area ?: "Ukjent")
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Sluttidspunkt: ")
                        }
                        append(formatDateTime(feature.properties.eventEndingTime))
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Alvorlighetsgrad: ")
                        }
                        append(feature.properties.severity)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Sikkerhet: ")
                        }
                        append(feature.properties.certainty ?: "Ukjent")
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Beskrivelse:", fontWeight = FontWeight.Bold)
                Text(text = feature.properties.description ?: "Ingen beskrivelse tilgjengelig")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Konsekvenser:", fontWeight = FontWeight.Bold)
                Text(text = feature.properties.consequences ?: "Ingen konsekvenser oppgitt")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Instruksjoner:", fontWeight = FontWeight.Bold)
                Text(text = feature.properties.instruction ?: "Ingen instruksjoner oppgitt")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Lukk")
            }
        }
    )
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatDateTime(dateTimeString: String?): String {
    return try {
        val parsedDate = ZonedDateTime.parse(dateTimeString)
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        parsedDate.format(formatter)
    } catch (e: Exception) {
        "Ukjent tid" // Hvis parsing feiler
    }
}

fun parseRiskMatrixColor(colorString: String?): Color {
    return when (colorString?.lowercase()) {
        "red" -> Color.Red
        "orange" -> Color(0xFFFFA500) // Oransje farge
        "yellow" -> Color.Yellow
        "green" -> Color.Green
        "blue" -> Color.Blue
        else -> Color.LightGray // Standardfarge hvis verdien er ukjent
    }
}