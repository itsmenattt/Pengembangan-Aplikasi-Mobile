package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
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

/** Menerjemahkan DTO kiriman server menjadi model [Laporan] milik aplikasi. */
fun LaporanDto.keLaporan() = Laporan(
    id = id,
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        else -> StatusLaporan.Baru
    },
)
