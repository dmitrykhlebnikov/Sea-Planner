package no.uio.ifi.in2000.gruppe40.prosjekt.model.weather

import mt.edu.um.cf2.jgribx.GribFile
import java.util.Calendar

class Waves(
    val gribFile: GribFile
) {
    // Dato: relativt til gribfil, typisk denne dagen + et par i fremtiden
    // Ltvid: BARE TGL!!!! f.eks TGL eller TGL:10, men må være TGL
    // Koordinater mellom lat: 58.9 to 60.0; lon: 9.8 to 11.2  (dx 0.05)
    // returnerer Significant height of combined wind waves and swell
    fun getWaveHeight(forecastDate: Calendar, ltvid: String, latitude: Double, longitude: Double): Double {
        val parameterCode = "HTSGW"
        val gribrecord = gribFile.getRecord(forecastDate, parameterCode, ltvid)
        val waveHeight = gribrecord.getValue(latitude, longitude)

        return waveHeight
    }
}