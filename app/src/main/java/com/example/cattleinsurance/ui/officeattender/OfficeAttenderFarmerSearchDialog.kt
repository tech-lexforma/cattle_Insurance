package com.example.cattleinsurance.ui.officeattender

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.DialogAttenderFarmerSearchBinding
import com.example.cattleinsurance.model.AttenderFarmerInfo
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.officeattender.adapter.AttenderFarmerSearchResultsAdapter
import com.example.cattleinsurance.viewmodel.OfficeAttenderViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog

class OfficeAttenderFarmerSearchDialog(
    context: Context,
    private val viewModel: OfficeAttenderViewModel,
    private val onFarmerSelected: (AttenderFarmerInfo) -> Unit
) : BottomSheetDialog(context) {

    private lateinit var binding: DialogAttenderFarmerSearchBinding
    private lateinit var adapter: AttenderFarmerSearchResultsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogAttenderFarmerSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = AttenderFarmerSearchResultsAdapter { farmer ->
            onFarmerSelected(farmer)
            dismiss()
        }

        binding.rvFarmerSearchResults.layoutManager = LinearLayoutManager(context)
        binding.rvFarmerSearchResults.adapter = adapter

        binding.btnClose.setOnClickListener { dismiss() }

        binding.etFarmerSearchQuery.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                viewModel.searchFarmers(query)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        viewModel.searchFarmersState.observeForever { state ->
            when (state) {
                is UiState.Success -> {
                    val list = state.data
                    if (list.isNotEmpty()) {
                        binding.rvFarmerSearchResults.visibility = View.VISIBLE
                        binding.tvNoFarmerFound.visibility = View.GONE
                        adapter.updateData(list)
                    } else {
                        binding.rvFarmerSearchResults.visibility = View.GONE
                        binding.tvNoFarmerFound.visibility = View.VISIBLE
                    }
                }
                else -> {
                    binding.rvFarmerSearchResults.visibility = View.GONE
                    binding.tvNoFarmerFound.visibility = View.VISIBLE
                }
            }
        }

        viewModel.searchFarmers("")
    }
}
