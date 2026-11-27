package com.doubtbridge.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.doubtbridge.app.data.local.dao.DocumentDao
import com.doubtbridge.app.data.local.dao.DoubtDao
import com.doubtbridge.app.data.local.dao.UserDao
import com.doubtbridge.app.data.local.entity.DocumentEntity
import com.doubtbridge.app.data.local.entity.DoubtEntity
import com.doubtbridge.app.data.local.entity.UserEntity

/**
 * Offline storage for the whole app.
 *
 * v1 -> v2 adds `resolvedAt` / `resolvedBy` to `doubts` (faculty "Mark as resolved").
 */
@Database(
    entities = [
        UserEntity::class,
        DoubtEntity::class,
        DocumentEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class DoubtBridgeDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun doubtDao(): DoubtDao

    abstract fun documentDao(): DocumentDao

    companion object {

        private const val DATABASE_NAME = "doubtbridge.db"

        @Volatile
        private var instance: DoubtBridgeDatabase? = null

        /** v1 -> v2: adds the resolve audit columns without losing existing doubts. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE doubts ADD COLUMN resolvedAt INTEGER")
                db.execSQL("ALTER TABLE doubts ADD COLUMN resolvedBy TEXT")
            }
        }

        /** Process-wide singleton. Safe to call from any thread. */
        fun getInstance(context: Context): DoubtBridgeDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }

        private fun build(context: Context): DoubtBridgeDatabase =
            Room.databaseBuilder(
                context,
                DoubtBridgeDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Runs once, on a background thread, right after the tables are created.
                        SeedData.seed(db)
                    }
                })
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}