package id.ac.itera.laporkampus.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** DTO representasi data laporan dari server (memetakan kunci title/body JSONPlaceholder ke judul/lokasi). */
@Serializable
data class LaporanDto(
    val id: Int,
    @SerialName("title") val judul: String,
    @SerialName("body") val lokasi: String,
    val status: String = "Baru",
    val petugas: String? = null,
    val catatan: String? = null,
)

/** DTO payload untuk mengirim laporan baru ke server tanpa field id. */
@Serializable
data class LaporanBaruDto(
    @SerialName("title") val judul: String,
    @SerialName("body") val lokasi: String,
)
