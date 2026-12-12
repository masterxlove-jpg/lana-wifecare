package com.lana.wifecare.data.room

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.lana.wifecare.data.PrefsProvider

object PlaintextDatabaseMigration {
    const val MIGRATION_MARKER = "lana_plaintext_room_migrated_v2"

    val tableNames = listOf(
        "profiles", "anniversaries", "cycle_entries", "tasks", "wishlist_items", "gift_logs", "diary_entries"
    )

    fun migrateIfNeeded(context: Context, encryptedDatabase: LanaDatabase): Boolean {
        val prefs = PrefsProvider.getPreferences(context)
        if (prefs.getBoolean(MIGRATION_MARKER, false)) return true

        val oldFile = context.getDatabasePath("lana_room_v1")
        if (!oldFile.exists()) {
            prefs.edit().putBoolean(MIGRATION_MARKER, true).apply()
            return true
        }

        return try {
            SQLiteDatabase.openDatabase(oldFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY).use { plain ->
                encryptedDatabase.runInTransaction {
                    val target = encryptedDatabase.openHelper.writableDatabase
                    tableNames.forEach { table ->
                        val tableExists = plain.rawQuery("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?", arrayOf(table)).use { it.moveToFirst() }
                        if (!tableExists) return@forEach
                        target.execSQL("DELETE FROM $table")
                        plain.rawQuery("SELECT * FROM $table", null).use { cursor ->
                            val columns = cursor.columnNames
                            while (cursor.moveToNext()) {
                                val values = ContentValues()
                                columns.forEach { column ->
                                    val index = cursor.getColumnIndex(column)
                                    when (cursor.getType(index)) {
                                        android.database.Cursor.FIELD_TYPE_INTEGER -> values.put(column, cursor.getLong(index))
                                        android.database.Cursor.FIELD_TYPE_FLOAT -> values.put(column, cursor.getDouble(index))
                                        android.database.Cursor.FIELD_TYPE_STRING -> values.put(column, cursor.getString(index))
                                        android.database.Cursor.FIELD_TYPE_BLOB -> values.put(column, cursor.getBlob(index))
                                        else -> values.putNull(column)
                                    }
                                }
                                target.insert(table, 5, values)
                            }
                        }
                    }
                }
            }
            oldFile.delete()
            prefs.edit().putBoolean(MIGRATION_MARKER, true).apply()
            true
        } catch (_: Exception) {
            false
        }
    }
}
