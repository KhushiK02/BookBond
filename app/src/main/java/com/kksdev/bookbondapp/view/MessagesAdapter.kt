package com.kksdev.bookbondapp.view

import android.content.res.ColorStateList
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ItemMessageBinding
import com.kksdev.bookbondapp.model.Message

class MessagesAdapter(
    private val myId: String?
) : ListAdapter<Message, MessagesAdapter.MessageViewHolder>(DiffCallback) {

    class MessageViewHolder(val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = getItem(position)
        val row = holder.binding
        val context = row.root.context

        val isMine = message.senderId == myId

        row.messageText.text = message.text

        // My messages on the right in gold, theirs on the left in the card colour
        row.messageRow.gravity = if (isMine) Gravity.END else Gravity.START

        val bubbleColor = if (isMine) R.color.gold else R.color.card_bg
        val textColor = if (isMine) R.color.on_gold else R.color.black

        row.messageText.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, bubbleColor))
        row.messageText.setTextColor(ContextCompat.getColor(context, textColor))
    }

    object DiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(oldItem: Message, newItem: Message) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Message, newItem: Message) = oldItem == newItem
    }
}