package com.example.cattleinsurance.utils

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

object MissingCaseViewHelper {

    fun showMissingCaseError(
        activity: Activity,
        rootView: ViewGroup,
        message: String = "Required case details missing or record not found.",
        onBackClicked: (() -> Unit)? = null
    ) {
        rootView.removeAllViews()

        val layout = LinearLayout(activity).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.parseColor("#F8F9FA"))
        }

        val tvIcon = TextView(activity).apply {
            text = "⚠️"
            textSize = 48f
            gravity = Gravity.CENTER
        }

        val tvTitle = TextView(activity).apply {
            text = "Case Details Missing"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A1A"))
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 12)
        }

        val tvMessage = TextView(activity).apply {
            text = message
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }

        val btnBackToQueue = Button(activity).apply {
            text = "Back to Queue"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#0072BC"))
            setPadding(32, 16, 32, 16)
            setOnClickListener {
                if (onBackClicked != null) {
                    onBackClicked()
                } else {
                    activity.finish()
                }
            }
        }

        layout.addView(tvIcon)
        layout.addView(tvTitle)
        layout.addView(tvMessage)
        layout.addView(btnBackToQueue)

        rootView.addView(layout)
    }
}
