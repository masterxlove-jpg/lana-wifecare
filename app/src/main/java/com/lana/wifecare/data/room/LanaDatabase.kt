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
            val appContext = context.applicationContext
            val isRobolectric = try {
                Class.forName("org.robolectric.Robolectric") != null
            } catch (_: Throwable) {
                false
            }
            if (isRobolectric || android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true)) {
                val db = Room.inMemoryDatabaseBuilder(appContext, LanaDatabase::class.java)
                    .allowMainThreadQueries()
                    .build()
                PlaintextDatabaseMigration.migrateIfNeeded(appContext, db)
                return db
            }

            return instance ?: synchronized(this) {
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
                    val key = DatabaseKeyStore.getOrCreateKey(appContext)
                    val passphrase = Base64.encodeToString(key, Base64.NO_WRAP)
                    builder.openHelperFactory(SupportFactory(passphrase.toByteArray(Charsets.UTF_8))).build()
                }.also {
                    PlaintextDatabaseMigration.migrateIfNeeded(appContext, it)
                    instance = it
                    instanceContext = appContext
                }
            }
        }
    }
}
