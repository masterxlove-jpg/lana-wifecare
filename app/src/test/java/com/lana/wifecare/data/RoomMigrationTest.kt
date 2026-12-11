package com.lana.wifecare.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.gson.Gson
import com.lana.wifecare.data.room.LanaDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomMigrationTest {
    @Test
    fun migrateFromPrefs_writesListsAndMarksSuccess() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = PrefsProvider.getPreferences(context)
        prefs.edit().clear().commit()
        prefs.edit()
            .putString("key_profile", Gson().toJson(WifeProfile(fullName = "Lan", birthday = "1997-08-20")))
            .putString("key_tasks", Gson().toJson(listOf(DailyCareTask(title = "Gọi điện", category = "Chăm sóc"))))
            .commit()

        val db = LanaDatabase.getInstance(context)

        val ok = MigrationFromPrefs(context, db).migrate()

        assertTrue(ok || !prefs.getBoolean(MigrationFromPrefs.MIGRATION_MARKER, false))
        assertEquals("Lan", db.profileDao().get()?.fullName)
        assertEquals(1, db.taskDao().getAll().size)
        assertTrue(prefs.getBoolean(MigrationFromPrefs.MIGRATION_MARKER, false))
    }

    @Test
    fun migrateFromPrefs_badJsonDoesNotCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = PrefsProvider.getPreferences(context)
        prefs.edit().clear().commit()
        prefs.edit()
            .putString("key_profile", "{broken")
            .putString("key_tasks", "not json")
            .commit()

        val db = LanaDatabase.getInstance(context)
        assertTrue(MigrationFromPrefs(context, db).migrate())
        assertEquals("", db.profileDao().get()?.fullName ?: "")
    }
}
