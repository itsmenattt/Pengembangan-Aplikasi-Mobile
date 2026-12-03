package id.ac.itera.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.platform.PemberitahuDesktop
import id.ac.itera.laporkampus.platform.PenyediaLokasiDesktop

fun main() = application {
    val driverFactory = DriverFactory()
    val pemberitahu = PemberitahuDesktop()
    val penyediaLokasi = PenyediaLokasiDesktop()
    val geminiApiKey = System.getenv("GEMINI_API_KEY").orEmpty()
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus",
    ) {
        App(driverFactory, pemberitahu, penyediaLokasi, geminiApiKey)
    }
}