package com.example.pr8_adarchenko

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.pr8_adarchenko.database.AppDatabase
import com.example.pr8_adarchenko.utils.Console
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getInstance(this)
        val console = Console(db)

        val script = listOf(
            "add Толстой Россия Война_и_мир 1869 1225",
            "add Достоевский Россия Преступление_и_наказание 1866 671",
            "add Пушкин Россия Евгений_Онегин 1833 224",
            "addmany 5",
            "list",
            "find 2000 1900",
            "stat",
            "join",
            "update 1 Новая_книга",
            "delete 2",
            "add 999",
            "delete 999",
            "find abc 0",
            "stat",
            "list"
        )

        lifecycleScope.launch(Dispatchers.IO) {
            console.run(script)
        }
    }
}