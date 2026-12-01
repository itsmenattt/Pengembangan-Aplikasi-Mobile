package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.latihan.getGreetingMessage
import id.ac.itera.laporkampus.latihan.getPlatformName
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

    @Test
    fun handson1GreetingMenggunakanPlatformName() {
        val platform = getPlatformName()
        assertEquals(namaPlatform(), platform)
        assertEquals("Halo dari $platform!", getGreetingMessage())
    }
}
