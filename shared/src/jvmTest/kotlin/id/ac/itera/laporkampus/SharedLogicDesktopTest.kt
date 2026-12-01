package id.ac.itera.laporkampus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedLogicDesktopTest {

    @Test
    fun desktopPlatformDanPerangkatValid() {
        assertEquals("Desktop JVM", namaPlatform())
        assertEquals("LaporKampus berjalan di Desktop JVM", sapaan())
        assertTrue(namaPerangkat().isNotBlank())
    }
}
