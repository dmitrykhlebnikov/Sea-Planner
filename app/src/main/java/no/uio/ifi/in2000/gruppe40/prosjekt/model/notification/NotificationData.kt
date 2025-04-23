package no.uio.ifi.in2000.gruppe40.prosjekt.model.notification

data class NotificationData(
    val name: String,               // Navn på varselet (headline)
    val time: String,              // Tidspunkt varselet ble sendt (sent)
    val message: String,           // Beskrivelse av varselet (description)
    val eventAwarenessName: String, // Type hendelse, f.eks. "Heavy rain"
    val area: String,               // Geografisk område varselet gjelder
    var isRead: Boolean = false     // For å lagre om varselet er lest
)