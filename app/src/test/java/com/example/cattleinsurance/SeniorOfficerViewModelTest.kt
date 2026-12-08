package com.example.cattleinsurance

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.repository.FakeSeniorOfficerRepository
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SeniorOfficerViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeSeniorOfficerRepository
    private lateinit var viewModel: SeniorOfficerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeSeniorOfficerRepository()
        viewModel = SeniorOfficerViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testDashboardData_loadsSuccessfully() {
        viewModel.loadDashboardData()

        val state = viewModel.dashboardState.value
        assertTrue(state is UiState.Success)
        val data = (state as UiState.Success).data
        assertEquals("Hulikere camp", data.campInfo.name)
        assertEquals(248, data.overviewStats.totalCases)
        assertEquals(18, data.overviewStats.pendingDecisionCount)
    }

    @Test
    fun testCaseActivities_filterSubmitted() {
        viewModel.loadCaseActivities("Submitted")

        val state = viewModel.caseActivitiesState.value
        assertTrue(state is UiState.Success)
        val list = (state as UiState.Success).data
        assertTrue(list.all { it.activityType == "SUBMITTED" })
    }

    @Test
    fun testAreaDiseaseDetails_loadsSuccessfully() {
        viewModel.loadAreaDiseaseDetails()

        val state = viewModel.areaDiseaseDetailsState.value
        assertTrue(state is UiState.Success)
        val details = (state as UiState.Success).data
        assertEquals("Hulikere East", details.areaName)
        assertEquals("Foot-and-mouth disease", details.diseaseName)
    }

    @Test
    fun testRequests_filterAndQuery() {
        viewModel.loadRequests("Approved", "CASE-24521")

        val state = viewModel.requestsState.value
        assertTrue(state is UiState.Success)
        val list = (state as UiState.Success).data
        assertEquals(1, list.size)
        assertEquals("CASE-24521", list.first().caseId)
    }

    @Test
    fun testMyTasks_filterAndQuery() {
        viewModel.loadMyTasks("Assigned", "Ramesh")

        val state = viewModel.myTasksState.value
        assertTrue(state is UiState.Success)
        val list = (state as UiState.Success).data
        assertEquals(1, list.size)
        assertEquals("Ramesh H.", list.first().farmerName)
    }

    @Test
    fun testApproveCase_updatesStateAndAddsHistory() {
        viewModel.approveCase("CASE-24521", "All findings verified", true)

        val resultState = viewModel.approveCaseResult.value
        assertTrue(resultState is UiState.Success)
        assertTrue((resultState as UiState.Success).data)

        viewModel.loadCaseHistory("CASE-24521")
        val historyState = viewModel.caseHistoryState.value
        assertTrue(historyState is UiState.Success)
        val history = (historyState as UiState.Success).data
        assertTrue(history.first().title.contains("Approved"))
    }

    @Test
    fun testRejectCase_updatesStateAndAddsHistory() {
        viewModel.rejectCase("CASE-24521", "Insufficient evidence", "Rejected after review", true)

        val resultState = viewModel.rejectCaseResult.value
        assertTrue(resultState is UiState.Success)
        assertTrue((resultState as UiState.Success).data)

        viewModel.loadCaseHistory("CASE-24521")
        val historyState = viewModel.caseHistoryState.value
        assertTrue(historyState is UiState.Success)
        val history = (historyState as UiState.Success).data
        assertTrue(history.first().title.contains("Rejected"))
    }

    @Test
    fun testRegisterFarmer_addsNewRecord() {
        viewModel.registerFarmer(
            name = "Suresh Kumar",
            mobile = "9888877777",
            village = "Hulikere village",
            address = "Cross Road",
            location = "12.52° N, 76.90° E",
            livestockCount = 3,
            consent = true
        )

        val regState = viewModel.registerFarmerResult.value
        assertTrue(regState is UiState.Success)

        viewModel.loadFarmers("Suresh")
        val farmersState = viewModel.farmersState.value
        assertTrue(farmersState is UiState.Success)
        val farmers = (farmersState as UiState.Success).data
        assertEquals(1, farmers.size)
        assertEquals("Suresh Kumar", farmers.first().name)
    }

    @Test
    fun testSelectCampOrVillage_updatesSelectedCampName() {
        viewModel.selectCampOrVillage("C1")

        assertEquals("Hulikere camp", viewModel.getSelectedCampName())
    }
}
