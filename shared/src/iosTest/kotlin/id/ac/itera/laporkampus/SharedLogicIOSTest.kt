package id.ac.itera.laporkampus

import kotlin.test.Test
import kotlin.test.assertTrue

class SharedLogicIOSTest {

    @Test
    fun iosPlatformDanPerangkatValid() {
        assertTrue(namaPlatform().isNotBlank())
        assertTrue(sapaan().startsWith("LaporKampus berjalan di "))
        assertTrue(namaPerangkat().isNotBlank())
    }
}
