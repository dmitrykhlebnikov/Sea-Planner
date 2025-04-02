package no.uio.ifi.in2000.gruppe40.prosjekt.data.alerts

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class FeatureCollection(
    val lang: String,
    val lastChange: String,
    val type: String,
    val features: List<Feature>
)

@Serializable
data class Feature(
    val geometry: Geometry,
    val properties: Properties,
    val type: String,
    val featureWhen: FeatureWhen
)

@Serializable
data class Geometry(
    val coordinates: List<List<List<Double>>>,
    val type: String
)

@Serializable
data class Properties(
    val altitude_above_sea_level: Int,
    val area: String,
    val awarenessResponse: String,
    val awarenessSeriousness: String,
    val awareness_level: String,
    val awareness_type: String,
    val ceiling_above_sea_level: Int,
    val certainty: String,
    val consequences: String,
    val contact: String,
    val county: List<String>,
    val description: String,
    val event: String,
    val eventAwarenessName: String,
    val eventEndingTime: String?,
    val id: String,
    val instruction: String,
    val resources: List<Resource>,
    val riskMatrixColor: String,
    val severity: String,
    val status: String,
    val title: String?,
    val triggerLevel: String,
    val type: String,
    val web: String,
    val geographicDomain: String
)

@Serializable
data class Resource(
    val description: String,
    val mimeType: String,
    val uri: String
)

@Serializable
data class FeatureWhen(
    val interval: List<String>
)

suspend fun getAlertsFromApi(): FeatureCollection {
    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    val response = client.get("https://api.met.no/weatherapi/metalerts/2.0/current.json")
    val featureCollection: FeatureCollection = response.body()

    return featureCollection
}
