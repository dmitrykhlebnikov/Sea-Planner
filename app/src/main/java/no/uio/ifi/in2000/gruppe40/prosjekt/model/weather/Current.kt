package no.uio.ifi.in2000.gruppe40.prosjekt.model.weather

import mt.edu.um.cf2.jgribx.GribFile
import java.util.Calendar
import kotlin.math.atan2
import kotlin.math.sqrt

class Current(
    val gribFile: GribFile
) {
    // Dato: relativt til gribfil, typisk denne dagen + et par i fremtiden
    // Ltvid: BARE UOGRD og VOGRD!!!! f.eks UOGRD/VOGRD eller UOGRD/VOGRD:10, men må være UOGRD eller VOGRD
    // Koordinater mellom lat: 58.9 to 60.0; lon: 9.8 to 11.2  (dx 0.05)
    // returnerer fart i 2 retninger, utifra den kan vi kalkulere direction og fart

    fun getCurrentUComponent(forecastDate: Calendar, ltvid: String, latitude: Double, longitude: Double): Double {
        val parameterCode = "UOGRD"
        val gribRecord = gribFile.getRecord(forecastDate, parameterCode, ltvid)
        val uComponent = gribRecord.getValue(latitude, longitude)

        return uComponent
    }

    fun getCurrentVComponent(forecastDate: Calendar, ltvid: String, latitude: Double, longitude: Double): Double {
        val parameterCode = "VOGRD"
        val gribRecord = gribFile.getRecord(forecastDate, parameterCode, ltvid)
        val vComponent = gribRecord.getValue(latitude, longitude)

        return vComponent
    }

    fun getCurrentSpeed(forecastDate: Calendar, ltvid: String, latitude: Double, longitude: Double): Double {
        val uComponent = getCurrentUComponent(forecastDate, ltvid, latitude, longitude)
        val vComponent = getCurrentVComponent(forecastDate, ltvid, latitude, longitude)

        return sqrt(uComponent * uComponent + vComponent * vComponent)
    }

    fun getCurrentDirection(forecastDate: Calendar, ltvid: String, latitude: Double, longitude: Double): Double {
        val uComponent = getCurrentUComponent(forecastDate, ltvid, latitude, longitude)
        val vComponent = getCurrentVComponent(forecastDate, ltvid, latitude, longitude)

        return atan2(uComponent, vComponent)
    }

}