package com.kksdev.bookbondapp.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityConnectionRequestBinding
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kksdev.bookbondapp.view_model.RequestsViewModel

class ConnectionRequestActivity : AppCompatActivity() {

    lateinit var requestBinding: ActivityConnectionRequestBinding
    private val requestsvm: RequestsViewModel by viewModels()
    private lateinit var requestsAdapter: RequestsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        requestBinding = ActivityConnectionRequestBinding.inflate(layoutInflater)
        val view = requestBinding.root
        setContentView(view)

        // Opened from Profile, so back simply closes this screen
        requestBinding.topBar.btnBack.setOnClickListener { finish() }

        requestsAdapter = RequestsAdapter(
            onAccept = { request -> requestsvm.accept(request) },
            onReject = { request -> requestsvm.reject(request) }
        )
        requestBinding.rvRequests.layoutManager = LinearLayoutManager(this)
        requestBinding.rvRequests.adapter = requestsAdapter

        requestsvm.requests.observe(this) { requests ->
            requestsAdapter.submitList(requests)
            requestBinding.tvEmpty.visibility = if (requests.isEmpty()) View.VISIBLE else View.GONE
        }

        requestsvm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        requestBinding.bottomNav.setOnItemSelectedListener { menuItem ->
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
        requestsvm.loadRequests()
    }
}