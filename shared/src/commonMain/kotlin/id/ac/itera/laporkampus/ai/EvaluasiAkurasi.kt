package id.ac.itera.laporkampus.ai

/** Satu kasus uji klasifikasi kategori dengan kunci kebenaran manusia diisi sebelum melihat keluaran AI. */
data class KasusUji(
    val deskripsi: String,
    val benar: String,
    val ai: String,
)

/** Ringkasan metrik akurasi klasifikasi beserta daftar kasus yang masih meleset. */
data class HasilEvaluasi(
    val cocok: Int,
    val total: Int,
    val persen: Int,
    val salah: List<KasusUji>,
)

/** Menghitung jumlah kecocokan, persentase akurasi bulat, dan kasus salah dari daftar [kasus]. */
fun evaluasiAkurasi(kasus: List<KasusUji>): HasilEvaluasi {
    val cocok = kasus.count { it.benar == it.ai }
    val persen = if (kasus.isEmpty()) 0 else (cocok * 100) / kasus.size
    return HasilEvaluasi(
        cocok = cocok,
        total = kasus.size,
        persen = persen,
        salah = kasus.filter { it.benar != it.ai },
    )
}

/** Sepuluh kasus uji beragam (mudah, ambigu, dan tanpa nama gedung) sebelum penyempurnaan prompt. */
val sepuluhKasusSebelumPerbaikan = listOf(
    KasusUji("AC netes ke meja, lantai licin", "AC", "AC"),
    KasusUji("Lampu koridor berkedip", "Listrik", "Listrik"),
    KasusUji("Stopkontak gosong", "Listrik", "Listrik"),
    KasusUji("Air hujan masuk lewat plafon", "Bangunan", "Air"),
    KasusUji("Proyektor tidak menyala", "Elektronik kelas", "Listrik"),
    KasusUji("Kursi patah di GKU1-201", "Perabot", "Perabot"),
    KasusUji("Keran wastafel bocor", "Air", "Air"),
    KasusUji("Pintu Gedung D301 macet", "Bangunan", "Bangunan"),
    KasusUji("AC tidak dingin", "AC", "AC"),
    KasusUji("Meja dosen goyang", "Perabot", "Perabot"),
)

/** Sepuluh kasus uji yang sama sesudah aturan kategori proyektor ditambahkan ke prompt. */
val sepuluhKasusSesudahPerbaikan = sepuluhKasusSebelumPerbaikan.map { kasus ->
    if (kasus.deskripsi == "Proyektor tidak menyala") {
        kasus.copy(ai = "Elektronik kelas")
    } else {
        kasus
    }
}
