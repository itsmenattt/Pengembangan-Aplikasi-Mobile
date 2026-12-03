package id.ac.itera.laporkampus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.platform.PemberitahuAndroid
import id.ac.itera.laporkampus.platform.PenyediaLokasiAndroid
import id.ac.itera.laporkampus.platform.buatKanalNotifikasi

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        buatKanalNotifikasi(applicationContext)
        val driverFactory = DriverFactory(applicationContext)
        val pemberitahu = PemberitahuAndroid(applicationContext)
        val penyediaLokasi = PenyediaLokasiAndroid(applicationContext)
        val geminiApiKey = BuildConfig.GEMINI_API_KEY
        setContent {
            App(driverFactory, pemberitahu, penyediaLokasi, geminiApiKey)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    val ctx = LocalContext.current
    App(DriverFactory(ctx), PemberitahuAndroid(ctx), PenyediaLokasiAndroid(ctx))
}