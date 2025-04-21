package no.uio.ifi.in2000.gruppe40.prosjekt.data.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/*
class MarkerRepository {
    //private val _markers = MutableStateFlow<List<InteractableMarkers>>(emptyList())
    //val markers: StateFlow<List<InteractableMarkers>> = _markers
    private val _markers = mutableStateListOf<InteractableMarkers>()
    val markers: List<InteractableMarkers> get() = _markers

    fun leggTil(mark: InteractableMarkers) {
        _markers.add(mark)
    }
    /*
    fun leggTilMarker(marker: InteractableMarkers) {
        _markers.value = _markers.value + marker
    }
    fun fjernMarker(marker: InteractableMarkers) {
        _markers.value = _markers.value - marker
    }
    fun oppdaterMarker(marker: InteractableMarkers) {
        _markers.value = _markers.value.map {
            if (it.id == marker.id) marker else it
        }
    }

    fun slettAlle() {
        _markers.value = emptyList()
    }
    fun settMarker(nyListe: List<InteractableMarkers>) {
        _markers.value = nyListe
    }
*/

}

 */
 object MarkerRepository{

    //private val _markers = mutableStateListOf<InteractableMarkers>()
    //val markers: List<InteractableMarkers> get() = _markers
    private val _markers = MutableStateFlow<List<InteractableMarkers>>(emptyList())
    val markers: StateFlow<List<InteractableMarkers>> = _markers
    private var counter = 1

    fun leggTil(mark: InteractableMarkers) {
        //_markers.add(mark)
        val nyMarker = mark.copy(id = counter, name = "Marker_${counter}")
        _markers.value = _markers.value + mark
        counter++
    }

    fun fjern(mark: InteractableMarkers) {
        //_markers.remove(mark)
        _markers.value = _markers.value - mark
    }

    fun fjernAlle() {
        //_markers.clear()
        _markers.value = emptyList()
        counter = 1
    }
}