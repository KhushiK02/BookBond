package com.kksdev.bookbondapp.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.databinding.ActivityReaderProfileBinding
import com.kksdev.bookbondapp.model.AvatarProvider
import com.kksdev.bookbondapp.model.ConnectionStatus
import com.kksdev.bookbondapp.view_model.ReaderProfileViewModel
import android.content.Intent
import androidx.recyclerview.widget.LinearLayoutManager

class ReaderProfileActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_MATCH_PERCENT = "extra_match_percent"
    }

    private lateinit var readerBinding: ActivityReaderProfileBinding
    private val readervm: ReaderProfileViewModel by viewModels()
    private val booksAdapter = PopularBooksAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        readerBinding = ActivityReaderProfileBinding.inflate(layoutInflater)
        setContentView(readerBinding.root)

        // Read what the Discover screen sent
        val readerId = intent.getStringExtra(EXTRA_USER_ID)
        val matchPercent = intent.getIntExtra(EXTRA_MATCH_PERCENT, 0)

        if (readerId == null) {
            finish()
            return
        }

        readerBinding.tvMatch.text = "$matchPercent% reading match"
        readerBinding.btnBack.setOnClickListener { finish() }

        readerBinding.btnConnect.setOnClickListener {
            if (readervm.status.value == ConnectionStatus.CONNECTED) {
                val reader = readervm.reader.value
                val intent = Intent(this, ChatScreenActivity::class.java)
                intent.putExtra(ChatScreenActivity.EXTRA_USER_ID, readerId)
                intent.putExtra(ChatScreenActivity.EXTRA_USER_NAME, reader?.userName)
                intent.putExtra(ChatScreenActivity.EXTRA_USER_AVATAR, reader?.selectedAvatar)
                startActivity(intent)
            } else {
                readerBinding.btnConnect.isEnabled = false   // stops a double tap
                readervm.onButtonClick()
            }
        }

        // Books in one horizontal row
        readerBinding.rvBooks.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        readerBinding.rvBooks.adapter = booksAdapter

        observeViewModel()
        readervm.load(readerId)

        ViewCompat.setOnApplyWindowInsetsListener(readerBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun observeViewModel() {
        readervm.reader.observe(this) { user ->
            readerBinding.tvName.text = user.userName ?: "Reader"
            readerBinding.tvBio.text = user.bio?.takeIf { it.isNotBlank() } ?: "No bio yet"
            readerBinding.ivAvatar.setImageResource(AvatarProvider.getImageRes(user.selectedAvatar))
            GenreChips.show(readerBinding.chipGroupGenres, user.selectedGenres.orEmpty())
            booksAdapter.submitList(user.selectedBooks.orEmpty().values.toList())
        }

        readervm.commonBooks.observe(this) { titles ->
            readerBinding.tvCommonBooks.text = if (titles.isEmpty()) {
                ""
            } else {
                "You both picked: " + titles.joinToString(", ")
            }
        }

        // The button's text and state depend on the connection status
        readervm.status.observe(this) { status ->
            val button = readerBinding.btnConnect
            when (status) {
                ConnectionStatus.NONE -> {
                    button.text = "Connect"
                    button.isEnabled = true
                }
                ConnectionStatus.REQUEST_SENT -> {
                    button.text = "Request sent"
                    button.isEnabled = false
                }
                ConnectionStatus.REQUEST_RECEIVED -> {
                    button.text = "Accept request"
                    button.isEnabled = true
                }
                ConnectionStatus.CONNECTED -> {
                    button.text = "Message"
                    button.isEnabled = true
                }
            }
        }

        readervm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }
}