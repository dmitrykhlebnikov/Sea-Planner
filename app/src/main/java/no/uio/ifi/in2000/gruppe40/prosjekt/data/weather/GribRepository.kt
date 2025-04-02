package no.uio.ifi.in2000.gruppe40.prosjekt.data.weather

import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.ApiEnum
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.Current
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.Waves
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.Wind

class GribRepository {
    val osloCurrent = Current(pullGribFromApi(ApiEnum.OsloCurrent))
    val osloWind = Wind(pullGribFromApi(ApiEnum.OsloWeather))
    val osloWaves = Waves(pullGribFromApi(ApiEnum.OsloWaves))

    val westNorCurrent = deserializeList(ApiEnum.WestCurrent)
    val westNorWeather = deserializeList(ApiEnum.WestWeather)
    val westNorWaves = deserializeList(ApiEnum.WestWaves)


    fun getOsloList(): List<Any> {
        val osloList: List<Any> = listOf(osloCurrent, osloWind, osloWaves)
        return osloList
    }


    fun getWestNorList(): List<Any> {
        val westNorList: List<Any> = listOf(westNorCurrent, westNorWeather, westNorWaves)
        return westNorList
    }
}
