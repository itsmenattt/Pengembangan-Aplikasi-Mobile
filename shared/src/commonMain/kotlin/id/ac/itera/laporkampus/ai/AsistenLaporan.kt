package id.ac.itera.laporkampus.ai

import kotlinx.coroutines.delay

/** Kontrak layanan asisten AI agar UI/ViewModel tidak bergantung langsung pada Gemini SDK/HTTP. */
interface AsistenLaporan {
    suspend fun sarankan(isi: String): Result<SaranLaporan>
}

/** Implementasi tiruan yang mengembalikan saran tetap untuk pengembangan UI, cadangan demo, dan uji cepat. */
class AsistenPalsu(
    private val delayMs: Long = 1_000L,
) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (delayMs > 0) delay(delayMs)
        return Result.success(
            SaranLaporan(
                kategori = "AC",
                gedung = "GKU 1",
                urgensi = "Sedang",
                alasan = "data palsu",
            ),
        )
    }
}

/** Implementasi gagal terkontrol untuk menguji keadaan Gagal di layar dan unit test tanpa crash. */
class AsistenGagal(
    private val pesan: String = "Layanan AI sedang tidak tersedia",
    private val delayMs: Long = 0L,
) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (delayMs > 0) delay(delayMs)
        return Result.failure(IllegalStateException(pesan))
    }
}
