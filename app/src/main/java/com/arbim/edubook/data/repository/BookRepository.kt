package com.arbim.edubook.data.repository

import com.arbim.edubook.data.local.BookDao
import com.arbim.edubook.data.local.ReadingStatus
import com.arbim.edubook.data.local.SavedBookEntity
import com.arbim.edubook.data.remote.ApiService
import com.arbim.edubook.data.remote.BookDoc
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
    object Loading : ApiResult<Nothing>()
}

class BookRepository(
    private val apiService: ApiService,
    private val bookDao: BookDao
) {

    // ── Remote ──────────────────────────────────────────────────────────────

    suspend fun searchBooks(query: String): ApiResult<List<BookDoc>> {
        return try {
            val response = apiService.searchBooks(query)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body.docs)
                } else {
                    ApiResult.Error("Respons kosong dari server.")
                }
            } else {
                ApiResult.Error("Error ${response.code()}: ${response.message()}")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung. Periksa koneksi internet Anda.")
        } catch (e: Exception) {
            ApiResult.Error("Gagal memuat data: ${e.localizedMessage}")
        }
    }

    // ── Local ────────────────────────────────────────────────────────────────

    fun getAllSavedBooks(): Flow<List<SavedBookEntity>> = bookDao.getAllSavedBooks()

    fun isBookSaved(workId: String): Flow<Boolean> = bookDao.isBookSaved(workId)

    suspend fun saveBook(book: SavedBookEntity): Boolean {
        val result = bookDao.insertBook(book)
        return result != -1L
    }

    suspend fun updateBookNotes(workId: String, notes: String, status: ReadingStatus) {
        val existing = bookDao.getBookById(workId) ?: return
        bookDao.updateBook(existing.copy(personalNotes = notes, readingStatus = status))
    }

    suspend fun deleteBook(book: SavedBookEntity) = bookDao.deleteBook(book)

    suspend fun deleteBookById(workId: String) = bookDao.deleteBookById(workId)

    suspend fun getBookById(workId: String): SavedBookEntity? = bookDao.getBookById(workId)
}
