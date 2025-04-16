package no.uio.ifi.in2000.gruppe40.prosjekt.data.weather

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object WeatherInstanceRF {
    private const val BASE_URL = "https://api.met.no"

    val api: weatherAPI by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .header("User-Agent", "in2000-vaerkart/1.0 daniegul@uio.no")
                            .build()
                        chain.proceed(request)
                    }
                    .build()
            )
            .build()
            .create(weatherAPI::class.java)

    }
}