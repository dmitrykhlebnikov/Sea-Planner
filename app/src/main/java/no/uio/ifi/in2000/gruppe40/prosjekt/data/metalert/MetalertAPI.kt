package no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert

import retrofit2.http.GET
import retrofit2.http.Query

//creates an interface which consists of a GET request, a function to return "geographicDomain"
interface MetalertAPI {
    @GET("current.json")
    suspend fun getMetalerts(
        @Query("geographicDomain") domain: String = "marine"
    ): MetalertResponse
}