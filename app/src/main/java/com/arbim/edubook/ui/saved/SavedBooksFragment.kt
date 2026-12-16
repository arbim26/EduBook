package com.arbim.edubook.ui.saved

import com.arbim.edubook.ui.viewmodel.ViewModelFactory
import android.os.Bundle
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
import com.arbim.edubook.data.local.SavedBookEntity
import com.arbim.edubook.databinding.FragmentSavedBooksBinding
import com.arbim.edubook.ui.adapter.SavedBooksAdapter
import com.arbim.edubook.ui.viewmodel.BookViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SavedBooksFragment : Fragment() {

    private var _binding: FragmentSavedBooksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookViewModel by activityViewModels {
        ViewModelFactory(requireContext().applicationContext)
    }
    private lateinit var savedAdapter: SavedBooksAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedBooksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeSavedBooks()
    }

    private fun setupRecyclerView() {
        savedAdapter = SavedBooksAdapter(
            onEditClick = { book -> showEditDialog(book) },
            onDeleteClick = { book -> showDeleteConfirmation(book) }
        )
        binding.rvSavedBooks.apply {
            adapter = savedAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }

    private fun observeSavedBooks() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.savedBooks.collectLatest { books ->
                    savedAdapter.submitList(books)
                    binding.rvSavedBooks.isVisible = books.isNotEmpty()
                    binding.layoutEmptySaved.isVisible = books.isEmpty()
                    binding.tvSavedCount.text = resources.getQuantityString(
                        R.plurals.saved_books_count, books.size, books.size
                    )
                }
            }
        }
    }

    private fun showEditDialog(book: SavedBookEntity) {
        EditNotesDialog.newInstance(book).show(childFragmentManager, EditNotesDialog.TAG)
    }

    private fun showDeleteConfirmation(book: SavedBookEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.dialog_delete_title))
            .setMessage(getString(R.string.dialog_delete_message, book.title))
            .setPositiveButton(getString(R.string.dialog_delete_confirm)) { _, _ ->
                viewModel.deleteBook(book)
            }
            .setNegativeButton(getString(R.string.dialog_cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
