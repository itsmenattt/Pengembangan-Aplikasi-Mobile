package id.ac.itera.laporkampus.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.db.LaporanEntity
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** Menerjemahkan baris database SQLDelight [LaporanEntity] menjadi model domain [Laporan]. */
fun LaporanEntity.keLaporan() = Laporan(
    id = id.toInt(),
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai("")
        else -> StatusLaporan.Baru
    },
)

/** Mengamati seluruh laporan di database lokal sebagai [Flow] dengan urutan id terbaru di atas. */
fun pantauSemua(db: LaporKampusDb): Flow<List<Laporan>> =
    db.laporanQueries.semua()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { daftar -> daftar.map { it.keLaporan() } }

/** Daftar laporan bawaan LaporKampus dengan nama gedung kampus nyata agar tidak menampilkan teks acak server contoh. */
val daftarLaporanKampusBawaan: List<LaporanDto> = listOf(
    LaporanDto(10, "Proyektor mati", "GKU2-201", "Baru"),
    LaporanDto(9, "AC tidak dingin", "Gedung D301", "Diproses", petugas = "Pak Joko"),
    LaporanDto(8, "Stopkontak longgar", "GKU1-108", "Baru"),
    LaporanDto(7, "Pintu kelas sulit dikunci", "Gedung D204", "Diproses", petugas = "Bu Sari"),
    LaporanDto(6, "Keran wastafel bocor", "Perpustakaan Lt. 1", "Selesai"),
    LaporanDto(5, "Lampu koridor berkedip", "Labtek 1 Lt. 2", "Diproses", petugas = "Pak Budi"),
    LaporanDto(4, "Kursi kuliah patah", "Labtek 3-203", "Baru"),
    LaporanDto(3, "Kipas angin berisik", "GKU1-201", "Selesai"),
    LaporanDto(2, "AC menetes ke meja dosen", "GKU2-305", "Baru"),
    LaporanDto(1, "Papan tulis bernoda permanen", "Gedung C110", "Baru"),
)

/** Mengganti data contoh Lorem Ipsum dari JSONPlaceholder dengan daftar fasilitas kampus nyata, sambil menjaga item baru (id > 100). */
fun petakanDataKampus(dariServer: List<LaporanDto>): List<LaporanDto> {
    if (dariServer.isEmpty()) return emptyList()
    val tambahan = dariServer.filter { it.id > 100 }
    return daftarLaporanKampusBawaan + tambahan
}

/** Repository offline-first: layar membaca database lokal, sedangkan jaringan menyegarkan tabel lokal. */
class SumberLaporanOffline(
    private val db: LaporKampusDb,
    private val api: LaporanApi,
    private val pemetaServer: (List<LaporanDto>) -> List<LaporanDto> = { it },
) : Sumber<Laporan> {

    /** Mengamati daftar laporan dari database lokal secara reaktif. */
    fun pantauSemua(): Flow<List<Laporan>> = pantauSemua(db)

    /** Mengisi tabel lokal dari data kampus bawaan hanya bila database masih kosong. */
    fun isiAwalJikaKosong() {
        if (db.laporanQueries.semua().executeAsList().isEmpty()) {
            db.transaction {
                daftarLaporanKampusBawaan.forEach { dto ->
                    db.laporanQueries.simpan(
                        id = dto.id.toLong(),
                        judul = dto.judul,
                        lokasi = dto.lokasi,
                        status = dto.status,
                        petugas = dto.petugas,
                    )
                }
            }
        }
    }

    /** Mengambil data terbaru dari server dulu, lalu mengganti isi tabel di dalam satu transaksi. */
    suspend fun segarkan() {
        val dariServer = pemetaServer(api.semua()) // bisa gagal sebelum database disentuh
        db.transaction {
            db.laporanQueries.hapusSemua()
            dariServer.forEach { dto ->
                db.laporanQueries.simpan(
                    id = dto.id.toLong(),
                    judul = dto.judul,
                    lokasi = dto.lokasi,
                    status = dto.status,
                    petugas = dto.petugas,
                )
            }
        }
    }

    override suspend fun semua(): List<Laporan> =
        db.laporanQueries.semua().executeAsList().map { it.keLaporan() }

    override suspend fun ambil(id: Int): Laporan =
        db.laporanQueries.byId(id.toLong()).executeAsOneOrNull()?.keLaporan()
            ?: api.ambil(id).keLaporan()

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val lokal = db.laporanQueries.byId(id.toLong()).executeAsOneOrNull()?.keLaporan()
        if (lokal != null) {
            emit(lokal)
        } else {
            emit(api.ambil(id).keLaporan())
        }
    }

    override suspend fun kirim(baru: Laporan): Laporan {
        val terkirim = api.kirim(LaporanBaruDto(baru.judul, baru.lokasi))
        db.laporanQueries.simpan(
            id = terkirim.id.toLong(),
            judul = terkirim.judul,
            lokasi = terkirim.lokasi,
            status = terkirim.status,
            petugas = terkirim.petugas,
        )
        return terkirim.keLaporan()
    }
}
