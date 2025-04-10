package no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert

import com.google.android.gms.maps.model.LatLng

data class MetalertResponse(
    val features: List<Feature>
)

data class Feature(
    val properties: AlertProperties,
    val geometry: Geometry
)

data class AlertPolygon(
    val feature: Feature,
    val coordinates: List<LatLng>
)

data class Geometry(
    val coordinates: Any,
    val type: String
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

