package id.ac.itera.laporkampus.nav

import kotlinx.serialization.Serializable

/** Lima rute bertipe untuk navigasi utama aplikasi LaporKampus. */
@Serializable object RuteBeranda

/** Rute layar detail yang membawa identitas [id] laporan yang dipilih. */
@Serializable data class RuteDetail(val id: Int)

/** Rute layar form pengiriman laporan baru. */
@Serializable object RuteForm

/** Rute tab Asisten kampus. */
@Serializable object RuteAsisten

/** Rute tab Profil pelapor. */
@Serializable object RuteProfil
