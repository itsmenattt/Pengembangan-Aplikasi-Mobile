package id.ac.itera.laporkampus.ai

import id.ac.itera.laporkampus.data.buatClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
const val GEMINI_MODEL = "gemini-2.5-flash"
const val URL_GEMINI = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent"

/** Membuat HttpClient Ktor khusus pemanggilan Gemini dengan timeout 15 detik dan expectSuccess aktif. */
fun buatClientGemini(abaikanKunciAsing: Boolean = true): HttpClient =
    buatClient(abaikanKunciAsing = abaikanKunciAsing, timeoutMs = 15_000L)

/** Implementasi nyata [AsistenLaporan] yang memanggil Gemini `generateContent` dengan JSON terstruktur. */
class AsistenGemini(
    private val client: HttpClient,
    private val kunci: String,
) : AsistenLaporan {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (kunci.isBlank()) {
            return Result.failure(IllegalStateException("Kunci API Gemini belum diisi"))
        }
        return try {
            val jawab: GeminiResponse = client.post(URL_GEMINI) {
                parameter("key", kunci)
                contentType(ContentType.Application.Json)
                setBody(permintaan(susunPrompt(isi)))
            }.body()
            val teks = jawab.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: error("Gemini tidak memberi jawaban")
            Result.success(json.decodeFromString<SaranLaporan>(teks))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
