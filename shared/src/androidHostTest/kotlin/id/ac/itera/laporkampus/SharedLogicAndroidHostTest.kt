package id.ac.itera.laporkampus

import kotlin.test.Test
import kotlin.test.assertTrue

class SharedLogicAndroidHostTest {

    @Test
    fun androidPlatformDanPerangkatValid() {
        assertTrue(namaPlatform().startsWith("Android "))
        assertTrue(sapaan().startsWith("LaporKampus berjalan di Android "))
        assertTrue(namaPerangkat().isNotBlank())
    }
}
