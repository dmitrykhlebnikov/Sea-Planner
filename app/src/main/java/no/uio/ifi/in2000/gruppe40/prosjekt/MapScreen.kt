package no.uio.ifi.in2000.gruppe40.prosjekt

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng

class MapScreen(private val activity: AppCompatActivity) : OnMapReadyCallback {
    private lateinit var map: GoogleMap

    fun setupMap() {
        val options = GoogleMapOptions().mapId("f76a3359b8f9f0dd")
        val mapFragment = SupportMapFragment.newInstance(options)

        activity.supportFragmentManager.beginTransaction()
            .replace(R.id.map_fragment, mapFragment)
            .commit()

        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(kart: GoogleMap) {
        map = kart
        val bergen = LatLng(60.405892, 5.273913)
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(bergen, 12f))
    }
}