package id.ac.itera.laporkampus

expect fun namaPlatform(): String

fun sapaan(): String =
    "LaporKampus berjalan di ${namaPlatform()}"
