package no.uio.ifi.in2000.gruppe40.prosjekt.ui.home

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.gruppe40.prosjekt.data.grib.GribRepository
import okhttp3.Route

class HomeScreenViewModel : ViewModel() {
    private val _gribRepositoryState = MutableStateFlow(GribRepository())
    val gribRepositoryState: StateFlow<GribRepository> = _gribRepositoryState.asStateFlow()

    private val _searchMode = MutableStateFlow(false)
    val searchMode: StateFlow<Boolean> = _searchMode.asStateFlow()

    var lowerValue = mutableStateOf(0f)
        private set

    var upperValue = mutableStateOf(10f)
        private set

    fun updateRange(lower: Float, upper: Float) {
        lowerValue.value = lower
        upperValue.value = upper
    }

    fun toggleSearchMode() {
        _searchMode.value = !_searchMode.value
    }

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun setLoading(value: Boolean) {
        _isLoading.value = value
    }

    /*
    fun navigateLoading(navController: NavController, route: String) {
        setLoading(true)
        viewModelScope.launch {
            delay(150)
            navController.navigate(route)
            delay(300)
            setLoading(false)
        }
    }*/

    init {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val gribRepository = GribRepository()
                gribRepository.createRepository()
                _gribRepositoryState.value = gribRepository
            } finally {
                _isLoading.value = false
            }
        }
    }
}