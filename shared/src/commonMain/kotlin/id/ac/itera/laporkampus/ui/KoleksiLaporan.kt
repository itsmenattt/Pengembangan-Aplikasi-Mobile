package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan

/** Menyaring laporan yang belum berstatus Selesai lalu mengurutkan id terbaru di atas tanpa mengubah daftar asli. */
fun saringBelumSelesaiTerbaru(semua: List<Laporan>): List<Laporan> =
    semua.filter { it.status !is StatusLaporan.Selesai }
        .sortedByDescending { it.id }

/** Menghasilkan daftar contoh sebanyak [jumlah] laporan untuk menguji performa daftar panjang. */
fun buatLaporanBanyak(jumlah: Int = 200): List<Laporan> =
    List(jumlah) { indeks ->
        val id = indeks + 1
        val status = when (indeks % 4) {
            0 -> StatusLaporan.Baru
            1 -> StatusLaporan.Diproses("Pak Joko")
            2 -> StatusLaporan.Selesai("Sudah diperbaiki")
            else -> StatusLaporan.Ditolak("Laporan duplikat")
        }
        Laporan(
            id = id,
            judul = "Laporan ke-$id",
            lokasi = "GKU ${indeks % 3 + 1}",
            fotoUrl = null,
            status = status,
        )
    }

/** Menjalankan [aksi] sebanyak [kali] kali dengan indeks 1..kali sebagai contoh fungsi orde tinggi. */
fun ulangi(kali: Int, aksi: (Int) -> Unit) {
    for (i in 1..kali) {
        aksi(i)
    }
}
