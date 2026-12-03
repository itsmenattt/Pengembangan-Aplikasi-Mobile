package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/** Sumber data tiruan (fake) untuk unit test dan UI test agar cepat, bisa diatur gagal, dan bisa diperiksa. */
class SumberUji(awal: List<Laporan> = emptyList()) : Sumber<Laporan> {
    val terkirim = mutableListOf<Laporan>()
    private val daftar = MutableStateFlow(awal)
    var gagal = false

    override suspend fun semua(): List<Laporan> {
        if (gagal) error("internet kampus mati")
        return daftar.value.toList()
    }

    override suspend fun ambil(id: Int): Laporan =
        (terkirim + daftar.value).first { it.id == id }

    override fun pantau(id: Int): Flow<Laporan> =
        flowOf((terkirim + daftar.value).first { it.id == id })

    override suspend fun kirim(baru: Laporan): Laporan {
        if (gagal) error("internet kampus mati")
        val hasil = baru.copy(id = terkirim.size + 1)
        terkirim += hasil
        daftar.value = daftar.value + hasil
        return hasil
    }
}
