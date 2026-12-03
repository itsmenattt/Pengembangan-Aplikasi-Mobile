package id.ac.itera.laporkampus.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FormLaporanUiStateTest {

    @Test
    fun formKosongTidakBisaDikirim() {
        // Arrange
        val state = FormLaporanUiState()

        // Act
        val hasil = state.bisaKirim

        // Assert
        assertFalse(hasil)
    }

    @Test
    fun judulHanyaSpasiTidakBisaDikirim() {
        // Arrange
        val state = FormLaporanUiState(judul = "   ", lokasi = "GKU2-201")

        // Assert
        assertFalse(state.bisaKirim)
    }

    @Test
    fun lokasiHanyaSpasiTidakBisaDikirim() {
        // Arrange
        val state = FormLaporanUiState(judul = "AC mati", lokasi = "   ")

        // Assert
        assertFalse(state.bisaKirim)
    }

    @Test
    fun judulDanLokasiTerisiBisaDikirim() {
        // Arrange
        val state = FormLaporanUiState(judul = "AC mati", lokasi = "GKU2-201")

        // Assert
        assertTrue(state.bisaKirim)
    }

    @Test
    fun sedangMengirimTidakBisaDikirimLagi() {
        // Arrange
        val state = FormLaporanUiState(
            judul = "AC mati",
            lokasi = "GKU2-201",
            sedangMengirim = true,
        )

        // Assert
        assertFalse(state.bisaKirim)
    }
}
