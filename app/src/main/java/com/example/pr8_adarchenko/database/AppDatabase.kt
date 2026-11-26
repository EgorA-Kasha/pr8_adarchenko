package com.example.pr8_adarchenko.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.pr8_adarchenko.dao.AuthorDao
import com.example.pr8_adarchenko.dao.BookDao
import com.example.pr8_adarchenko.entity.Author
import com.example.pr8_adarchenko.entity.Book

@Database(
    entities = [Author::class, Book::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun authorDao(): AuthorDao
    abstract fun bookDao(): BookDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "library.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}