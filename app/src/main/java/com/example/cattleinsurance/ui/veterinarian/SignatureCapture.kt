package com.example.cattleinsurance.ui.veterinarian

import android.app.AlertDialog
import android.content.Context
import android.net.Uri
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object SignatureCapture {
    fun show(context: Context, title: String, workId: String, onSaved: (String) -> Unit) {
        val pad = SignaturePadView(context).apply { layoutParams = LinearLayout.LayoutParams(-1, 360) }
        val container = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 20, 32, 8); addView(pad) }
        AlertDialog.Builder(context).setTitle(title).setMessage("Sign inside the box. This signature will be saved as PNG evidence.").setView(container)
            .setNegativeButton("Clear") { _, _ -> show(context, title, workId, onSaved) }
            .setNeutralButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                if (!pad.hasSignature()) { Toast.makeText(context, "Please sign before saving.", Toast.LENGTH_LONG).show(); return@setPositiveButton }
                val file = File(context.cacheDir, "${workId}_${title.replace(' ', '_')}_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { pad.bitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                onSaved(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString())
            }.show()
    }
}
