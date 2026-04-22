package com.example.closet_iq.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [ClothingItem::class, Collection::class, SavedOutfit::class, UserProfile::class], version = 5, exportSchema = false)
abstract class ClosetDatabase : RoomDatabase() {
    abstract fun clothingDao(): ClothingDao

    companion object {
        @Volatile
        private var INSTANCE: ClosetDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS collections (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, icon TEXT)")
                db.execSQL("ALTER TABLE clothing_items ADD COLUMN collectionId INTEGER")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE clothing_items ADD COLUMN tags TEXT")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS saved_outfits (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, itemIds TEXT NOT NULL, note TEXT, dateSaved INTEGER NOT NULL)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS user_profile (id INTEGER PRIMARY KEY NOT NULL, name TEXT NOT NULL, age TEXT NOT NULL, profession TEXT NOT NULL, isDarkMode INTEGER NOT NULL)")
            }
        }

        fun getDatabase(context: Context): ClosetDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClosetDatabase::class.java,
                    "closet_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Prepopulate default collections
                        db.execSQL("INSERT INTO collections (name, icon) VALUES ('Tops', '👕')")
                        db.execSQL("INSERT INTO collections (name, icon) VALUES ('Bottoms', '👖')")
                        db.execSQL("INSERT INTO collections (name, icon) VALUES ('Shoes', '👟')")
                        db.execSQL("INSERT INTO collections (name, icon) VALUES ('Accessories', '👜')")
                        db.execSQL("INSERT INTO collections (name, icon) VALUES ('Outerwear', '🧥')")
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
