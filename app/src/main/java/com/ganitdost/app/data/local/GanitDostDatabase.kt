package com.ganitdost.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SubcategoryEntity::class,
        QuestionEntity::class,
        TestSessionEntity::class,
        AttemptEntity::class,
        MistakeVaultEntity::class,
        BookmarkEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GanitDostDatabase : RoomDatabase() {
    abstract fun dao(): GanitDostDao

    companion object {
        @Volatile
        private var INSTANCE: GanitDostDatabase? = null

        fun getInstance(context: Context): GanitDostDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GanitDostDatabase::class.java,
                    "ganitdost_v3.db"
                )
                    .createFromAsset("databases/ganitdost.db")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
