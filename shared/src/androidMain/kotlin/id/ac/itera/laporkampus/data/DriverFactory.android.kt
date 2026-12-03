package id.ac.itera.laporkampus.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import id.ac.itera.laporkampus.db.LaporKampusDb

/** Implementasi Android [DriverFactory] memakai [AndroidSqliteDriver] dan konteks aplikasi. */
actual class DriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(LaporKampusDb.Schema, context, "laporkampus.db")
}
