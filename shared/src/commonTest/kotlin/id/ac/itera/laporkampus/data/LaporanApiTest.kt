package id.ac.itera.laporkampus.data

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

class LaporanApiTest {

    private val contohJsonDariServer = """
        [
          {
            "userId": 1,
            "id": 7,
            "title": "AC mati di ruang kuliah",
            "body": "GKU 1 R201"
          }
        ]
    """.trimIndent()

    @Test
    fun ignoreUnknownKeysMengabaikanKunciTambahanDanMendecodeGetDanPost() = runBlocking {
        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/posts" -> if (request.method.value == "GET") {
                    respond(
                        content = contohJsonDariServer,
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                } else {
                    respond(
                        content = """{"title":"Lampu padam","body":"Labtek 1","id":101}""",
                        status = HttpStatusCode.Created,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
                "/posts/7" -> respond(
                    content = """{"userId":1,"id":7,"title":"AC mati di ruang kuliah","body":"GKU 1 R201"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
                else -> respond("{}", HttpStatusCode.NotFound)
            }
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            expectSuccess = true
        }
        val api = LaporanApi(client)

        val semua = api.semua()
        assertEquals(1, semua.size)
        assertEquals(7, semua.first().id)
        assertEquals("AC mati di ruang kuliah", semua.first().judul)

        val satu = api.ambil(7)
        assertEquals("GKU 1 R201", satu.lokasi)

        val terkirim = api.kirim(LaporanBaruDto("Lampu padam", "Labtek 1"))
        assertEquals(101, terkirim.id)
        assertEquals("Lampu padam", terkirim.judul)
    }

    @Test
    fun mematikanIgnoreUnknownKeysMemicuErrorPadaKunciAsing() = runBlocking {
        val mockEngine = MockEngine {
            respond(
                content = contohJsonDariServer,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val clientKetat = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = false })
            }
            expectSuccess = true
        }
        val api = LaporanApi(clientKetat)

        val exception = assertFailsWith<Exception> {
            api.semua()
        }
        println("EXACT_ERROR_CLASS: ${exception::class.qualifiedName}")
        println("EXACT_ERROR_MESSAGE: ${exception.message}")
        assertTrue(exception.message.orEmpty().contains("userId"))
    }
}
