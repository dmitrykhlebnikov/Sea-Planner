package no.uio.ifi.in2000.gruppe40.prosjekt.model.weather

import java.util.Calendar

class GribList(
    val nRecords: Int,
    val refDates: List<Calendar>,
    val forecastDates: List<Calendar>,
    val params: List<String>,
    val centreIds: IntArray?,
    val processIds: IntArray?
) {

    override fun toString(): String {
        val refDatesStr = refDates.joinToString(", ") { it.time.toString() }
        val forecastDatesStr = forecastDates.joinToString(", ") { it.time.toString() }
        val paramsStr = params.joinToString(", ")
        val centreIdsStr = centreIds?.joinToString(", ") ?: "null"
        val processIdsStr = processIds?.joinToString(", ") ?: "null"

        return "Wind(nRecords=$nRecords \n" +
                " refDates=[$refDatesStr] \n" +
                " forecastDates=[$forecastDatesStr] \n" +
                " params=[$paramsStr] \n" +
                " centreIds=[$centreIdsStr] \n" +
                " processIds=[$processIdsStr])"
    }
}