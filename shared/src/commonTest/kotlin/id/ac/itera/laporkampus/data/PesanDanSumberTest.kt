package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PesanDanSumberTest {

    @Test
    fun keLaporanMemetakanStatusDenganAmanTermasukStatusAsing() {
        val diproses = LaporanDto(1, "AC mati", "GKU 1", "Diproses", petugas = null)
        val selesai = LaporanDto(2, "Keran bocor", "Perpus", "Selesai", catatan = "Diganti")
        val asing = LaporanDto(3, "Pintu macet", "Labtek", "Tertunda")

        assertEquals(StatusLaporan.Diproses(""), diproses.keLaporan().status)
        assertEquals(StatusLaporan.Selesai("Diganti"), selesai.keLaporan().status)
        assertEquals(StatusLaporan.Baru, asing.keLaporan().status)
    }

    @Test
    fun pesanUntukMenerjemahkan404400500DanOffline() = runBlocking {
        suspend fun tangkapPesan(status: HttpStatusCode, offline: Boolean = false): String {
            val client = HttpClient(MockEngine {
                if (offline) throw RuntimeException("No internet")
                respond(
                    content = "{}",
                    status = status,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                expectSuccess = true
            }
            val api = LaporanApi(client)
            val error = assertFailsWith<Throwable> { api.ambil(999) }
            return pesanUntuk(error)
        }

        assertEquals("Laporan tidak ditemukan.", tangkapPesan(HttpStatusCode.NotFound))
        assertEquals("Permintaan ditolak server.", tangkapPesan(HttpStatusCode.BadRequest))
        assertEquals("Server sedang bermasalah. Coba lagi nanti.", tangkapPesan(HttpStatusCode.InternalServerError))
        assertEquals("Tidak bisa terhubung. Periksa internet.", tangkapPesan(HttpStatusCode.OK, offline = true))
    }

    @Test
    fun sumberLaporanJaringanDanPalsuMengimplementasikanSemuaDanKirim() = runBlocking {
        val palsu = SumberLaporanPalsu()
        val jumlahAwal = palsu.semua().size
        val ditambah = palsu.kirim(Laporan(0, "Lampu redup", "GKU 2", null))
        assertEquals(jumlahAwal + 1, ditambah.id)
        assertEquals(jumlahAwal + 1, palsu.semua().size)

        val client = HttpClient(MockEngine { request ->
            if (request.method.value == "POST") {
                respond(
                    content = """{"id":101,"title":"Proyektor buram","body":"GKU 1 R102"}""",
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            } else {
                respond(
                    content = """[{"userId":1,"id":5,"title":"Kipas rusak","body":"GKU 2 R301"}]""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }
        }) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            expectSuccess = true
        }

        val sumber = SumberLaporanJaringan(LaporanApi(client))
        val hasilSemua = sumber.semua()
        assertEquals(1, hasilSemua.size)
        assertEquals("Kipas rusak", hasilSemua.first().judul)
        assertTrue(hasilSemua.first().status is StatusLaporan.Baru)

        val hasilKirim = sumber.kirim(Laporan(0, "Proyektor buram", "GKU 1 R102", null))
        assertEquals(101, hasilKirim.id)
        assertEquals("Proyektor buram", hasilKirim.judul)
    }
}
