package no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
            viewModel.notifications.collect { result ->
                notifications = result
                isLoading = false
            }
        } catch (e: Exception) {
            isLoading = false
            errorMessage = "Feil ved henting av data: ${e.message}"
        }
    }

    // Observer notifications StateFlow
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
                        name = feature.properties.title,
                        time = feature.properties.eventEndingTime,
                        message = feature.properties.description,
                        severity = feature.properties.severity
                    )
                }
            }
        }
    }
}


@Composable
fun NotificationCard(
    name: String?,
    time: String?,
    message: String?,
    severity: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(text = name ?: "Ukjent navn", style = MaterialTheme.typography.bodyLarge)
            Text(text = time ?: "Ukjent tid", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message ?: "Ingen beskrivelse",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Severity: $severity",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
