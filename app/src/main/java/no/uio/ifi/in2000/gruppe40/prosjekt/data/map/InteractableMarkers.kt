package no.uio.ifi.in2000.gruppe40.prosjekt.data.map

import com.google.android.gms.maps.model.LatLng

data class InteractableMarkers (
    val id: Int,
    val position: LatLng,
    var name: String
    )