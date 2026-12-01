package id.ac.itera.laporkampus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun sapaanMemakaiNamaPlatform() {
        val platform = namaPlatform()
        assertTrue(platform.isNotBlank())
        assertEquals("LaporKampus berjalan di $platform", sapaan())
        assertTrue(namaPerangkat().isNotBlank())
    }
}
