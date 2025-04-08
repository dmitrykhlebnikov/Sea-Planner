package no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert

import retrofit2.http.GET

interface MetalertApi {
    @GET("current.json")
    suspend fun getMetalerts(): MetalertResponse
}