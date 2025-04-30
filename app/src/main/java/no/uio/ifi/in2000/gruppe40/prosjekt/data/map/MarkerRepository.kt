package no.uio.ifi.in2000.gruppe40.prosjekt.data.map

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

 object MarkerRepository{

    private val _markers = MutableStateFlow<List<InteractableMarkers>>(emptyList())
    val markers: StateFlow<List<InteractableMarkers>> = _markers
    private var counter = 1

    fun addMarker(mark: InteractableMarkers) {
        val newMarker = mark.copy(id = counter, name = "Marker_${counter}")
        _markers.value = _markers.value + mark
        counter++
    }

    fun removeMarker(mark: InteractableMarkers) {
        _markers.value = _markers.value - mark
    }

    fun removeAllMarkers() {
        _markers.value = emptyList()
        counter = 1
    }
}