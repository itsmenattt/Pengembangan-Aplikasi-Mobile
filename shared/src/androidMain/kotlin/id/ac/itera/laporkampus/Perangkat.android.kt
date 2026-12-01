package id.ac.itera.laporkampus

import android.os.Build

actual fun namaPerangkat(): String =
    "${Build.MANUFACTURER} ${Build.MODEL}".trim()
