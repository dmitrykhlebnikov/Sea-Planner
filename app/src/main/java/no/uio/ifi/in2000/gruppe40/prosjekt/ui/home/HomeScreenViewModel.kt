package no.uio.ifi.in2000.gruppe40.prosjekt.ui.home

import androidx.compose.runtime.mutableStateOf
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

    private val _searchMode = MutableStateFlow(false)
    val searchMode: StateFlow<Boolean> = _searchMode.asStateFlow()

    var lowerValue = mutableStateOf(0f)
        private set

    var upperValue = mutableStateOf(100f)
        private set

    fun updateRange(lower: Float, upper: Float) {
        lowerValue.value = lower
        upperValue.value = upper
    }

    fun toggleSearchMode() {
        _searchMode.value = !_searchMode.value
    }
    init {
        viewModelScope.launch {
            val gribRepository = GribRepository()
            gribRepository.createRepository()
            _gribRepositoryState.value = gribRepository
        }
    }
}