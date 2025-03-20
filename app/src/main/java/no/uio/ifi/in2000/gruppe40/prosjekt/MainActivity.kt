package no.uio.ifi.in2000.gruppe40.prosjekt
/*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.theme.Gruppe_40_prosjektTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Gruppe_40_prosjektTheme {
                AppBar()
            }
        }
    }
}

@Composable
fun AppBar(modifier: Modifier = Modifier){
    Scaffold(
        bottomBar = {
            BottomAppBar(
                containerColor = Color(0xFF87CEEB)
            ){
                BottomBarContent()
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text("Lakers in 5", fontSize = 24.sp)
        }
    }
}

@Composable
fun BottomBarContent(){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        BottomBarButton(R.drawable.day_partial_cloud, onClick = { /* Handle Profile click */ })
        BottomBarButton(R.drawable.home_removebg_preview, onClick = { /* Handle Profile click */ })
        BottomBarButton(R.drawable.warning , onClick = { /* Handle Profile click */ })
    }
}


@Composable
fun BottomBarButton(iconRes: Int, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color(0xFF87CEEB), shape = RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 16.dp)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = "ikoner",
            modifier = Modifier.size(36.dp)
        )
    }
}
 */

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



