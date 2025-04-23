package no.uio.ifi.in2000.gruppe40.prosjekt.data.map

import android.content.Context
import android.location.Geocoder
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale


//henter koordinater basert på brukerens input på søkefeltet

    suspend fun hentLatLngFraSted(stedet: String, context: Context): LatLng? {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val adresser = geocoder.getFromLocationName(stedet, 1)
                if (adresser != null && adresser.isNotEmpty()) {
                    val adresse = adresser[0]
                    LatLng(adresse.latitude, adresse.longitude)
                } else {
                    null
                }
            } catch (e: Exception) {
                Log.e("Geokoding", "Feil ved geokoding: ${e.message}")
                null
            }
        }
    }