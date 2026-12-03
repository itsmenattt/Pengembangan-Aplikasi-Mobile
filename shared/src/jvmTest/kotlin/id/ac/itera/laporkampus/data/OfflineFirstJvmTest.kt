package id.ac.itera.laporkampus.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class OfflineFirstJvmTest {

    private fun buatDbInMemory(): LaporKampusDb {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties(), LaporKampusDb.Schema)
        return LaporKampusDb(driver)
    }

    private fun buatMockApi(
        offline: () -> Boolean,
        responseBody: () -> String,
    ): LaporanApi {
        val engine = MockEngine { request ->
            if (offline()) throw RuntimeException("Mode pesawat")
            if (request.method.value == "POST") {
                respond(
                    content = """{"id":101,"title":"Pintu macet","body":"GKU 2 R305"}""",
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            } else {
                respond(
                    content = responseBody(),
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }
        }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            expectSuccess = true
        }
        return LaporanApi(client)
    }

    @Test
    fun sumberOfflineMenjagaDataLamaSaatSegarkanGagalLaluMemperbaruiSaatOnline(): Unit = runBlocking {
        val db = buatDbInMemory()
        var isOffline = false
        var serverPayload = """
            [
              {"id":1,"title":"AC mati","body":"GKU 1"},
              {"id":2,"title":"Kursi patah","body":"GKU 2"}
            ]
        """.trimIndent()
        val api = buatMockApi(offline = { isOffline }, responseBody = { serverPayload })
        val sumber = SumberLaporanOffline(db, api)

        val scopeVm = CoroutineScope(Dispatchers.Default + SupervisorJob())
        val vm = DaftarViewModel(sumber, scopeOverride = scopeVm)
        val subscriber = launch { vm.laporan.collect {} }

        val hasilAwal = withTimeout(5_000) { vm.laporan.first { it.size == 2 } }
        assertEquals(listOf("Kursi patah", "AC mati"), hasilAwal.map { it.judul })
        assertNull(vm.pesan.value)

        // Simulasikan mode pesawat lalu segarkan ulang
        isOffline = true
        vm.segarkan()
        val pesanOffline = withTimeout(5_000) { vm.pesan.first { it != null } }
        assertEquals(listOf("Kursi patah", "AC mati"), vm.laporan.value.map { it.judul })
        assertEquals("Offline. Menampilkan data terakhir.", pesanOffline)

        // Internet kembali aktif: segarkan menimpa tabel dan Flow memperbarui daftar
        isOffline = false
        serverPayload = """
            [
              {"id":1,"title":"AC mati","body":"GKU 1"},
              {"id":2,"title":"Kursi patah","body":"GKU 2"},
              {"id":3,"title":"Pintu macet","body":"Labtek 1"}
            ]
        """.trimIndent()
        vm.segarkan()
        val hasilSegar = withTimeout(5_000) { vm.laporan.first { it.size == 3 } }
        assertEquals(listOf("Pintu macet", "Kursi patah", "AC mati"), hasilSegar.map { it.judul })
        withTimeout(5_000) { vm.pesan.first { it == null } }
        assertNull(vm.pesan.value)

        // CancellationException tidak dianggap offline
        val cancelledVm = DaftarViewModel(
            SumberLaporanOffline(
                db,
                LaporanApi(
                    HttpClient(MockEngine { throw CancellationException("batal") }) {
                        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                    },
                ),
            ),
            scopeOverride = scopeVm,
        )
        delay(50)
        assertNull(cancelledVm.pesan.value)
        subscriber.cancel()
        scopeVm.cancel()
    }

    @Test
    fun formDrafTersimpanOtomatisDipulihkanDanDihapusSetelahKirim(): Unit = runBlocking {
        val db = buatDbInMemory()
        var isOffline = true
        val api = buatMockApi(offline = { isOffline }, responseBody = { "[]" })
        val sumber = SumberLaporanOffline(db, api)

        val vm1 = FormLaporanViewModel(sumber = sumber, q = db.drafQueries, scopeOverride = this)
        vm1.ubahJudul("Pintu macet")
        vm1.ubahLokasi("GKU 2 R305")
        withTimeout(5_000) {
            while (db.drafQueries.ambilDraf().executeAsOneOrNull()?.judul != "Pintu macet") {
                delay(25)
            }
        }
        vm1.hentikanPantauDraf()

        // Simulasikan kirim saat offline -> draf tidak dihapus
        val vm2 = FormLaporanViewModel(sumber = sumber, q = db.drafQueries, scopeOverride = this)
        assertEquals("Pintu macet", vm2.uiState.value.judul)
        assertEquals("GKU 2 R305", vm2.uiState.value.lokasi)
        vm2.kirim()
        val stateOffline = withTimeout(5_000) { vm2.uiState.first { it.pesan != null } }
        assertEquals("Tidak bisa terhubung. Periksa internet.", stateOffline.pesan)
        assertEquals("Pintu macet", db.drafQueries.ambilDraf().executeAsOneOrNull()?.judul)
        vm2.hentikanPantauDraf()

        // Simulasikan buka ulang form -> draf terpulihkan -> kirim online -> draf dihapus
        isOffline = false
        val vm3 = FormLaporanViewModel(sumber = sumber, q = db.drafQueries, scopeOverride = this)
        assertEquals("Pintu macet", vm3.uiState.value.judul)
        assertEquals("GKU 2 R305", vm3.uiState.value.lokasi)
        vm3.kirim()
        val stateOnline = withTimeout(5_000) { vm3.uiState.first { it.pesan != null } }
        assertEquals("Laporan terkirim", stateOnline.pesan)
        assertNull(db.drafQueries.ambilDraf().executeAsOneOrNull())
        vm3.hentikanPantauDraf()
    }

    @Test
    fun urutSegarkanAmbilDuluMelindungiDataSaatGagal(): Unit = runBlocking {
        val db = buatDbInMemory()
        db.laporanQueries.simpan(1, "AC mati", "GKU 1", "Baru", null)
        val sumber = SumberLaporanOffline(
            db,
            buatMockApi(offline = { true }, responseBody = { "[]" }),
        )
        assertFailsWith<Exception> { sumber.segarkan() }
        val sisa = sumber.pantauSemua().first()
        assertEquals(listOf("AC mati"), sisa.map { it.judul })
    }
}
