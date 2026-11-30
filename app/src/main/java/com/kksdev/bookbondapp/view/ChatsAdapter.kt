package com.kksdev.bookbondapp.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kksdev.bookbondapp.databinding.ReaderCardBinding
import com.kksdev.bookbondapp.model.AvatarProvider
import com.kksdev.bookbondapp.model.User

class ChatsAdapter(
    private val onChatClick: (User) -> Unit
) : ListAdapter<User, ChatsAdapter.ChatViewHolder>(DiffCallback) {

    class ChatViewHolder(val binding: ReaderCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ReaderCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val user = getItem(position)
        val card = holder.binding

        card.readerName.text = user.userName ?: "Reader"
        card.readerGenres.text = "Tap to chat"
        card.readerMatch.text = ""
        card.readerAvatar.setImageResource(AvatarProvider.getImageRes(user.selectedAvatar))

        card.root.setOnClickListener { onChatClick(user) }
    }

    object DiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
    }
}