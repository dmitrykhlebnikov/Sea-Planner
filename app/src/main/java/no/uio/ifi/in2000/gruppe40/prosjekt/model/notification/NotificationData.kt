package no.uio.ifi.in2000.gruppe40.prosjekt.model.notification

data class NotificationData(
    val name: String,   // Navn på varselet (headline)
    val time: String,   // Tidspunkt varselet ble sendt (sent)
    val message: String,// Beskrivelse av varselet (description)
    var isRead: Boolean = false // For å lagre om varselet er lest
)