package no.uio.ifi.in2000.gruppe40.prosjekt

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.compose.ui.platform.AndroidUiDispatcher.Companion.Main
import junit.framework.Assert.assertEquals
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.gruppe40.prosjekt.data.boat.BoatRepository
import no.uio.ifi.in2000.gruppe40.prosjekt.data.grib.GribRepository
import no.uio.ifi.in2000.gruppe40.prosjekt.data.grib.deserializeList
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.InstantDetails
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.Next1Hours
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.Properties
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.Summary
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.TimeSeries
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.WeatherData
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.WeatherDetails
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.WeatherInstanceRF
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.WeatherRepository
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.WeatherResponse
import no.uio.ifi.in2000.gruppe40.prosjekt.data.weather.weatherAPI
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.ApiEnum
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Current
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Waves
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Wind
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

import java.util.Calendar

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun testWeather() {
        val area = ApiEnum.OsloWaves
        val weatherfile = deserializeList(area)
        println(weatherfile)
    }

    @Test
    fun testOsloComponents() {
        runBlocking {
            val repository = GribRepository()
            repository.createRepository()
            val osloList = repository.osloList

            val osloCurrent: Current = osloList.get(0) as Current
            val osloWeather: Wind = osloList.get(1) as Wind
            val osloWaves: Waves = osloList.get(2) as Waves

            val todayDateAndTime: Calendar = Calendar.getInstance()
            // format -> val forecastDate: Calendar = GregorianCalendar(2025, Calendar.MARCH, 29);

            val latitude = 59.8821325 //lat: 58.9 to 60.0  (dy 0.05)
            val longitude = 10.6836449 // lon: 9.8 to 11.2  (dx 0.05)

            println(osloCurrent.getCurrentUComponent(todayDateAndTime, "DBSL", latitude, longitude))
            println(osloCurrent.getCurrentVComponent(todayDateAndTime, "DBSL", latitude, longitude))

            println(osloWaves.getWaveHeight(todayDateAndTime, "TGL", latitude, longitude))

            println(
                osloWeather.getTotalPrecipitation(
                    todayDateAndTime,
                    "TGL:0",
                    latitude,
                    longitude
                )
            )
            println(osloWeather.getWindUComponent(todayDateAndTime, "TGL", latitude, longitude))
            println(osloWeather.getWindVComponent(todayDateAndTime, "TGL", latitude, longitude))
        }
    }

    @Test
    fun testOsloData() {
        runBlocking {
            val repository = GribRepository()
            repository.createRepository()
            val osloList = repository.osloList

            val osloCurrent: Current = osloList.get(0) as Current
            val osloWeather: Wind = osloList.get(1) as Wind
            val osloWaves: Waves = osloList.get(2) as Waves

            val todayDateAndTime: Calendar = Calendar.getInstance()
            // format -> val forecastDate: Calendar = GregorianCalendar(2025, Calendar.MARCH, 29);

            val latitude = 58.9 //lat: 58.9 to 60.0  (dy 0.05)
            val longitude = 10.6 // lon: 9.8 to 11.2  (dx 0.05)

            val currentSpeed =
                osloCurrent.getCurrentSpeed(todayDateAndTime, "DBSL:3", latitude, longitude)
            val currentDirection =
                osloCurrent.getCurrentDirection(todayDateAndTime, "DBSL:3", latitude, longitude)
            println("Current Speed: $currentSpeed m/s")
            println("Current Direction: $currentDirection o'")

            val waveHeight = osloWaves.getWaveHeight(todayDateAndTime, "TGL", latitude, longitude)
            println("Wave height $waveHeight m")

            val windSpeed = osloWeather.getWindSpeed(todayDateAndTime, "TGL", latitude, longitude)
            val windDirection =
                osloWeather.getWindDirection(todayDateAndTime, "TGL", latitude, longitude)
            println("Wind Speed: $windSpeed m/s")
            println("Wind Direction: $windDirection o'")
        }
    }

    @Test
    fun testWestNorData() {
        runBlocking {
            val repository = GribRepository()
            repository.createRepository()
            val westNorList = repository.westNorList

            val westNorCurrent: Current = westNorList.get(0) as Current
            val westNorWeather: Wind = westNorList.get(1) as Wind
            val westNorWaves: Waves = westNorList.get(2) as Waves

            val todayDateAndTime: Calendar = Calendar.getInstance()
            // format -> val forecastDate: Calendar = GregorianCalendar(2025, Calendar.MARCH, 29);

            val latitude = 58.9 //lat: 58.9 to 60.0  (dy 0.05)
            val longitude = 10.6 // lon: 9.8 to 11.2  (dx 0.05)

            val currentSpeed =
                westNorCurrent.getCurrentSpeed(todayDateAndTime, "DBSL:3", latitude, longitude)
            val currentDirection =
                westNorCurrent.getCurrentDirection(todayDateAndTime, "DBSL:3", latitude, longitude)
            println("Current Speed: $currentSpeed m/s")
            println("Current Direction: $currentDirection o'")

            val waveHeight = westNorWaves.getWaveHeight(todayDateAndTime, "TGL", latitude, longitude)
            println("Wave height $waveHeight m")

            val windSpeed = westNorWeather.getWindSpeed(todayDateAndTime, "TGL", latitude, longitude)
            val windDirection =
                westNorWeather.getWindDirection(todayDateAndTime, "TGL", latitude, longitude)
            println("Wind Speed: $windSpeed m/s")
            println("Wind Direction: $windDirection o'")
        }
    }

    @Test
    fun boatApiTest() {
        runBlocking {
            val repository = BoatRepository()
            repository.createRepository()

            println(repository.getBoatList())
        }
    }

}

class WeatherResponseTest {

    @Test
    fun testWeatherDetails() {
        val currentTime = ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

        val response = WeatherResponse(
            properties = Properties(
                timeseries = listOf(
                    TimeSeries(
                        time = currentTime,
                        data = WeatherData(
                            instant = InstantDetails(
                                details = WeatherDetails(
                                    air_temperature = 14.5,
                                    wind_speed = 5.2,
                                    wind_from_direction = 180.0
                                )
                            ),
                            next_1_hours = Next1Hours(
                                summary = Summary(
                                    symbol_code = "rainshowers_day"
                                )
                            )
                        )
                    )
                )
            )
        )

        val first = response.properties.timeseries.first()

        assertEquals(14.5, first.data.instant.details.air_temperature)
        assertEquals(5.2, first.data.instant.details.wind_speed)
        assertEquals(180.0, first.data.instant.details.wind_from_direction)
        assertEquals("rainshowers_day", first.data.next_1_hours?.summary?.symbol_code)
    }


}