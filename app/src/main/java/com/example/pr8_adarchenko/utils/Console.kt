package com.example.pr8_adarchenko.utils

import android.util.Log
import androidx.room.withTransaction
import com.example.pr8_adarchenko.database.AppDatabase
import com.example.pr8_adarchenko.entity.Author
import com.example.pr8_adarchenko.entity.Book

class Console(private val db: AppDatabase) {
    private val tag = "ROOM_LAB"
    private val authorDao = db.authorDao()
    private val bookDao = db.bookDao()

    suspend fun run(script: List<String>) {
        for (line in script) {
            Log.d(tag, "> $line")
            try {
                execute(line)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка: ${e.message}")
            }
        }
    }

    private suspend fun execute(line: String) {
        val parts = line.trim().split(" ")
        when (parts[0]) {
            "add" -> {
                if (parts.size < 6) { Log.e(tag, "Неверный формат add"); return }
                val authorName = parts[1]
                val country = parts[2]
                val title = parts[3]
                val year = parts[4].toIntOrNull() ?: 0
                val pages = parts[5].toIntOrNull() ?: 0
                val author = Author(name = authorName, country = country)
                val authorId = authorDao.insert(author)
                bookDao.insert(Book(authorId = authorId, title = title, year = year, pages = pages))
                Log.d(tag, "Добавлено: $authorName -> $title")
            }
            "addmany" -> {
                if (parts.size < 2) { Log.e(tag, "Неверный формат addmany"); return }
                val count = parts[1].toIntOrNull() ?: 0
                db.withTransaction {
                    repeat(count) { i ->
                        val author = Author(name = "Автор $i", country = "Страна $i")
                        val authorId = authorDao.insert(author)
                        bookDao.insert(Book(authorId = authorId, title = "Книга $i", year = 2000 + i, pages = 100 + i * 10))
                    }
                }
                Log.d(tag, "Добавлено $count записей")
            }
            "update" -> {
                if (parts.size < 3) { Log.e(tag, "Неверный формат update"); return }
                val id = parts[1].toLongOrNull() ?: return
                val newTitle = parts[2]
                val book = bookDao.getAll().find { it.id == id }
                if (book != null) {
                    bookDao.update(book.copy(title = newTitle))
                    Log.d(tag, "Обновлено: id=$id -> $newTitle")
                } else {
                    Log.e(tag, "Книга с id=$id не найдена")
                }
            }
            "delete" -> {
                if (parts.size < 2) { Log.e(tag, "Неверный формат delete"); return }
                val id = parts[1].toLongOrNull() ?: return
                val book = bookDao.getAll().find { it.id == id }
                if (book != null) {
                    bookDao.delete(book)
                    Log.d(tag, "Удалено: id=$id")
                } else {
                    Log.e(tag, "Книга с id=$id не найдена")
                }
            }
            "list" -> {
                val books = bookDao.getAll()
                val names = books.map { it.title }.sortedBy { it }
                names.forEach { Log.d(tag, it) }
            }
            "find" -> {
                val minYear = parts[2].toIntOrNull() ?: return
                val startFilter = System.currentTimeMillis()
                val filteredInKotlin = bookDao.getAll().filter { it.year > minYear }.sortedByDescending { it.year }
                val endFilter = System.currentTimeMillis()
                Log.d(tag, "filter: ${endFilter - startFilter} ms")

                val startQuery = System.currentTimeMillis()
                val fromQuery = bookDao.getBooksAfterYear(minYear)
                val endQuery = System.currentTimeMillis()
                Log.d(tag, "query: ${endQuery - startQuery} ms")

                fromQuery.forEach { Log.d(tag, "${it.title} (${it.year})") }
            }
            "stat" -> {
                val avg = bookDao.getAveragePages()
                Log.d(tag, "Среднее число страниц: $avg")
            }
            "join" -> {
                val authorsWithBooks = authorDao.getAuthorsWithBooks()
                authorsWithBooks.forEach { awb ->
                    Log.d(tag, "Автор: ${awb.author.name}")
                    awb.books.forEach { book -> Log.d(tag, "  - ${book.title}") }
                }
            }
            else -> Log.d(tag, "Неизвестная команда")
        }
    }
}