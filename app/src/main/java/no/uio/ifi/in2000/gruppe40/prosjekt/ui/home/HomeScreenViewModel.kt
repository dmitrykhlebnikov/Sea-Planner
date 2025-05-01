package no.uio.ifi.in2000.gruppe40.prosjekt.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.gruppe40.prosjekt.data.grib.GribRepository

class HomeScreenViewModel : ViewModel() {
    private val _gribRepositoryState = MutableStateFlow(GribRepository())
    val gribRepositoryState: StateFlow<GribRepository> = _gribRepositoryState.asStateFlow()

    init {
        viewModelScope.launch {
            val gribRepository = GribRepository()
            gribRepository.createRepository()
            _gribRepositoryState.value = gribRepository
        }
    }
}