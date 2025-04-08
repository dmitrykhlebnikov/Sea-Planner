package no.uio.ifi.in2000.gruppe40.prosjekt.data.grib

import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.ApiEnum
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Current
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Waves
import no.uio.ifi.in2000.gruppe40.prosjekt.model.grib.Wind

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
