package id.ac.itera.laporkampus.domain

import id.ac.itera.laporkampus.platform.Koordinat
import kotlin.math.pow

/** Peta koordinat contoh gedung kampus untuk perhitungan [gedungTerdekat] di commonMain. */
val daftarGedungContoh: Map<String, Koordinat> = mapOf(
    "GKU 1" to Koordinat(1.0, 1.0),
    "GKU 2" to Koordinat(1.0, 3.0),
    "Labtek 1" to Koordinat(4.0, 1.0),
)

/** Menghitung gedung terdekat dari [posisi] berdasarkan selisih kuadrat lintang dan bujur. */
fun gedungTerdekat(posisi: Koordinat, gedung: Map<String, Koordinat>): String? =
    gedung.minByOrNull { (_, g) ->
        (g.lat - posisi.lat).pow(2) + (g.lon - posisi.lon).pow(2)
    }?.key
