package com.example.messenger.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.messenger.R
import com.example.messenger.model.Message
import java.text.SimpleDateFormat
import java.util.Locale

class MessageAdapter(private val currentUserId: String) :
    RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    private val messages = mutableListOf<Message>()
    private val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun submitList(newList: List<Message>) {
        messages.clear()
        messages.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_message, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messages[position]
        val isMine = message.senderId == currentUserId
        holder.bind(message, isMine, dateFormat)
    }

    override fun getItemCount() = messages.size

    class MessageViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val bubble: TextView = itemView.findViewById(R.id.messageBubble)
        private val time: TextView = itemView.findViewById(R.id.messageTime)
        private val name: TextView = itemView.findViewById(R.id.messageName)

        fun bind(msg: Message, isMine: Boolean, format: SimpleDateFormat) {
            bubble.text = msg.text
            time.text = format.format(msg.timestamp)
            if (isMine) {
                bubble.setBackgroundResource(R.drawable.bubble_me)
                name.visibility = android.view.View.GONE
            } else {
                bubble.setBackgroundResource(R.drawable.bubble_other)
                name.text = msg.senderName
                name.visibility = android.view.View.VISIBLE
            }
        }
    }
}