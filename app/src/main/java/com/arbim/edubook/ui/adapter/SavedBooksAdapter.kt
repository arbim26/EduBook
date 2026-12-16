package com.arbim.edubook.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.arbim.edubook.R
import com.arbim.edubook.data.local.ReadingStatus
import com.arbim.edubook.data.local.SavedBookEntity
import com.arbim.edubook.databinding.ItemBookSavedBinding

class SavedBooksAdapter(
    private val onEditClick: (SavedBookEntity) -> Unit,
    private val onDeleteClick: (SavedBookEntity) -> Unit
) : ListAdapter<SavedBookEntity, SavedBooksAdapter.SavedViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedViewHolder {
        val binding = ItemBookSavedBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SavedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SavedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SavedViewHolder(
        private val binding: ItemBookSavedBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(book: SavedBookEntity) {
            with(binding) {
                tvTitle.text = book.title
                tvAuthor.text = book.authors
                tvYear.text = book.publishYear?.toString()
                    ?: root.context.getString(R.string.year_unknown)

                // Notes preview
                if (book.personalNotes.isNotBlank()) {
                    tvNotesPreview.text = book.personalNotes
                    tvNotesPreview.visibility = android.view.View.VISIBLE
                } else {
                    tvNotesPreview.visibility = android.view.View.GONE
                }

                // Reading status chip
                chipStatus.apply {
                    text = book.readingStatus.displayName
                    val (bgColor, textColor) = when (book.readingStatus) {
                        ReadingStatus.BELUM_DIBACA -> Pair(
                            R.color.status_unread_bg,
                            R.color.status_unread_text
                        )
                        ReadingStatus.SEDANG_DIBACA -> Pair(
                            R.color.status_reading_bg,
                            R.color.status_reading_text
                        )
                        ReadingStatus.SELESAI -> Pair(
                            R.color.status_done_bg,
                            R.color.status_done_text
                        )
                    }
                    chipBackgroundColor = ContextCompat.getColorStateList(context, bgColor)
                    setTextColor(ContextCompat.getColor(context, textColor))
                }

                Glide.with(root.context)
                    .load(book.coverUrl)
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(ivCover)

                btnEdit.setOnClickListener { onEditClick(book) }
                btnDelete.setOnClickListener { onDeleteClick(book) }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<SavedBookEntity>() {
            override fun areItemsTheSame(
                oldItem: SavedBookEntity,
                newItem: SavedBookEntity
            ): Boolean = oldItem.workId == newItem.workId

            override fun areContentsTheSame(
                oldItem: SavedBookEntity,
                newItem: SavedBookEntity
            ): Boolean = oldItem == newItem
        }
    }
}
