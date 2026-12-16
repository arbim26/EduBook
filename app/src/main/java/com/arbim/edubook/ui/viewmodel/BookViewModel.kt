package com.arbim.edubook.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arbim.edubook.data.local.ReadingStatus
import com.arbim.edubook.data.local.SavedBookEntity
import com.arbim.edubook.data.remote.BookDoc
import com.arbim.edubook.data.repository.ApiResult
import com.arbim.edubook.data.repository.BookRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ── UI State ─────────────────────────────────────────────────────────────────

sealed class ExploreUiState {
    object Idle : ExploreUiState()
    object Loading : ExploreUiState()
    data class Success(val books: List<BookDoc>) : ExploreUiState()
    data class Empty(val query: String) : ExploreUiState()
    data class Error(val message: String) : ExploreUiState()
}

sealed class SaveUiEvent {
    data class Success(val title: String) : SaveUiEvent()
    data class AlreadySaved(val title: String) : SaveUiEvent()
    data class Error(val message: String) : SaveUiEvent()
}

// ── ViewModel ─────────────────────────────────────────────────────────────────

class BookViewModel(private val repository: BookRepository) : ViewModel() {

    // Explore tab state
    private val _exploreState = MutableStateFlow<ExploreUiState>(ExploreUiState.Idle)
    val exploreState: StateFlow<ExploreUiState> = _exploreState.asStateFlow()

    // Current search query
    private val _currentQuery = MutableStateFlow("")
    val currentQuery: StateFlow<String> = _currentQuery.asStateFlow()

    private var searchJob: Job? = null

    // Save event (one-shot)
    private val _saveEvent = MutableStateFlow<SaveUiEvent?>(null)
    val saveEvent: StateFlow<SaveUiEvent?> = _saveEvent.asStateFlow()

    // Saved books from Room (reactive)
    val savedBooks: StateFlow<List<SavedBookEntity>> = repository
        .getAllSavedBooks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        searchBooks("programming")
    }

    fun searchBooks(query: String) {
        if (query.isBlank()) return
        _currentQuery.value = query
        _exploreState.value = ExploreUiState.Loading
        searchJob?.cancel() // hasil lama tidak menimpa yang baru
        searchJob = viewModelScope.launch {
            when (val result = repository.searchBooks(query)) {
                is ApiResult.Success -> {
                    _exploreState.value = if (result.data.isEmpty()) {
                        ExploreUiState.Empty(query)
                    } else {
                        ExploreUiState.Success(result.data)
                    }
                }
                is ApiResult.Error -> {
                    _exploreState.value = ExploreUiState.Error(result.message)
                }
                is ApiResult.Loading -> { /* handled above */ }
            }
        }
    }

    fun saveBook(book: BookDoc) {
        viewModelScope.launch {
            val workId = book.getWorkId()
            val entity = SavedBookEntity(
                workId = workId,
                title = book.title,
                authors = book.getAuthorsFormatted(),
                publishYear = book.firstPublishYear,
                coverUrl = book.getCoverUrl()
            )
            val saved = repository.saveBook(entity)
            _saveEvent.value = if (saved) {
                SaveUiEvent.Success(book.title)
            } else {
                SaveUiEvent.AlreadySaved(book.title)
            }
        }
    }

    fun updateBookNotes(workId: String, notes: String, status: ReadingStatus) {
        viewModelScope.launch {
            repository.updateBookNotes(workId, notes, status)
        }
    }

    fun deleteBook(book: SavedBookEntity) {
        viewModelScope.launch {
            repository.deleteBook(book)
        }
    }

    fun isBookSaved(workId: String) = repository.isBookSaved(workId)

    fun consumeSaveEvent() {
        _saveEvent.value = null
    }

    fun resetToIdle() {
        _exploreState.value = ExploreUiState.Idle
    }
}
