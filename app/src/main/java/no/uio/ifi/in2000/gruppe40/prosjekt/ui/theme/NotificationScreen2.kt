package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.Feature
import no.uio.ifi.in2000.gruppe40.prosjekt.MetalertViewModel
import no.uio.ifi.in2000.gruppe40.prosjekt.RetrofitClient
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NotificationScreen2() {
    val context = LocalContext.current
    val viewModel: MetalertViewModel = viewModel()

    // Collect the notifications StateFlow to observe changes
    var notifications by remember { mutableStateOf<List<Feature>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            Text("Varsler fra Metalerts", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Text("Henter data...")
            } else if (errorMessage != null) {
                Text("Error: $errorMessage")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications) { feature ->
                        NotificationCard(
                            name = cleanedTitle(feature.properties.title),
                            time = feature.properties.eventEndingTime,
                            severity = feature.properties.severity
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationCard(
    name: String?,
    time: String?,
    severity: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(text = name ?: "Ukjent navn", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Ender $time", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Alvorlighetsgrad: $severity",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/*
@Composable
fun NotificationDetailDialog(notification: NotificationData, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = notification.name) },
        text = {
            Column {
                Text(notification.time)
                Spacer(modifier = Modifier.height(8.dp))
                Text(notification.message)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Lukk")
            }
        }
    )
}
 */

fun cleanedTitle(title: String): String {
    val parts = title.split(", ")

    if (parts.size >= 4) {
        return parts.subList(0, parts.size - 2).joinToString(", ")
    }
    return title
}