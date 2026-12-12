package com.lana.wifecare.data.room

import android.content.Context
import android.util.Base64
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProfileEntity::class,
        AnniversaryEntity::class,
        CycleEntryEntity::class,
        TaskEntity::class,
        WishlistEntity::class,
        GiftLogEntity::class,
        DiaryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LanaDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun anniversaryDao(): AnniversaryDao
    abstract fun cycleDao(): CycleDao
    abstract fun taskDao(): TaskDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun giftLogDao(): GiftLogDao
    abstract fun diaryDao(): DiaryDao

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
                    .addMigrations(MIGRATION_1_2)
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
                        .addMigrations(MIGRATION_1_2)
                    System.loadLibrary("sqlcipher")
                    val key = DatabaseKeyStore.getOrCreateKey(appContext)
                    val passphrase = Base64.encodeToString(key, Base64.NO_WRAP)
                    builder.openHelperFactory(SupportOpenHelperFactory(passphrase.toByteArray(Charsets.UTF_8))).build()
                }.also {
                    PlaintextDatabaseMigration.migrateIfNeeded(appContext, it)
                    instance = it
                    instanceContext = appContext
                }
            }
        }
    }
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("CREATE TABLE IF NOT EXISTS `diary_entries` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `entryDate` TEXT NOT NULL, `note` TEXT NOT NULL, `imageBase64` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
    }
}
