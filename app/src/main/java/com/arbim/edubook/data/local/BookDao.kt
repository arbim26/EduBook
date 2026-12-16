package com.arbim.edubook.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBook(book: SavedBookEntity): Long

    @Update
    suspend fun updateBook(book: SavedBookEntity)

    @Delete
    suspend fun deleteBook(book: SavedBookEntity)

    @Query("SELECT * FROM saved_books ORDER BY saved_at DESC")
    fun getAllSavedBooks(): Flow<List<SavedBookEntity>>

    @Query("SELECT * FROM saved_books WHERE work_id = :workId LIMIT 1")
    suspend fun getBookById(workId: String): SavedBookEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM saved_books WHERE work_id = :workId)")
    fun isBookSaved(workId: String): Flow<Boolean>

    @Query("DELETE FROM saved_books WHERE work_id = :workId")
    suspend fun deleteBookById(workId: String)

    @Query("SELECT COUNT(*) FROM saved_books")
    fun getSavedBooksCount(): Flow<Int>
}
