package com.kksdev.bookbondapp.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityChatsBinding
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kksdev.bookbondapp.view_model.ChatsViewModel

class ChatsActivity : AppCompatActivity() {

    lateinit var chatsBinding: ActivityChatsBinding
    private val chatsvm: ChatsViewModel by viewModels()
    private lateinit var chatsAdapter: ChatsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        chatsBinding = ActivityChatsBinding.inflate(layoutInflater)
        val view = chatsBinding.root
        setContentView(view)
        // Back goes to Home, same as Discover
        chatsBinding.topBar.btnBack.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        chatsAdapter = ChatsAdapter { user ->
            val intent = Intent(this, ChatScreenActivity::class.java)
            intent.putExtra(ChatScreenActivity.EXTRA_USER_ID, user.id)
            intent.putExtra(ChatScreenActivity.EXTRA_USER_NAME, user.userName)
            intent.putExtra(ChatScreenActivity.EXTRA_USER_AVATAR, user.selectedAvatar)
            startActivity(intent)
        }
        chatsBinding.rvChats.layoutManager = LinearLayoutManager(this)
        chatsBinding.rvChats.adapter = chatsAdapter

        chatsvm.connections.observe(this) { users ->
            chatsAdapter.submitList(users)
            chatsBinding.tvEmpty.visibility = if (users.isEmpty()) View.VISIBLE else View.GONE
        }

        chatsvm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

// Highlight the Chats tab (must be BEFORE the bottom nav listener)
        chatsBinding.bottomNav.selectedItemId = R.id.bottom_chats

        chatsBinding.bottomNav.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.bottom_home -> {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.bottom_discover -> {
                    val intent = Intent(this, DiscoverActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }

                R.id.bottom_chats -> {
                    val intent = Intent(this, ChatsActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.bottom_profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onResume() {
        super.onResume()
        chatsvm.loadConnections()
    }
}