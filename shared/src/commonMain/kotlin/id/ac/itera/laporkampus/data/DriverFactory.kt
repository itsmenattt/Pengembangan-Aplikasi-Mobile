package id.ac.itera.laporkampus.data

import app.cash.sqldelight.db.SqlDriver

/** Kontrak expect pembuat driver SQLite SQLDelight untuk tiap platform. */
expect class DriverFactory {
    fun createDriver(): SqlDriver
}
