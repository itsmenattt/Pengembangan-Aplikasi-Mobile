package id.ac.itera.laporkampus

import platform.UIKit.UIDevice

actual fun namaPlatform(): String =
    UIDevice.currentDevice.systemName()
