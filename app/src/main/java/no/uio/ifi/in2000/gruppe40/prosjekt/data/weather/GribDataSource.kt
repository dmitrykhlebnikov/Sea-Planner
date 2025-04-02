package no.uio.ifi.in2000.gruppe40.prosjekt.data.weather

import mt.edu.um.cf2.jgribx.GribFile
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.ApiEnum
import no.uio.ifi.in2000.gruppe40.prosjekt.model.weather.GribList
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar


fun pullGribFromApi(area: ApiEnum): GribFile {

    val areas = mapOf(
        ApiEnum.OsloWeather to "https://api.met.no/weatherapi/gribfiles/1.1/?area=oslofjord&content=weather",
        ApiEnum.OsloCurrent to "https://api.met.no/weatherapi/gribfiles/1.1/?area=oslofjord&content=current",
        ApiEnum.OsloWaves to "https://api.met.no/weatherapi/gribfiles/1.1/?area=oslofjord&content=waves",

        ApiEnum.WestWeather to "https://api.met.no/weatherapi/gribfiles/1.1/?area=west_norway&content=weather",
        ApiEnum.WestCurrent to "https://api.met.no/weatherapi/gribfiles/1.1/?area=west_norway&content=current",
        ApiEnum.WestWaves to "https://api.met.no/weatherapi/gribfiles/1.1/?area=west_norway&content=waves"
    )

    val url = URL(areas[area])
    var connection: HttpURLConnection? = null


    connection = url.openConnection() as HttpURLConnection
    connection.requestMethod = "GET"
    connection.setRequestProperty("User-Agent","dmitrykh@ulrik.uio.no")

    // Get the input stream from the connection
    val inputStream = connection.inputStream

    // Open an output stream to save the file
    val fileOutputStream = FileOutputStream("oslofjord.grb")

    // Buffer to hold data while reading
    val buffer = ByteArray(4096)
    var bytesRead: Int

    // Read data into buffer and write it to the output stream
    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
        fileOutputStream.write(buffer, 0, bytesRead)
    }

    // Close streams
    fileOutputStream.close()
    inputStream.close()

    println("File downloaded successfully!")

    val gribFile = GribFile("oslofjord.grb")

    val file = File("oslofjord.grb")
    file.delete()

    return gribFile
}

fun deserializeList(area: ApiEnum): GribList {
    val gribFile = pullGribFromApi(area)

    // Get info
    val nRecords: Int = gribFile.recordCount
    val refDates: List<Calendar> = gribFile.referenceTimes
    val forecastDates: List<Calendar> = gribFile.forecastTimes
    val params: List<String>  = gribFile.parameterCodes
    val centreIds: IntArray? = gribFile.centreIDs
    val processIds: IntArray? = gribFile.processIDs

    val gribList = GribList(nRecords, refDates, forecastDates, params, centreIds, processIds)

    return gribList
}