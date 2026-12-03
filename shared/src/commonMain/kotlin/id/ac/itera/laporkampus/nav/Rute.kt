package id.ac.itera.laporkampus.nav

import kotlinx.serialization.Serializable

/** Lima rute bertipe untuk navigasi utama aplikasi LaporKampus. */
@Serializable object RuteBeranda

/** Rute layar detail yang membawa identitas [id] laporan yang dipilih. */
@Serializable data class RuteDetail(val id: Int)

/** Rute layar form pengiriman laporan baru dengan isian awal opsional dari Asisten AI. */
@Serializable
data class RuteForm(
    val kategori: String = "",
    val lokasi: String = "",
    val urgensi: String = "",
    val deskripsi: String = "",
)

/** Rute tab Asisten kampus. */
@Serializable object RuteAsisten

/** Rute tab Profil pelapor. */
@Serializable object RuteProfil
