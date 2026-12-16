package com.arbim.edubook.ui.saved

import com.arbim.edubook.ui.viewmodel.ViewModelFactory
import android.app.Dialog
import android.os.Bundle
import androidx.core.os.BundleCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.arbim.edubook.R
import com.arbim.edubook.data.local.ReadingStatus
import com.arbim.edubook.data.local.SavedBookEntity
import com.arbim.edubook.databinding.DialogEditNotesBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class EditNotesDialog : DialogFragment() {

    private var _binding: DialogEditNotesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: com.arbim.edubook.ui.viewmodel.BookViewModel by activityViewModels {
        ViewModelFactory(requireContext().applicationContext)
    }

    private lateinit var book: SavedBookEntity

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogEditNotesBinding.inflate(layoutInflater)

        // Retrieve book from arguments
        book = BundleCompat.getParcelable(requireArguments(), ARG_BOOK, SavedBookEntity::class.java)
            ?: error("SavedBookEntity must be passed as argument")

        setupUi()

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.dialog_edit_title))
            .setView(binding.root)
            .setPositiveButton(getString(R.string.dialog_save)) { _, _ ->
                saveChanges()
            }
            .setNegativeButton(getString(R.string.dialog_cancel), null)
            .create()
    }

    private fun setupUi() {
        with(binding) {
            tvBookTitle.text = book.title
            tvBookAuthor.text = book.authors
            etNotes.setText(book.personalNotes)

            // Set reading status radio
            val checkedId = when (book.readingStatus) {
                ReadingStatus.BELUM_DIBACA -> R.id.rbUnread
                ReadingStatus.SEDANG_DIBACA -> R.id.rbReading
                ReadingStatus.SELESAI -> R.id.rbDone
            }
            rgReadingStatus.check(checkedId)
        }
    }

    private fun saveChanges() {
        val notes = binding.etNotes.text?.toString()?.trim() ?: ""
        val status = when (binding.rgReadingStatus.checkedRadioButtonId) {
            R.id.rbReading -> ReadingStatus.SEDANG_DIBACA
            R.id.rbDone -> ReadingStatus.SELESAI
            else -> ReadingStatus.BELUM_DIBACA
        }
        viewModel.updateBookNotes(book.workId, notes, status)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "EditNotesDialog"
        private const val ARG_BOOK = "arg_book"

        fun newInstance(book: SavedBookEntity): EditNotesDialog {
            return EditNotesDialog().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_BOOK, book)
                }
            }
        }
    }
}
