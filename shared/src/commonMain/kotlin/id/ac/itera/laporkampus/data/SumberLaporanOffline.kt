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

/** Repository offline-first: layar membaca database lokal, sedangkan jaringan menyegarkan tabel lokal. */
class SumberLaporanOffline(
    private val db: LaporKampusDb,
    private val api: LaporanApi,
) : Sumber<Laporan> {

    /** Mengamati daftar laporan dari database lokal secara reaktif. */
    fun pantauSemua(): Flow<List<Laporan>> = pantauSemua(db)

    /** Mengambil data terbaru dari server dulu, lalu mengganti isi tabel di dalam satu transaksi. */
    suspend fun segarkan() {
        val dariServer = api.semua() // bisa gagal sebelum database disentuh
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
