package com.example.pr8_adarchenko.entity

import androidx.room.Embedded
import androidx.room.Relation

data class AuthorWithBooks(
    @Embedded val author: Author,
    @Relation(
        parentColumn = "id",
        entityColumn = "authorId"
    )
    val books: List<Book>
)