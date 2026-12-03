package id.ac.itera.laporkampus.data

import kotlin.test.Test
import kotlin.test.assertEquals

class StatusHttpTest {

    @Test
    fun artiStatusMenanganiKelompok2xx3xx4xx5xxDanLainnya() {
        val daftarKode = listOf(200, 201, 301, 404, 503, 999)
        daftarKode.forEach { kode ->
            println("$kode: ${artiStatus(kode)}")
        }

        assertEquals("berhasil", artiStatus(200))
        assertEquals("berhasil", artiStatus(201))
        assertEquals("dialihkan", artiStatus(301))
        assertEquals("permintaan kita keliru", artiStatus(404))
        assertEquals("server bermasalah", artiStatus(503))
        assertEquals("lainnya", artiStatus(999))
    }
}
