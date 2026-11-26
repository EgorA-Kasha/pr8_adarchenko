package com.example.pr8_adarchenko.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.example.pr8_adarchenko.entity.Book

@Dao
interface BookDao : BaseDao<Book> {
    @Query("SELECT * FROM books")
    suspend fun getAll(): List<Book>

    @Query("SELECT * FROM books WHERE year > :minYear ORDER BY year DESC")
    suspend fun getBooksAfterYear(minYear: Int): List<Book>

    @Query("SELECT * FROM books WHERE authorId = :authorId")
    fun getBooksByAuthorFlow(authorId: Long): Flow<List<Book>>

    @Query("SELECT AVG(pages) FROM books")
    suspend fun getAveragePages(): Double

    @Query("SELECT * FROM books WHERE pages > :minPages ORDER BY pages DESC")
    suspend fun getBooksWithMorePages(minPages: Int): List<Book>
}