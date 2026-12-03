package id.ac.itera.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.platform.PemberitahuIos
import id.ac.itera.laporkampus.platform.PenyediaLokasiIos

fun MainViewController() = ComposeUIViewController {
    App(DriverFactory(), PemberitahuIos(), PenyediaLokasiIos())
}