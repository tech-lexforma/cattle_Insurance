package com.example.cattleinsurance.ui.seniorofficer

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.DialogSelectCampBinding
import com.example.cattleinsurance.model.CampVillageOption
import com.example.cattleinsurance.ui.seniorofficer.adapter.CampOptionsAdapter

class SelectCampDialog(
    context: Context,
    private val options: List<CampVillageOption>,
    private val onOptionSelected: (CampVillageOption) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogSelectCampBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogSelectCampBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        val camps = options.filter { it.isCamp }
        val villages = options.filter { !it.isCamp }

        val campAdapter = CampOptionsAdapter(camps) { option ->
            onOptionSelected(option)
            dismiss()
        }

        val villageAdapter = CampOptionsAdapter(villages) { option ->
            onOptionSelected(option)
            dismiss()
        }

        binding.rvCamps.layoutManager = LinearLayoutManager(context)
        binding.rvCamps.adapter = campAdapter

        binding.rvVillages.layoutManager = LinearLayoutManager(context)
        binding.rvVillages.adapter = villageAdapter
    }
}
