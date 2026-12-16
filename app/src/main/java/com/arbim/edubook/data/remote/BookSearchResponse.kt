package com.arbim.edubook.data.remote

import com.google.gson.annotations.SerializedName

data class BookSearchResponse(
    @SerializedName("numFound") val numFound: Int = 0,
    @SerializedName("docs") val docs: List<BookDoc> = emptyList()
)

data class BookDoc(
    @SerializedName("key") val key: String = "",
    @SerializedName("title") val title: String = "Judul tidak tersedia",
    @SerializedName("author_name") val authorName: List<String>? = null,
    @SerializedName("first_publish_year") val firstPublishYear: Int? = null,
    @SerializedName("cover_i") val coverId: Long? = null,
    @SerializedName("subject") val subject: List<String>? = null,
    @SerializedName("publisher") val publisher: List<String>? = null
) {
    fun getAuthorsFormatted(): String =
        authorName?.take(2)?.joinToString(", ") ?: "Penulis tidak diketahui"

    fun getCoverUrl(): String? =
        coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }

    fun getWorkId(): String = key.removePrefix("/works/")
}
