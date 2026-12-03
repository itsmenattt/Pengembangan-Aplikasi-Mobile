package id.ac.itera.laporkampus.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import id.ac.itera.laporkampus.db.LaporKampusDb

/** Implementasi iOS [DriverFactory] memakai [NativeSqliteDriver]. */
actual class DriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(LaporKampusDb.Schema, "laporkampus.db")
}
