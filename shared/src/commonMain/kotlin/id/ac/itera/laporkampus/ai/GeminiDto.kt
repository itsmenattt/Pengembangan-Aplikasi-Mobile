package id.ac.itera.laporkampus.ai

import kotlinx.serialization.Serializable

/** Bagian teks pada payload permintaan maupun respons Gemini `generateContent`. */
@Serializable
data class Part(val text: String)

/** Konten percakapan yang membungkus daftar [Part]. */
@Serializable
data class Content(val parts: List<Part>)

/** Satu kandidat jawaban yang dikembalikan oleh Gemini API. */
@Serializable
data class Candidate(val content: Content? = null)

/** Amplop respons tingkat atas dari endpoint `generateContent`. */
@Serializable
data class GeminiResponse(val candidates: List<Candidate>? = null)

/** Konfigurasi keluaran terstruktur Gemini memakai `responseMimeType` dan `responseSchema`. */
@Serializable
data class GenerationConfig(
    val responseMimeType: String,
    val responseSchema: Skema,
)

/** Payload lengkap permintaan `POST` ke Gemini `generateContent`. */
@Serializable
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig,
)

/** Membentuk permintaan Gemini dengan keluaran JSON terstruktur sesuai [SKEMA_SARAN]. */
fun permintaan(prompt: String) = GeminiRequest(
    contents = listOf(Content(parts = listOf(Part(prompt)))),
    generationConfig = GenerationConfig(
        responseMimeType = "application/json",
        responseSchema = SKEMA_SARAN,
    ),
)
