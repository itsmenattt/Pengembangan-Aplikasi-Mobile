package id.ac.itera.laporkampus

import platform.UIKit.UIDevice

actual fun namaPerangkat(): String =
    UIDevice.currentDevice.model
