package id.ac.itera.laporkampus

actual fun namaPerangkat(): String =
    System.getProperty("os.name") ?: "Desktop JVM"
