package com.kksdev.bookbondapp.view

import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.kksdev.bookbondapp.R

// Draws a list of genres as gold-outlined chips. Used by both profile screens.
object GenreChips {

    fun show(chipGroup: ChipGroup, genres: List<String>) {
        val context = chipGroup.context

        // Remove old chips first. Your Profile screen reloads every time it is
        // shown, so without this the chips would appear twice.
        chipGroup.removeAllViews()

        for (genre in genres) {
            val chip = Chip(context).apply {
                text = genre

                // Display only: the chip can't be tapped or ticked
                isClickable = false
                isCheckable = false

                // Same look as the genre chips on your Book screen
                chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.bg_color)
                )
                chipStrokeColor = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.gold)
                )
                chipStrokeWidth = context.resources.displayMetrics.density   // = 1dp
                setTextColor(ContextCompat.getColor(context, R.color.text_color))

                // Chips add invisible space to reach a 48dp touch size.
                // These chips aren't tappable, so remove it and keep the rows tight.
                setEnsureMinTouchTargetSize(false)
            }
            chipGroup.addView(chip)
        }
    }
}