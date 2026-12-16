package com.arbim.edubook.data.local

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

enum class ReadingStatus(val displayName: String) {
    BELUM_DIBACA("Belum Dibaca"),
    SEDANG_DIBACA("Sedang Dibaca"),
    SELESAI("Selesai")
}

@Parcelize
@Entity(tableName = "saved_books")
data class SavedBookEntity(
    @PrimaryKey
    @ColumnInfo(name = "work_id")
    val workId: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "authors")
    val authors: String,

    @ColumnInfo(name = "publish_year")
    val publishYear: Int?,

    @ColumnInfo(name = "cover_url")
    val coverUrl: String?,

    @ColumnInfo(name = "personal_notes")
    val personalNotes: String = "",

    @ColumnInfo(name = "reading_status")
    val readingStatus: ReadingStatus = ReadingStatus.BELUM_DIBACA,

    @ColumnInfo(name = "saved_at")
    val savedAt: Long = System.currentTimeMillis()
) : Parcelable
