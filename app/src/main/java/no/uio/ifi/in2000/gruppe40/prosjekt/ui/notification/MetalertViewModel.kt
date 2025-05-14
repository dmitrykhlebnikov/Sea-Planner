package no.uio.ifi.in2000.gruppe40.prosjekt.ui.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.Feature
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.MetalertRetrofit

class MetalertViewModel : ViewModel() {

    // StateFlow for å eksponere listen over varsler til UI
    private val _notifications = MutableStateFlow<List<Feature>>(emptyList())
    val notifications: StateFlow<List<Feature>> = _notifications

    init {
        fetchAlerts()  // Hent data når ViewModel-en opprettes
    }

    private fun fetchAlerts() {
        viewModelScope.launch {
            try {
                // Kall API-et for å hente varsler
                val result = MetalertRetrofit.api.getMetalerts()

                // Oppdater _notifications med listen over features
                _notifications.value = result.features
            } catch (e: Exception) {
                e.printStackTrace()  // Logg eventuelle feil
            }
        }
    }
}