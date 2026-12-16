package com.arbim.edubook.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.arbim.edubook.R
import com.arbim.edubook.data.remote.BookDoc
import com.arbim.edubook.databinding.ItemBookExploreBinding

class ExploreAdapter(
    private val onSaveClick: (BookDoc) -> Unit
) : ListAdapter<BookDoc, ExploreAdapter.ExploreViewHolder>(DIFF_CALLBACK) {

    // Track which items are already saved
    private val savedWorkIds = mutableSetOf<String>()

    fun updateSavedStatus(ids: Set<String>) {
        val changed = savedWorkIds != ids
        savedWorkIds.clear()
        savedWorkIds.addAll(ids)
        if (changed) notifyItemRangeChanged(0, itemCount, PAYLOAD_SAVED_STATUS)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExploreViewHolder {
        val binding = ItemBookExploreBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ExploreViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExploreViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(
        holder: ExploreViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.contains(PAYLOAD_SAVED_STATUS)) {
            holder.updateSaveButton(getItem(position))
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    inner class ExploreViewHolder(
        private val binding: ItemBookExploreBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(book: BookDoc) {
            with(binding) {
                tvTitle.text = book.title
                tvAuthor.text = book.getAuthorsFormatted()
                tvYear.text = book.firstPublishYear?.toString()
                    ?: root.context.getString(R.string.year_unknown)

                Glide.with(root.context)
                    .load(book.getCoverUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(ivCover)

                updateSaveButton(book)
                btnSave.setOnClickListener { onSaveClick(book) }
            }
        }

        fun updateSaveButton(book: BookDoc) {
            val isSaved = savedWorkIds.contains(book.getWorkId())
            binding.btnSave.apply {
                isEnabled = !isSaved
                text = if (isSaved)
                    context.getString(R.string.already_saved)
                else
                    context.getString(R.string.save_to_list)
                alpha = if (isSaved) 0.6f else 1.0f
            }
        }
    }

    companion object {
        private const val PAYLOAD_SAVED_STATUS = "payload_saved_status"

        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<BookDoc>() {
            override fun areItemsTheSame(oldItem: BookDoc, newItem: BookDoc): Boolean =
                oldItem.key == newItem.key

            override fun areContentsTheSame(oldItem: BookDoc, newItem: BookDoc): Boolean =
                oldItem == newItem
        }
    }
}
