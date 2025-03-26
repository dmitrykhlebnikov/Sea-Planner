package no.uio.ifi.in2000.gruppe40.prosjekt
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.google.android.gms.maps.CameraUpdate
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng

class MainActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var map: GoogleMap
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setter MapId som skal referere til et kartstil
        val options = GoogleMapOptions().mapId("f76a3359b8f9f0dd")

        //en del av kartet?
        //val mapFragment = supportFragmentManager.findFragmentById(R.id.map_fragment) as? SupportMapFragment

        val mapFragment = SupportMapFragment.newInstance(options)

        supportFragmentManager.beginTransaction()
            .replace(R.id.map_fragment, mapFragment)
            .commit()

        //selvet kartet uten noe greier
        setContentView(R.layout.activity_main)


        //asynkronisk henting av kartet
        mapFragment?.getMapAsync(this)
    }
    override fun onMapReady(kart: GoogleMap) {
        //setter lateinit var lik parameteret
        map = kart



        val bergen = LatLng(60.405892, 5.273913)
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(bergen,12f))
    }
}



