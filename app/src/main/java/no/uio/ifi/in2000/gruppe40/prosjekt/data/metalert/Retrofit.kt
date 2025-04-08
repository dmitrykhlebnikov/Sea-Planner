package no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://api.met.no/weatherapi/metalerts/2.0/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)  // Forbindelsestid
        .writeTimeout(30, TimeUnit.SECONDS)    // Skrivetid
        .readTimeout(30, TimeUnit.SECONDS)     // Lestid
        .build()

    val api: MetalertApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(MetalertApi::class.java)
    }
}

