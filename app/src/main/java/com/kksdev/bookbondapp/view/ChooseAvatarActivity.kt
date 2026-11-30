package com.kksdev.bookbondapp.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityChooseAvatarBinding

class ChooseAvatarActivity : AppCompatActivity() {

    companion object {
        // The "label" used to send the avatar ID back and forth between screens
        const val EXTRA_AVATAR_ID = "extra_avatar_id"
        private const val KEY_SELECTED = "key_selected_avatar"
    }

    lateinit var avatarBinding: ActivityChooseAvatarBinding

    // The avatar ID the user has tapped, e.g. "3". null = nothing picked yet
    private var selectedAvatarId: String? = null

    // Each card paired with its avatar ID (same IDs as AvatarProvider)
    private lateinit var avatarCards: Map<MaterialCardView, String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        avatarBinding = ActivityChooseAvatarBinding.inflate(layoutInflater)
        setContentView(avatarBinding.root)

        avatarCards = mapOf(
            avatarBinding.cardcollector to "1",
            avatarBinding.cardcompanion to "2",
            avatarBinding.cardcozyreaderr to "3",
            avatarBinding.carddaydreamer to "4",
            avatarBinding.cardexplorer to "5",
            avatarBinding.cardlateNighter to "6",
            avatarBinding.cardplanner to "7",
            avatarBinding.cardreReader to "8",
            avatarBinding.cardspeedster to "9"
        )

        // After rotation: use the saved pick. First open: use the avatar Create Profile sent us.
        selectedAvatarId = savedInstanceState?.getString(KEY_SELECTED)
            ?: intent.getStringExtra(EXTRA_AVATAR_ID)

        avatarCards.forEach { (card, id) ->
            card.setOnClickListener {
                selectedAvatarId = id
                highlightSelectedCard()
            }
        }
        highlightSelectedCard()

        avatarBinding.avatarbutton.setOnClickListener {
            val id = selectedAvatarId
            if (id == null) {
                Toast.makeText(this, "Please choose an avatar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Send the chosen ID back to Create Profile and close this screen
            val resultIntent = Intent().putExtra(EXTRA_AVATAR_ID, id)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Gold border on the picked card, no border on the rest
    private fun highlightSelectedCard() {
        val borderPx = (3 * resources.displayMetrics.density).toInt()  // 3dp in pixels
        avatarCards.forEach { (card, id) ->
            card.strokeWidth = if (id == selectedAvatarId) borderPx else 0
        }
    }

    // Saves the pick before the screen is recreated (rotation, dark mode switch)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED, selectedAvatarId)
    }
}