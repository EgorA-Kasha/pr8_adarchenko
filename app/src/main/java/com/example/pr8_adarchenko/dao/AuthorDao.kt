package com.example.pr8_adarchenko.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.example.pr8_adarchenko.entity.Author
import com.example.pr8_adarchenko.entity.AuthorWithBooks

@Dao
interface AuthorDao : BaseDao<Author> {
    @Query("SELECT * FROM authors")
    suspend fun getAll(): List<Author>

    @Transaction
    @Query("SELECT * FROM authors")
    suspend fun getAuthorsWithBooks(): List<AuthorWithBooks>
}