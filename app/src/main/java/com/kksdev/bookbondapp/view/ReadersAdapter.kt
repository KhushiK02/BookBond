package com.kksdev.bookbondapp.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kksdev.bookbondapp.databinding.ReaderCardBinding
import com.kksdev.bookbondapp.model.AvatarProvider
import com.kksdev.bookbondapp.model.ReaderMatch

class ReadersAdapter(
    private val onReaderClick: (ReaderMatch) -> Unit
) : ListAdapter<ReaderMatch, ReadersAdapter.ReaderViewHolder>(DiffCallback) {

    class ReaderViewHolder(val binding: ReaderCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReaderViewHolder {
        val binding = ReaderCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReaderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReaderViewHolder, position: Int) {
        val match = getItem(position)
        val card = holder.binding

        card.readerName.text = match.user.userName ?: "Reader"
        card.readerMatch.text = "${match.matchPercent}%"
        card.readerAvatar.setImageResource(AvatarProvider.getImageRes(match.user.selectedAvatar))

        card.readerGenres.text = if (match.commonGenres.isEmpty()) {
            "No genres in common"
        } else {
            "Both like: " + match.commonGenres.joinToString(", ")
        }

        card.root.setOnClickListener { onReaderClick(match) }
    }

    object DiffCallback : DiffUtil.ItemCallback<ReaderMatch>() {
        override fun areItemsTheSame(oldItem: ReaderMatch, newItem: ReaderMatch) =
            oldItem.user.id == newItem.user.id
        override fun areContentsTheSame(oldItem: ReaderMatch, newItem: ReaderMatch) =
            oldItem == newItem
    }
}