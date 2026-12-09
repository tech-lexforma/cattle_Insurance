package com.example.cattleinsurance.ui.seniorofficer

import android.app.AlertDialog
import android.content.res.ColorStateList
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import android.widget.EditText
import android.widget.LinearLayout
import android.view.View
import androidx.core.content.ContextCompat
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerFarmersBinding
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.FarmerRecord
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.SeniorPersonDto
import com.example.cattleinsurance.ui.seniorofficer.adapter.SeniorOfficerFarmersAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import kotlinx.coroutines.launch

/** Legacy activity name retained for navigation; content is live People administration. */
class SeniorOfficerFarmersActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySeniorOfficerFarmersBinding
    private lateinit var adapter: SeniorOfficerFarmersAdapter
    private var selectedRole = 0
    private var people: List<SeniorPersonDto> = emptyList()
    private val peopleByRole = mutableMapOf<Int, List<SeniorPersonDto>>()
    private val roleNames = mapOf(0 to "All people", 1 to "Farmers", 3 to "Vets", 4 to "Extension Agents", 2 to "Assigners", 5 to "Office Assistants")

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(); super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerFarmersBinding.inflate(layoutInflater); setContentView(binding.root)
        NavigationUtils.applyWindowInsets(this); NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)
        adapter = SeniorOfficerFarmersAdapter { record -> people.firstOrNull { it.id == record.farmerId }?.let(::showManageDialog) }
        binding.rvFarmers.layoutManager = LinearLayoutManager(this); binding.rvFarmers.adapter = adapter
        // MPCS selection lives on Home only. This screen consumes that same saved scope.
        binding.cardSelectCamp.visibility = View.GONE
        binding.btnBack.setOnClickListener { finish() }
        binding.cardSelectCamp.setOnClickListener { Toast.makeText(this, "Change MPCS from Home; People updates to that scope.", Toast.LENGTH_SHORT).show() }
        binding.btnPeopleAll.setOnClickListener { selectRole(0) }; binding.btnPeopleFarmers.setOnClickListener { selectRole(1) }; binding.btnPeopleVets.setOnClickListener { selectRole(3) }
        binding.btnPeopleEa.setOnClickListener { selectRole(4) }; binding.btnPeopleAssigner.setOnClickListener { selectRole(2) }
        binding.btnPeopleAssistant.setOnClickListener { selectRole(5) }
        binding.etSearchFarmers.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = render()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        selectRole(0)
    }
    private fun selectRole(role: Int) {
        selectedRole = role
        binding.tvPeopleHeading.text = roleNames[role]
        updateRoleSelection()
        if (peopleByRole.isEmpty()) loadPeople() else render()
    }

    private fun updateRoleSelection(showSelection: Boolean = true) {
        val tabs = mapOf(0 to binding.btnPeopleAll, 1 to binding.btnPeopleFarmers, 3 to binding.btnPeopleVets, 4 to binding.btnPeopleEa, 2 to binding.btnPeopleAssigner, 5 to binding.btnPeopleAssistant)
        tabs.forEach { (role, button) ->
            val active = showSelection && role == selectedRole
            val fill = ContextCompat.getColor(this, if (active) com.example.cattleinsurance.R.color.terracotta else com.example.cattleinsurance.R.color.white)
            val stroke = ContextCompat.getColor(this, if (active) com.example.cattleinsurance.R.color.terracotta else com.example.cattleinsurance.R.color.grayText)
            button.backgroundTintList = ColorStateList.valueOf(fill)
            button.strokeColor = ColorStateList.valueOf(stroke)
            button.setTextColor(ContextCompat.getColor(this, if (active) com.example.cattleinsurance.R.color.white else com.example.cattleinsurance.R.color.terracotta))
        }
    }
    private fun loadPeople() = lifecycleScope.launch {
        val mpcsId = SessionManager(this@SeniorOfficerFarmersActivity).getMpcsId()
        if (mpcsId <= 0) { binding.tvShowingCount.text = "Choose an MPCS from Home"; adapter.updateData(emptyList()); return@launch }
        binding.tvShowingCount.text = "Loading people…"
        peopleByRole.clear()
        roleNames.keys.forEach { role ->
            when (val response = ServiceLocator.getWorkflowRepository().seniorPeople(mpcsId, role)) {
                is Resource.Success -> peopleByRole[role] = response.data
                is Resource.Error -> peopleByRole[role] = emptyList()
                Resource.Loading -> Unit
            }
        }
        render()
    }
    private fun render() {
        val search = binding.etSearchFarmers.text?.toString()?.trim().orEmpty()
        binding.tvPeopleHeading.text = if (search.isBlank()) roleNames[selectedRole] else "Search results"
        updateRoleSelection(showSelection = search.isBlank())
        // Tabs control the browsing view. A typed search deliberately spans
        // every live role in this MPCS so the operator never has to guess a tab.
        people = if (search.isBlank() && selectedRole != 0) peopleByRole[selectedRole].orEmpty() else peopleByRole.values.flatten()
        val visible = people.distinctBy { it.id }.filter { search.isBlank() || it.name.contains(search, true) || it.phone.orEmpty().contains(search) || it.code.orEmpty().contains(search, true) || it.roleName.contains(search, true) }
        adapter.updateData(visible.map {
            FarmerRecord(
                farmerId = it.id, name = it.name, registeredDate = "Live account", societyName = "Selected MPCS",
                campName = it.roleName, mobile = it.phone ?: "No contact", village = it.code ?: "No code",
                address = "Live account", cattleCount = it.activeAssignments,
                casesCount = it.inProgress, pendingCasesCount = 0, inProgressCasesCount = it.inProgress,
                completedCasesCount = it.completedWork, statusSummary = "${it.completedWork} completed"
            )
        })
        binding.tvShowingCount.text = if (search.isBlank()) "${visible.size} ${roleNames[selectedRole]} in selected MPCS" else "${visible.size} matching people across this MPCS"
    }
    private fun showManageDialog(person: SeniorPersonDto) {
        val state = if (person.isActive) "Active" else "Deactivated"
        val fieldRole = person.roleName.equals("Veterinarian", true) || person.roleName.equals("Extension Agent", true)
        val workload = if (fieldRole) "\nAssigned: ${person.activeAssignments} • In progress: ${person.inProgress} • Completed: ${person.completedWork}" else ""
        AlertDialog.Builder(this).setTitle(person.name)
            .setMessage("${person.roleName} • $state$workload\n\nDeactivation is blocked until active work is reassigned.")
            .setNegativeButton("Close", null)
            .setNeutralButton("Edit account") { _, _ -> editAccount(person) }
            .apply { if (person.isActive) setPositiveButton("Deactivate") { _, _ -> deactivate(person) } }.show()
    }
    private fun editAccount(person: SeniorPersonDto) {
        val fields = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 8, 48, 0) }
        val name = EditText(this).apply { hint = "Full name"; setText(person.name) }
        val phone = EditText(this).apply { hint = "Mobile number"; inputType = android.text.InputType.TYPE_CLASS_PHONE; setText(person.phone.orEmpty()) }
        fields.addView(name); fields.addView(phone)
        AlertDialog.Builder(this).setTitle("Edit account").setView(fields).setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ -> saveAccount(person, name.text.toString(), phone.text.toString()) }.show()
    }
    private fun saveAccount(person: SeniorPersonDto, name: String, phone: String) = lifecycleScope.launch {
        val result = ServiceLocator.getWorkflowRepository().updateSeniorPersonProfile(SessionManager(this@SeniorOfficerFarmersActivity).getMpcsId(), person.id, name.trim(), phone.trim())
        when (result) {
            is Resource.Success -> { Toast.makeText(this@SeniorOfficerFarmersActivity, "Account updated", Toast.LENGTH_SHORT).show(); loadPeople() }
            is Resource.Error -> Toast.makeText(this@SeniorOfficerFarmersActivity, result.message, Toast.LENGTH_LONG).show()
            Resource.Loading -> Unit
        }
    }
    private fun deactivate(person: SeniorPersonDto) = lifecycleScope.launch {
        val mpcsId = SessionManager(this@SeniorOfficerFarmersActivity).getMpcsId()
        when (val result = ServiceLocator.getWorkflowRepository().setSeniorPersonActive(mpcsId, person.id, false)) {
            is Resource.Success -> { Toast.makeText(this@SeniorOfficerFarmersActivity, "Account deactivated", Toast.LENGTH_SHORT).show(); loadPeople() }
            is Resource.Error -> Toast.makeText(this@SeniorOfficerFarmersActivity, result.message, Toast.LENGTH_LONG).show()
            Resource.Loading -> Unit
        }
    }
}
