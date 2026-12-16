package com.arbim.edubook.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arbim.edubook.data.local.AppDatabase
import com.arbim.edubook.data.remote.RetrofitClient
import com.arbim.edubook.data.repository.BookRepository

class ViewModelFactory(context: Context) : ViewModelProvider.Factory {

    private val repository: BookRepository by lazy {
        val database = AppDatabase.getDatabase(context.applicationContext)
        BookRepository(
            apiService = RetrofitClient.apiService,
            bookDao = database.bookDao()
        )
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookViewModel::class.java)) {
            return BookViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
