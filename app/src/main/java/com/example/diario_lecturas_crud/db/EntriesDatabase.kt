package com.example.diario_lecturas_crud.db

import android.content.Context
import androidx.lifecycle.ViewModelProvider.NewInstanceFactory.Companion.instance
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.diario_lecturas_crud.db.models.Entry

@TypeConverters(Converters::class)
@Database(entities = [Entry::class], version = 1, exportSchema = false)
abstract class EntriesDatabase : RoomDatabase() {

    abstract fun diaryDao(): DiaryDao

    companion object {

        @Volatile
        private var INSTANCE: EntriesDatabase? = null

        fun getInstance(context: Context): EntriesDatabase {
            synchronized(this) {
                var instance = this.INSTANCE

                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        EntriesDatabase::class.java,
                        "entries_database"
                    )
                        .fallbackToDestructiveMigration()
                        .build()

                    this.INSTANCE = instance

                    return instance

                } else {
                    return instance
                }
            }
        }
    }
}