package id.ac.itera.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.laporkampus.data.DriverFactory

fun MainViewController() = ComposeUIViewController { App(DriverFactory()) }