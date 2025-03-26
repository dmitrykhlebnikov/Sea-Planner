package no.uio.ifi.in2000.gruppe40.prosjekt
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val mapScreen = MapScreen(this)
        mapScreen.setupMap()
    }
}



