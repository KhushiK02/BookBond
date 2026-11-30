package com.kksdev.bookbondapp.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ItemPopularBookBinding
import com.kksdev.bookbondapp.model.Books

class PopularBooksAdapter :
    ListAdapter<Books, PopularBooksAdapter.PopularViewHolder>(DiffCallback) {

    class PopularViewHolder(val binding: ItemPopularBookBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularViewHolder {
        val binding = ItemPopularBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PopularViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PopularViewHolder, position: Int) {
        val book = getItem(position)
        val item = holder.binding

        item.popularBookTitle.text = book.book_name ?: "Unknown title"
        item.popularBookAuthor.text = book.author ?: "Unknown author"

        Glide.with(item.popularBookCover)
            .load(book.cover_image)
            .placeholder(R.drawable.bookbond_logo_ws)
            .error(R.drawable.bookbond_logo_ws)
            .into(item.popularBookCover)
    }

    object DiffCallback : DiffUtil.ItemCallback<Books>() {
        override fun areItemsTheSame(oldItem: Books, newItem: Books) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Books, newItem: Books) = oldItem == newItem
    }
}