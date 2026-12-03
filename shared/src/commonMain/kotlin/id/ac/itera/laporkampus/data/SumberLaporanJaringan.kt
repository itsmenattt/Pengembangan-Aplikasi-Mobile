package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Implementasi repository jaringan [Sumber] yang mengambil dan mengirim laporan melalui [LaporanApi]. */
class SumberLaporanJaringan(private val api: LaporanApi) : Sumber<Laporan> {
    override suspend fun semua(): List<Laporan> =
        api.semua().map { it.keLaporan() }

    override suspend fun ambil(id: Int): Laporan =
        api.ambil(id).keLaporan()

    override fun pantau(id: Int): Flow<Laporan> = flow {
        emit(ambil(id))
    }

    override suspend fun kirim(baru: Laporan): Laporan =
        api.kirim(LaporanBaruDto(baru.judul, baru.lokasi)).keLaporan()
}
