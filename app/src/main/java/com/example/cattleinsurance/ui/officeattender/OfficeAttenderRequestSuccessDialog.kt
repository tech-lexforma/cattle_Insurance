package com.example.cattleinsurance.ui.officeattender

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import com.example.cattleinsurance.databinding.DialogAttenderRequestSuccessBinding

class OfficeAttenderRequestSuccessDialog(
    context: Context,
    private val requestId: String,
    private val onViewRequestClicked: () -> Unit,
    private val onBackToHomeClicked: () -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogAttenderRequestSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogAttenderRequestSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setCancelable(false)

        binding.tvNewRequestId.text = requestId

        binding.btnViewRequest.setOnClickListener {
            dismiss()
            onViewRequestClicked()
        }

        binding.btnBackToHome.setOnClickListener {
            dismiss()
            onBackToHomeClicked()
        }
    }
}
