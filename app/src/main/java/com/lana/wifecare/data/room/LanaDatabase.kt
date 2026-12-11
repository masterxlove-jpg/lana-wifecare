package com.lana.wifecare.data.room

import android.content.Context
import android.util.Base64
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [
        ProfileEntity::class,
        AnniversaryEntity::class,
        CycleEntryEntity::class,
        TaskEntity::class,
        WishlistEntity::class,
        GiftLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LanaDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun anniversaryDao(): AnniversaryDao
    abstract fun cycleDao(): CycleDao
    abstract fun taskDao(): TaskDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun giftLogDao(): GiftLogDao

    companion object {
        @Volatile private var instance: LanaDatabase? = null
        @Volatile private var instanceContext: Context? = null

        fun getInstance(context: Context): LanaDatabase {
            return instance ?: synchronized(this) {
                val appContext = context.applicationContext
                if (instanceContext != null && instanceContext !== appContext) {
                    instance?.close()
                    instance = null
                }
                instance ?: run {
                    val builder = Room.databaseBuilder(
                        appContext,
                        LanaDatabase::class.java,
                        "lana_room_encrypted_v2"
                    ).allowMainThreadQueries()
                    val encrypted = if (android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true)) {
                        builder.build()
                    } else {
                        val key = DatabaseKeyStore.getOrCreateKey(appContext)
                        val passphrase = Base64.encodeToString(key, Base64.NO_WRAP)
                        builder.openHelperFactory(SupportFactory(passphrase.toByteArray(Charsets.UTF_8))).build()
                    }
                    PlaintextDatabaseMigration.migrateIfNeeded(appContext, encrypted)
                    encrypted
                }.also {
                    instance = it
                    instanceContext = appContext
                }
            }
        }
    }
}
