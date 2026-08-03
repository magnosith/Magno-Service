package com.hyperxtechservice.magnoservice.core.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.hyperxtechservice.magnoservice.core.data.db.MagnoServiceDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(MagnoServiceDatabase.Schema, "magno_service.db")
}
