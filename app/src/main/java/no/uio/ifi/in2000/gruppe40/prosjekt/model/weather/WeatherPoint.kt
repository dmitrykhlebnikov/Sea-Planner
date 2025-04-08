package no.uio.ifi.in2000.gruppe40.prosjekt.model.weather

import com.google.android.gms.maps.model.LatLng

data class WeatherPoint(val latLng: LatLng, val value: Double)