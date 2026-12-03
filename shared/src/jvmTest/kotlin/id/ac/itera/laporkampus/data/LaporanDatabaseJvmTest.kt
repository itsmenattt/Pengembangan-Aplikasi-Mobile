package id.ac.itera.laporkampus.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.db.LaporanEntity
import java.io.File
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LaporanDatabaseJvmTest {

    @Test
    fun simpanDuaKaliDanExecuteAsListMencetakUrutanTerbaruDiatas() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties(), LaporKampusDb.Schema)
        val db = LaporKampusDb(driver)
        val q = db.laporanQueries

        q.simpan(7, "AC mati", "GKU 1 R201", "Diproses", "Pak Joko")
        q.simpan(8, "Kursi patah", "GKU 2 R305", "Baru", null)

        val semua: List<LaporanEntity> = q.semua().executeAsList()
        val satu: LaporanEntity? = q.byId(7).executeAsOneOrNull()

        println("SEMUA_JUDUL: ${semua.map { it.judul }}")
        println("PETUGAS_ID_7: ${satu?.petugas}")
        println("DETAIL_ID_8: $satu -> null?=${q.byId(999).executeAsOneOrNull()}")

        assertEquals(listOf("Kursi patah", "AC mati"), semua.map { it.judul })
        assertEquals("Pak Joko", satu?.petugas)
        assertNull(semua.first().petugas)
        assertEquals(8L, semua.first().id)

        q.hapusSemua()
        assertEquals(emptyList(), q.semua().executeAsList())
        driver.close()
    }

    @Test
    fun driverBerkasMenyimpanDataLintasBukaUlang() {
        val file = File.createTempFile("laporkampus_test_", ".db").apply { delete() }
        try {
            val url = "jdbc:sqlite:${file.absolutePath}"
            val driver1 = JdbcSqliteDriver(url, Properties(), LaporKampusDb.Schema)
            LaporKampusDb(driver1).laporanQueries.simpan(12, "Lampu padam", "Labtek 2", "Baru", null)
            driver1.close()

            val driver2 = JdbcSqliteDriver(url, Properties(), LaporKampusDb.Schema)
            val ulang = LaporKampusDb(driver2).laporanQueries.semua().executeAsList()
            driver2.close()

            assertEquals(1, ulang.size)
            assertEquals(12L, ulang.first().id)
            assertEquals("Lampu padam", ulang.first().judul)
        } finally {
            file.delete()
        }
    }
}
