package com.lana.wifecare.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.lana.wifecare.data.room.LanaDatabase
import com.lana.wifecare.data.room.PlaintextDatabaseMigration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EncryptedDatabaseMigrationTest {
    @Test
    fun plaintextDatabase_isCopiedAndMarkedMigrated() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PrefsProvider.getPreferences(context).edit()
            .remove(PlaintextDatabaseMigration.MIGRATION_MARKER)
            .remove("lana_room_sqlcipher_key_v1")
            .commit()

        val oldFile = context.getDatabasePath("lana_room_v1")
        oldFile.parentFile?.mkdirs()
        val plain = SQLiteDatabase.openOrCreateDatabase(oldFile, null)
        plain.execSQL("CREATE TABLE IF NOT EXISTS profiles (id INTEGER PRIMARY KEY, fullName TEXT NOT NULL, nickname TEXT NOT NULL, birthday TEXT NOT NULL, weddingDate TEXT NOT NULL, datingStartDate TEXT NOT NULL, avatarEmoji TEXT NOT NULL, favoriteFoods TEXT NOT NULL, dislikesAndAllergies TEXT NOT NULL, favoriteLipsticks TEXT NOT NULL, favoritePerfume TEXT NOT NULL, drinkName TEXT NOT NULL, sugarLevel TEXT NOT NULL, iceLevel TEXT NOT NULL, toppings TEXT NOT NULL, brand TEXT NOT NULL, specialNote TEXT NOT NULL, shirtDressSize TEXT NOT NULL, shoeSize TEXT NOT NULL, ringSize TEXT NOT NULL, pantsSize TEXT NOT NULL, heightWeight TEXT NOT NULL, generalNotes TEXT NOT NULL)")
        plain.execSQL("INSERT INTO profiles (id, fullName, nickname, birthday, weddingDate, datingStartDate, avatarEmoji, favoriteFoods, dislikesAndAllergies, favoriteLipsticks, favoritePerfume, drinkName, sugarLevel, iceLevel, toppings, brand, specialNote, shirtDressSize, shoeSize, ringSize, pantsSize, heightWeight, generalNotes) VALUES (1,'Lan','My Lan','','','','👸','','','','','','','','','','','','','','','','')")
        plain.close()

        val db = LanaDatabase.getInstance(context)

        assertEquals("Lan", db.profileDao().get()?.fullName)
        assertTrue(PrefsProvider.getPreferences(context).getBoolean(PlaintextDatabaseMigration.MIGRATION_MARKER, false))
    }
}
