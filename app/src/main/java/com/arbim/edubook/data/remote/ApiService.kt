package com.arbim.edubook.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 30,
        @Query("fields") fields: String = "key,title,author_name,first_publish_year,cover_i,subject,publisher"
    ): Response<BookSearchResponse>
}
