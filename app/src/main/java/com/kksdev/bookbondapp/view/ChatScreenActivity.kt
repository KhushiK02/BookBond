package com.kksdev.bookbondapp.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.kksdev.bookbondapp.databinding.ActivityChatScreenBinding
import com.kksdev.bookbondapp.model.AvatarProvider
import com.kksdev.bookbondapp.view_model.ChatViewModel

class ChatScreenActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_USER_NAME = "extra_user_name"
        const val EXTRA_USER_AVATAR = "extra_user_avatar"
    }

    private lateinit var chatBinding: ActivityChatScreenBinding
    private val chatvm: ChatViewModel by viewModels()
    private lateinit var messagesAdapter: MessagesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        chatBinding = ActivityChatScreenBinding.inflate(layoutInflater)
        setContentView(chatBinding.root)

        val otherId = intent.getStringExtra(EXTRA_USER_ID)
        if (otherId == null) {
            finish()
            return
        }

        // Header
        chatBinding.tvName.text = intent.getStringExtra(EXTRA_USER_NAME) ?: "Reader"
        chatBinding.ivAvatar.setImageResource(
            AvatarProvider.getImageRes(intent.getStringExtra(EXTRA_USER_AVATAR))
        )
        chatBinding.topBar.btnBack.setOnClickListener { finish() }

        // Message list: newest at the bottom, like every chat app
        messagesAdapter = MessagesAdapter(chatvm.myId)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        chatBinding.rvMessages.layoutManager = layoutManager
        chatBinding.rvMessages.adapter = messagesAdapter

        chatBinding.btnSend.setOnClickListener {
            chatvm.send(chatBinding.etMessage.text.toString())
            chatBinding.etMessage.text.clear()
        }

        chatvm.chatMessages.observe(this) { messages ->
            messagesAdapter.submitList(messages) {
                // Runs after the list is updated: jump to the newest message
                if (messages.isNotEmpty()) {
                    chatBinding.rvMessages.scrollToPosition(messages.size - 1)
                }
            }
        }

        chatvm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        chatvm.start(otherId)

        // Padding for the status bar, navigation bar AND the keyboard
        ViewCompat.setOnApplyWindowInsetsListener(chatBinding.main) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }
}