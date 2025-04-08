package no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert

data class MetalertResponse(
    val features: List<Feature>
)

data class Feature(
    val properties: AlertProperties
)

data class AlertProperties(
    val title: String,            // title: Inneholder varslene som "headline"
    val description: String?,      // description: Beskrivelse av varselet
    val event: String,            // event: Hendelse, f.eks. "gale"
    val eventEndingTime: String,  // eventEndingTime: Når hendelsen slutter
    val severity: String,         // severity: Alvorlighetsgrad (Moderate, etc.)
    val riskMatrixColor: String,   // riskMatrixColor: Risiko nivå, for eksempel "Yellow"
    val consequences: String?,
    val certainty: String?,
    val eventAwarenessName: String?,
    val area: String?,
    val instruction: String?
)

