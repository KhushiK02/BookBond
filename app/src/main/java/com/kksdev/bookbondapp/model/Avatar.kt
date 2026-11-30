package com.kksdev.bookbondapp.model

import com.kksdev.bookbondapp.R //

data class Avatar(
    val avatarId: Int,             // what we save in Firebase, e.g. "avatar_3"
    val avatarImageResId: Int     // the picture inside the app, e.g. R.drawable.avatar_3
)

//object means only one copy of this list exists in the whole app, so every screen uses the same list.
object AvatarProvider {
    val avatars = listOf(
        Avatar(1, R.drawable.collector),
        Avatar(2, R.drawable.companion),
        Avatar(3, R.drawable.cozy_reader),
        Avatar(4, R.drawable.daydreamer),
        Avatar(5, R.drawable.explorer),
        Avatar(6, R.drawable.late_nighter),
        Avatar(7, R.drawable.planner),
        Avatar(8, R.drawable.re_reader),
        Avatar(9, R.drawable.speedster)
    )

    // Turns a saved ID back into a picture
    // getImageRes() is the translator. Any screen can give it "avatar_3" and get back the right picture.
    fun getImageRes(id: String?): Int {
        return avatars.find { it.avatarId.toString() == id }?.avatarImageResId
            ?: R.drawable.person
        /* The ?: R.drawable.avatar_1 part is a safety net. If the ID is missing or wrong,
         the app shows a default avatar instead of crashing. */
    }
}