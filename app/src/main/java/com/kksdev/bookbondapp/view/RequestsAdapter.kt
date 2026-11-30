package com.kksdev.bookbondapp.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kksdev.bookbondapp.databinding.RequestCardBinding
import com.kksdev.bookbondapp.model.AvatarProvider
import com.kksdev.bookbondapp.model.ConnectionRequest

class RequestsAdapter(
    private val onAccept: (ConnectionRequest) -> Unit,
    private val onReject: (ConnectionRequest) -> Unit
) : ListAdapter<ConnectionRequest, RequestsAdapter.RequestViewHolder>(DiffCallback) {

    class RequestViewHolder(val binding: RequestCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val binding = RequestCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RequestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = getItem(position)
        val card = holder.binding

        card.requestName.text = request.fromName ?: "Reader"
        card.requestAvatar.setImageResource(AvatarProvider.getImageRes(request.fromAvatar))

        card.btnAccept.setOnClickListener { onAccept(request) }
        card.btnReject.setOnClickListener { onReject(request) }
    }

    object DiffCallback : DiffUtil.ItemCallback<ConnectionRequest>() {
        override fun areItemsTheSame(oldItem: ConnectionRequest, newItem: ConnectionRequest) =
            oldItem.fromId == newItem.fromId
        override fun areContentsTheSame(oldItem: ConnectionRequest, newItem: ConnectionRequest) =
            oldItem == newItem
    }
}