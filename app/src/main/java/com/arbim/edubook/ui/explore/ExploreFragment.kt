package com.arbim.edubook.ui.explore

import com.arbim.edubook.ui.viewmodel.ViewModelFactory
import android.os.Bundle
import androidx.appcompat.widget.SearchView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.arbim.edubook.R
import com.arbim.edubook.databinding.FragmentExploreBinding
import com.arbim.edubook.ui.adapter.ExploreAdapter
import com.arbim.edubook.ui.viewmodel.BookViewModel
import com.arbim.edubook.ui.viewmodel.ExploreUiState
import com.arbim.edubook.ui.viewmodel.SaveUiEvent
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ExploreFragment : Fragment() {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookViewModel by activityViewModels {
        ViewModelFactory(requireContext().applicationContext)
    }
    private lateinit var exploreAdapter: ExploreAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchView()
        observeState()
    }

    private fun setupRecyclerView() {
        exploreAdapter = ExploreAdapter(onSaveClick = { book ->
            viewModel.saveBook(book)
        })
        binding.rvBooks.apply {
            adapter = exploreAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }

    private fun setupSearchView() {
        binding.searchView.setQuery(viewModel.currentQuery.value, false)
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.searchBooks(query.orEmpty().trim())
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?) = false
        })
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Explore UI state
                launch {
                    viewModel.exploreState.collectLatest { state ->
                        handleUiState(state)
                    }
                }

                // Saved book IDs for button state update
                launch {
                    viewModel.savedBooks.collectLatest { savedList ->
                        exploreAdapter.updateSavedStatus(savedList.map { it.workId }.toSet())
                    }
                }

                // One-shot save events
                launch {
                    viewModel.saveEvent.collectLatest { event ->
                        event ?: return@collectLatest
                        val message = when (event) {
                            is SaveUiEvent.Success ->
                                getString(R.string.snack_saved_success, event.title)
                            is SaveUiEvent.AlreadySaved ->
                                getString(R.string.snack_already_saved, event.title)
                            is SaveUiEvent.Error -> event.message
                        }
                        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
                        viewModel.consumeSaveEvent()
                    }
                }

            }
        }
    }

    private fun handleUiState(state: ExploreUiState) {
        with(binding) {
            progressBar.isVisible = state is ExploreUiState.Loading
            rvBooks.isVisible = state is ExploreUiState.Success
            layoutEmpty.isVisible = state is ExploreUiState.Empty
            layoutError.isVisible = state is ExploreUiState.Error

            when (state) {
                is ExploreUiState.Success -> {
                    exploreAdapter.submitList(state.books)
                }
                is ExploreUiState.Empty -> {
                    tvEmptyMessage.text = getString(R.string.empty_search_result, state.query)
                }
                is ExploreUiState.Error -> {
                    tvErrorMessage.text = state.message
                    btnRetry.setOnClickListener {
                        viewModel.searchBooks(viewModel.currentQuery.value)
                    }
                }
                else -> {}
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
