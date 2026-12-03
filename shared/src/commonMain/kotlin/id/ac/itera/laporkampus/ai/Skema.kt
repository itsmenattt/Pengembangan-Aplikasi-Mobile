package id.ac.itera.laporkampus.ai

import kotlinx.serialization.Serializable

/** Definisi skema JSON terstruktur untuk field `responseSchema` pada Gemini API. */
@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null,
)

/** Skema tetap saran laporan LaporKampus agar Gemini hanya mengeluarkan nilai dari daftar pilihan resmi. */
val SKEMA_SARAN = Skema(
    type = "OBJECT",
    properties = mapOf(
        "kategori" to Skema("STRING", enum = KATEGORI),
        "gedung" to Skema("STRING", enum = GEDUNG),
        "urgensi" to Skema("STRING", enum = URGENSI),
        "alasan" to Skema("STRING"),
    ),
    required = listOf("kategori", "gedung", "urgensi"),
)
