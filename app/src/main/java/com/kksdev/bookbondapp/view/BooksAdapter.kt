package com.kksdev.bookbondapp.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.BooksCardBinding
import com.kksdev.bookbondapp.model.Books

class BooksAdapter(
    private val isSelected: (Books) -> Boolean,
    private val onBookClick: (Books) -> Unit
) : ListAdapter<Books, BooksAdapter.BookViewHolder>(DiffCallback) {

    class BookViewHolder(val binding: BooksCardBinding) : RecyclerView.ViewHolder(binding.root)

    // Make a NEW empty card (called only a few times)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = BooksCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    // Fill an existing card with one book's data (called again and again while scrolling)
    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = getItem(position)
        val card = holder.binding

        card.bookTitle.text = book.book_name ?: "Unknown title"
        card.bookAuthor.text = book.author ?: "Unknown author"
        card.bookGenre.text = book.genre ?: ""

        card.bookCheck.isClickable = false        // the whole card handles the tap
        card.bookCheck.isChecked = isSelected(book)

        Glide.with(card.bookCover)
            .load(book.cover_image)
            .placeholder(R.drawable.bookbond_logo_ws)
            .error(R.drawable.bookbond_logo_ws)
            .into(card.bookCover)

        card.root.setOnClickListener {
            onBookClick(book)
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos)
        }
    }

    // Tells the adapter what changed, so only those cards are redrawn
    object DiffCallback : DiffUtil.ItemCallback<Books>() {
        override fun areItemsTheSame(oldItem: Books, newItem: Books) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Books, newItem: Books) = oldItem == newItem
    }
}