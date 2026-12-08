package com.example.cattleinsurance.ui.seniorofficer

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import android.widget.EditText
import android.widget.LinearLayout
import android.view.View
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
    private var selectedRole = 1
    private var people: List<SeniorPersonDto> = emptyList()
    private val roleNames = mapOf(1 to "Farmers", 3 to "Vets", 4 to "Extension Agents", 2 to "Assigners", 5 to "Office Assistants")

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
        binding.btnPeopleFarmers.setOnClickListener { selectRole(1) }; binding.btnPeopleVets.setOnClickListener { selectRole(3) }
        binding.btnPeopleEa.setOnClickListener { selectRole(4) }; binding.btnPeopleAssigner.setOnClickListener { selectRole(2) }
        binding.btnPeopleAssistant.setOnClickListener { selectRole(5) }
        binding.etSearchFarmers.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = render()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        selectRole(1)
    }
    private fun selectRole(role: Int) { selectedRole = role; binding.tvPeopleHeading.text = roleNames[role]; loadPeople() }
    private fun loadPeople() = lifecycleScope.launch {
        val mpcsId = SessionManager(this@SeniorOfficerFarmersActivity).getMpcsId()
        if (mpcsId <= 0) { binding.tvShowingCount.text = "Choose an MPCS from Home"; adapter.updateData(emptyList()); return@launch }
        binding.tvShowingCount.text = "Loading ${roleNames[selectedRole]}…"
        when (val response = ServiceLocator.getWorkflowRepository().seniorPeople(mpcsId, selectedRole)) {
            is Resource.Success -> { people = response.data; render() }
            is Resource.Error -> { people = emptyList(); render(); Toast.makeText(this@SeniorOfficerFarmersActivity, response.message, Toast.LENGTH_LONG).show() }
            Resource.Loading -> Unit
        }
    }
    private fun render() {
        val search = binding.etSearchFarmers.text?.toString()?.trim().orEmpty()
        val visible = people.filter { search.isBlank() || it.name.contains(search, true) || it.phone.orEmpty().contains(search) || it.code.orEmpty().contains(search, true) }
        adapter.updateData(visible.map {
            FarmerRecord(
                farmerId = it.id, name = it.name, registeredDate = "Live account", societyName = "Selected MPCS",
                campName = it.roleName, mobile = it.phone ?: "No contact", village = it.code ?: "No code",
                address = "Active assignments: ${it.activeAssignments}", cattleCount = it.activeAssignments,
                casesCount = it.inProgress, pendingCasesCount = 0, inProgressCasesCount = it.inProgress,
                completedCasesCount = it.completedWork, statusSummary = "${it.completedWork} completed"
            )
        })
        binding.tvShowingCount.text = "${visible.size} ${roleNames[selectedRole]} in selected MPCS"
    }
    private fun showManageDialog(person: SeniorPersonDto) {
        val state = if (person.isActive) "Active" else "Deactivated"
        AlertDialog.Builder(this).setTitle(person.name)
            .setMessage("${person.roleName} • $state\nAssigned: ${person.activeAssignments} • In progress: ${person.inProgress} • Completed: ${person.completedWork}\n\nDeactivation is blocked until active work is reassigned.")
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
