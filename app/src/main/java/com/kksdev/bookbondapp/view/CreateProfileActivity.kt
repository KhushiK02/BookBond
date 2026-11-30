package com.kksdev.bookbondapp.view

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityCreateProfileBinding
import com.kksdev.bookbondapp.model.User
import com.google.firebase.database.FirebaseDatabase
import com.kksdev.bookbondapp.model.AvatarProvider
import com.kksdev.bookbondapp.view_model.CreateProfileViewModel

class CreateProfileActivity : AppCompatActivity() {

    private lateinit var createProfileBinding: ActivityCreateProfileBinding

    private val calendar = Calendar.getInstance()

    private val profilevm: CreateProfileViewModel by viewModels()

    // Temporary: set to "1" so you can test before the avatar screen works
    private var selectedAvatar: String? = null

    private val avatarLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val id = result.data?.getStringExtra(ChooseAvatarActivity.EXTRA_AVATAR_ID)
            if (id != null) {
                selectedAvatar = id
                createProfileBinding.profileImage.setImageResource(AvatarProvider.getImageRes(id))
            }
        }
    }

    companion object {
        const val EXTRA_EDIT_MODE = "extra_edit_mode"
    }

    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createProfileBinding = ActivityCreateProfileBinding.inflate(layoutInflater)
        val view = createProfileBinding.root

        enableEdgeToEdge()
        setContentView(view)

        isEditMode = intent.getBooleanExtra(EXTRA_EDIT_MODE, false)
        // In edit mode there are more screens after this one
        if (isEditMode) {
            createProfileBinding.createprofile.text = "Next"
        }
        if (isEditMode && savedInstanceState == null) {
            profilevm.loadProfile()   // fetch the current data to fill the form
        }

        observeViewModel()


        createProfileBinding.profilecard.setOnClickListener {
            val intent = Intent(this, ChooseAvatarActivity::class.java)
            intent.putExtra(ChooseAvatarActivity.EXTRA_AVATAR_ID, selectedAvatar)
            avatarLauncher.launch(intent)
        }

            createProfileBinding.dob.setOnClickListener {
                showDatePicker()
            }

            createProfileBinding.createprofile.setOnClickListener {
                profilevm.saveProfile(
                    userName = createProfileBinding.username.text.toString().trim(),
                    dob = createProfileBinding.dob.text.toString(),
                    bio = createProfileBinding.Bio.text.toString().trim(),
                    avatar = selectedAvatar
                )
            }

            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
    }

    fun showDatePicker() {

        val datePickerDialog = DatePickerDialog(
            this,
            { DatePicker, year: Int, Month: Int, Day: Int ->
                createProfileBinding.dob.setText("$Day/${Month + 1}/$year")
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        // no birthdays in the future
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    fun observeViewModel() {
        profilevm.isLoading.observe(this) { loading ->
            createProfileBinding.createprofile.isEnabled = !loading
        }

        profilevm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        profilevm.profileSaved.observe(this) { saved ->
            if (saved) {
                // Both modes go to the Genre screen next; the flag tells it which mode
                val intent = Intent(this, GenreActivity::class.java)
                intent.putExtra(EXTRA_EDIT_MODE, isEditMode)
                startActivity(intent)
                finish()
            }
        }

// Fills the form with the saved data (only used in edit mode)
        profilevm.user.observe(this) { user ->
            createProfileBinding.username.setText(user.userName)
            createProfileBinding.dob.setText(user.dob)
            createProfileBinding.Bio.setText(user.bio)
            selectedAvatar = user.selectedAvatar
            createProfileBinding.profileImage.setImageResource(
                AvatarProvider.getImageRes(user.selectedAvatar)
            )
        }
    }
}