package com.example.cattleinsurance.utils

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.Toast
import com.example.cattleinsurance.R
import com.google.android.material.snackbar.Snackbar

object DocumentViewHelper {

    fun showPhotoPreview(
        context: Context,
        anchorView: View?,
        title: String,
        drawableResId: Int = R.drawable.ic_cow_photo_placeholder,
        imageUriStr: String? = null
    ) {
        try {
            val dialog = Dialog(context)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            val inflater = LayoutInflater.from(context)
            val view = inflater.inflate(R.layout.dialog_photo_preview, null)
            dialog.setContentView(view)

            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            val ivPhotoPreview = view.findViewById<ImageView>(R.id.ivPhotoPreview)
            val btnClosePreview = view.findViewById<ImageView>(R.id.btnClosePreview)

            if (!imageUriStr.isNullOrBlank()) {
                ivPhotoPreview.setImageURI(Uri.parse(imageUriStr))
            } else {
                ivPhotoPreview.setImageResource(drawableResId)
            }

            btnClosePreview.setOnClickListener { dialog.dismiss() }
            dialog.show()
        } catch (e: Exception) {
            showSnackbarOrToast(anchorView, context, "Unable to load image preview: ${e.message}")
        }
    }

    fun viewDocument(
        context: Context,
        anchorView: View?,
        documentName: String,
        docUriStr: String? = null,
        mimeType: String = "application/pdf"
    ) {
        if (docUriStr.isNullOrBlank()) {
            showSnackbarOrToast(anchorView, context, "Opening sample document for $documentName")
            return
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(docUriStr), mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            showSnackbarOrToast(anchorView, context, "No application available to open this document")
        } catch (e: Exception) {
            showSnackbarOrToast(anchorView, context, "Could not open document: ${e.message}")
        }
    }

    private fun showSnackbarOrToast(anchorView: View?, context: Context, message: String) {
        if (anchorView != null) {
            Snackbar.make(anchorView, message, Snackbar.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}
