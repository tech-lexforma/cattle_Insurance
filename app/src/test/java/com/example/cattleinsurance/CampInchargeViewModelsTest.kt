package com.example.cattleinsurance

import androidx.lifecycle.SavedStateHandle
import com.example.cattleinsurance.model.CampReviewStatus
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.repository.FakeCampInchargeRepository
import com.example.cattleinsurance.viewmodel.CampInchargeRequestsViewModel
import com.example.cattleinsurance.viewmodel.CampInchargeReviewRequestViewModel
import com.example.cattleinsurance.viewmodel.CampInchargeTasksViewModel
import com.example.cattleinsurance.viewmodel.EnrollmentReviewViewModel
import com.example.cattleinsurance.viewmodel.PostmortemReviewViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CampInchargeViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeCampInchargeRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeCampInchargeRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testRequestsViewModel_filterAndLoad() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("selected_filter_status" to "Pending"))
        val viewModel = CampInchargeRequestsViewModel(savedStateHandle, repository)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.requestsState.value
        assertTrue(state is UiState.Success)
        val list = (state as UiState.Success).data
        assertTrue(list.all { it.status == CampReviewStatus.PENDING })
    }

    @Test
    fun testRequestsViewModel_emptySimulation() = runTest {
        repository.setSimulateEmpty(true)
        val savedStateHandle = SavedStateHandle()
        val viewModel = CampInchargeRequestsViewModel(savedStateHandle, repository)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.requestsState.value
        assertTrue(state is UiState.Empty)
    }

    @Test
    fun testRequestsViewModel_errorSimulation() = runTest {
        repository.setSimulateError(true)
        val savedStateHandle = SavedStateHandle()
        val viewModel = CampInchargeRequestsViewModel(savedStateHandle, repository)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.requestsState.value
        assertTrue(state is UiState.Error)
    }

    @Test
    fun testReviewRequestViewModel_remarksRetentionAndApprove() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("et_remarks_text" to "Verified details"))
        val viewModel = CampInchargeReviewRequestViewModel(savedStateHandle, repository)

        assertEquals("Verified details", viewModel.remarks)

        viewModel.loadRequest("REQ-101")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.approveRequest()
        testDispatcher.scheduler.advanceUntilIdle()

        val actionState = viewModel.actionState.value
        assertTrue(actionState is UiState.Success)
        val approvedReq = (actionState as UiState.Success).data
        assertEquals(CampReviewStatus.APPROVED, approvedReq.status)
        assertEquals("Verified details", approvedReq.remarks)
    }

    @Test
    fun testReviewRequestViewModel_declineWithoutRemarksFails() = runTest {
        val savedStateHandle = SavedStateHandle()
        val viewModel = CampInchargeReviewRequestViewModel(savedStateHandle, repository)

        viewModel.loadRequest("REQ-101")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.declineRequest()

        val actionState = viewModel.actionState.value
        assertTrue(actionState is UiState.Error)
        assertEquals("Please provide a reason if declining this request.", (actionState as UiState.Error).message)
    }

    @Test
    fun testTasksViewModel_filterTasks() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("selected_task_filter" to "Enrollment"))
        val viewModel = CampInchargeTasksViewModel(savedStateHandle, repository)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.tasksState.value
        assertTrue(state is UiState.Empty)
    }

    @Test
    fun testEnrollmentReviewViewModel_approveEnrollment() = runTest {
        val savedStateHandle = SavedStateHandle()
        val viewModel = EnrollmentReviewViewModel(savedStateHandle, repository)

        viewModel.loadEnrollment("APP-24521")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.approveEnrollment("All documents clear")
        testDispatcher.scheduler.advanceUntilIdle()

        val actionState = viewModel.actionState.value
        assertTrue(actionState is UiState.Success)
        assertEquals(CampReviewStatus.APPROVED, (actionState as UiState.Success).data.status)
    }

    @Test
    fun testPostmortemReviewViewModel_submitPostmortemReview() = runTest {
        val savedStateHandle = SavedStateHandle()
        val viewModel = PostmortemReviewViewModel(savedStateHandle, repository)

        viewModel.loadPostmortem("PM-006184")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.submitReview("Verified for Head Officer")
        testDispatcher.scheduler.advanceUntilIdle()

        val actionState = viewModel.actionState.value
        assertTrue(actionState is UiState.Success)
        assertEquals(CampReviewStatus.COMPLETED, (actionState as UiState.Success).data.status)
    }
}
