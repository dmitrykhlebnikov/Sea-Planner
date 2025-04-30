package no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.gruppe40.prosjekt.model.notification.NotificationDataDummy

val Context.dataStore by preferencesDataStore(name = "notifications")

suspend fun saveNotificationReadState(context: Context, notificationName: String, isRead: Boolean) {
    context.dataStore.edit { preferences ->
        preferences[stringPreferencesKey(notificationName)] = if (isRead) "lest" else "nytt varsel"
    }
}

suspend fun isNotificationRead(context: Context, notificationName: String): Boolean {
    val preferences = context.dataStore.data.first()
    return preferences[stringPreferencesKey(notificationName)] == "lest"
}

@Composable
fun NotificationScreenDummy() {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // dummy data
    val notifications = remember {
        mutableStateListOf(
            NotificationDataDummy("Varsel 1", "10:30", "New message from admin."),
            NotificationDataDummy("Varsel 2", "12:45", "Weather update: Rain in the afternoon."),
            NotificationDataDummy("Varsel 3", "14:00", "App update available."),
            NotificationDataDummy("Varsel 4", "16:20", "Don't forget to update your profile."),
            NotificationDataDummy("Varsel 5", "10:30", "abc"),
            NotificationDataDummy("Varsel 6", "12:45", "def"),
            NotificationDataDummy("Varsel 7", "14:00", "ghi"),
            NotificationDataDummy("Varsel 8", "10:30", "jkl"),
            NotificationDataDummy("Varsel 9", "12:45", "mno"),
            NotificationDataDummy("Varsel 10", "14:00", "pqr"),
        )
    }

    var selectedNotification by remember { mutableStateOf<NotificationDataDummy?>(null) }

    fun resetNotifications() {
        notifications.forEachIndexed { index, notification ->
            notifications[index] = notification.copy(isRead = false)
            coroutineScope.launch {
                saveNotificationReadState(context, notification.name, false)
            }
        }
    }

    LaunchedEffect(Unit) {
        notifications.forEachIndexed { index, notification ->
            val isRead = isNotificationRead(context, notification.name)
            notifications[index] = notification.copy(isRead = isRead)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Varselskjerm", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                resetNotifications()
            },
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text("Reset alle varsler")
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(notifications.size) { index ->
                val notification = (notifications[index])
                NotificationItem(
                    notification,
                    onItemClick = {
                        coroutineScope.launch {
                            saveNotificationReadState(context, notification.name, true)
                        }
                        notifications[index] = notification.copy(isRead = true)
                        selectedNotification = notifications[index]
                    }
                )
            }
        }

        selectedNotification?.let { notification ->
            NotificationDetailDialog(
                notification = notification,
                onDismiss = { selectedNotification = null }
            )
        }
    }
}

@Composable
fun NotificationItem(notification: NotificationDataDummy, onItemClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable{onItemClick()}
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(text = notification.name, style = MaterialTheme.typography.bodyLarge)
            Text(text = notification.time, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (notification.isRead) "Lest" else "Nytt varsel",
                style = MaterialTheme.typography.bodySmall,
                color = if (notification.isRead) Color.Gray else Color.Red
            )
        }
    }
}

@Composable
fun NotificationDetailDialog(notification: NotificationDataDummy, onDismiss: () -> Unit) {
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