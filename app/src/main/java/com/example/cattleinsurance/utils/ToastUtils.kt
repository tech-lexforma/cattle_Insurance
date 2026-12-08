package com.example.cattleinsurance.utils

import android.app.Activity
import android.view.View
import com.google.android.material.snackbar.Snackbar

object ToastUtils {

    fun showToastWithoutIcon(activity: Activity, message: String) {
        val rootView = activity.findViewById<View>(android.R.id.content)
        if (rootView != null) {
            Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT).show()
        }
    }
}
