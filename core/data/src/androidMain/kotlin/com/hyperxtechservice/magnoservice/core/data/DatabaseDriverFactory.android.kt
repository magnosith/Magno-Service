package com.hyperxtechservice.magnoservice.core.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.hyperxtechservice.magnoservice.core.data.db.MagnoServiceDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(MagnoServiceDatabase.Schema, context, "magno_service.db")
}
