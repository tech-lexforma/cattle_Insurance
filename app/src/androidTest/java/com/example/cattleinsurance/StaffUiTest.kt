package com.example.cattleinsurance

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cattleinsurance.ui.LoginActivity
import com.example.cattleinsurance.ui.RoleSelectionActivity
import com.example.cattleinsurance.ui.SignUpActivity
import com.example.cattleinsurance.ui.SignUpSuccessActivity
import com.example.cattleinsurance.ui.campincharge.CampInchargeDashboardActivity
import com.example.cattleinsurance.ui.campincharge.CampInchargeRequestsActivity
import com.example.cattleinsurance.ui.extendedagent.ExtendedAgentDashboardActivity
import com.example.cattleinsurance.ui.extendedagent.ExtendedAgentTasksActivity
import com.example.cattleinsurance.ui.officeattender.OfficeAttenderNewRequestActivity
import com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerDashboardActivity
import com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerTasksActivity
import com.example.cattleinsurance.ui.veterinarian.VeterinarianDashboardActivity
import com.example.cattleinsurance.ui.veterinarian.VeterinarianTasksActivity
import org.hamcrest.CoreMatchers.not
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StaffUiTest {

    @Test
    fun testRoleSelectionActivity_showsFarmerFirstAndRevealsStaffRolesOnDemand() {
        val scenario = ActivityScenario.launch(RoleSelectionActivity::class.java)

        onView(withId(R.id.cardFarmer)).check(matches(isDisplayed()))
        onView(withId(R.id.cardOfficeAssistant)).check(matches(not(isDisplayed())))
        onView(withId(R.id.tvStaffAccess)).perform(click())
        onView(withId(R.id.cardOfficeAssistant)).check(matches(isDisplayed()))
        onView(withId(R.id.cardVeterinarian)).check(matches(isDisplayed()))
        onView(withId(R.id.cardExtensionAgent)).check(matches(isDisplayed()))
        onView(withId(R.id.cardSeniorOfficer)).check(matches(isDisplayed()))
        onView(withId(R.id.cardCampIncharge)).check(matches(isDisplayed()))

        scenario.close()
    }

    @Test
    fun testOfficeAttenderSelectionRoutesToOfficeAttenderLogin() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val monitor = instrumentation.addMonitor(LoginActivity::class.java.name, null, false)
        val scenario = ActivityScenario.launch(RoleSelectionActivity::class.java)

        onView(withId(R.id.tvStaffAccess)).perform(click())
        onView(withId(R.id.cardOfficeAttender)).perform(click())
        onView(withId(R.id.btnAction)).perform(scrollTo(), click())

        val loginActivity = monitor.waitForActivityWithTimeout(3_000)
        assertNotNull("Office Attender selection must open LoginActivity", loginActivity)
        assertEquals(
            "Office Attender",
            loginActivity!!.findViewById<android.widget.TextView>(R.id.tvSelectedRole).text.toString()
        )

        loginActivity.finish()
        scenario.close()
        instrumentation.removeMonitor(monitor)
    }

    @Test
    fun testOfficeAttenderNewRequestRequiresExplicitFarmerSelection() {
        val scenario = ActivityScenario.launch(OfficeAttenderNewRequestActivity::class.java)

        onView(withId(R.id.tvSelectedFarmerName)).check(matches(withText("No farmer selected")))
        onView(withId(R.id.tvSelectedFarmerSub)).check(matches(withText("Search and select a farmer to continue")))

        scenario.close()
    }

    @Test
    fun testRemainingStaffLoginLabelsAreCorrect() {
        assertLoginLabel("VETERINARIAN", "Veterinarian (Contract)", "CONTRACT")
        assertLoginLabel("EXTENSION_AGENT", "Extension Agent")
        assertLoginLabel("CAMP_INCHARGE", "Camp Incharge")
        assertLoginLabel("SENIOR_OFFICER", "Senior Officer")
    }

    @Test
    fun testRemainingStaffDashboardsLaunchWithoutCrash() {
        ActivityScenario.launch(VeterinarianDashboardActivity::class.java).use { scenario ->
            onView(withId(R.id.cardMetricsAssigned)).check(matches(isDisplayed()))
        }
        ActivityScenario.launch(ExtendedAgentDashboardActivity::class.java).use { scenario ->
            onView(withId(R.id.cardAssigned)).check(matches(isDisplayed()))
        }
        ActivityScenario.launch(CampInchargeDashboardActivity::class.java).use { scenario ->
            onView(withId(R.id.cardMetricsToReview)).check(matches(isDisplayed()))
        }
        ActivityScenario.launch(SeniorOfficerDashboardActivity::class.java).use { scenario ->
            onView(withId(R.id.cardPendingDecision)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun testRemainingStaffDashboardQueuesOpen() {
        assertDashboardOpensQueue(
            VeterinarianDashboardActivity::class.java,
            R.id.cardMetricsAssigned,
            VeterinarianTasksActivity::class.java
        )
        assertDashboardOpensQueue(
            ExtendedAgentDashboardActivity::class.java,
            R.id.cardAssigned,
            ExtendedAgentTasksActivity::class.java
        )
        assertDashboardOpensQueue(
            CampInchargeDashboardActivity::class.java,
            R.id.cardMetricsToReview,
            CampInchargeRequestsActivity::class.java
        )
        assertDashboardOpensQueue(
            SeniorOfficerDashboardActivity::class.java,
            R.id.cardPendingDecision,
            SeniorOfficerTasksActivity::class.java
        )
    }

    private fun assertLoginLabel(role: String, expectedLabel: String, vetType: String? = null) {
        val intent = Intent(ApplicationProvider.getApplicationContext(), LoginActivity::class.java).apply {
            putExtra("SELECTED_ROLE", role)
            vetType?.let { putExtra("VET_TYPE", it) }
        }
        ActivityScenario.launch<LoginActivity>(intent).use { scenario ->
            onView(withId(R.id.tvSelectedRole)).check(matches(withText(expectedLabel)))
        }
    }

    private fun assertDashboardOpensQueue(
        dashboardClass: Class<out android.app.Activity>,
        actionViewId: Int,
        queueClass: Class<out android.app.Activity>
    ) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val monitor = instrumentation.addMonitor(queueClass.name, null, false)
        val scenario = ActivityScenario.launch(dashboardClass)

        onView(withId(actionViewId)).perform(click())
        val queueActivity = monitor.waitForActivityWithTimeout(3_000)
        assertNotNull("${dashboardClass.simpleName} should open ${queueClass.simpleName}", queueActivity)

        queueActivity?.finish()
        scenario.close()
        instrumentation.removeMonitor(monitor)
    }

    @Test
    fun testSeniorOfficerSignUpActivity_hidesMpcsCard() {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            SignUpActivity::class.java
        ).apply {
            putExtra("SELECTED_ROLE", "SENIOR_OFFICER")
        }

        val scenario = ActivityScenario.launch<SignUpActivity>(intent)

        onView(withId(R.id.tvCreateAccountTitle)).check(matches(withText("Create Senior Officer Account")))
        onView(withId(R.id.cardCooperative)).check(matches(not(isDisplayed())))

        scenario.close()
    }

    @Test
    fun testVeterinarianSignUpActivity_displaysVetTitlesAndMpcsCard() {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            SignUpActivity::class.java
        ).apply {
            putExtra("SELECTED_ROLE", "VETERINARIAN")
            putExtra("VET_TYPE", "CONTRACT")
        }

        val scenario = ActivityScenario.launch<SignUpActivity>(intent)

        onView(withId(R.id.tvCreateAccountTitle)).check(matches(withText("Create Contract Veterinarian Account")))
        onView(withId(R.id.cardCooperative)).check(matches(isDisplayed()))

        scenario.close()
    }

    @Test
    fun testLoginActivity_launchesAndDisplaysRole() {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            LoginActivity::class.java
        ).apply {
            putExtra("SELECTED_ROLE", "SENIOR_OFFICER")
        }

        val scenario = ActivityScenario.launch<LoginActivity>(intent)

        onView(withId(R.id.tvSelectedRole)).check(matches(isDisplayed()))
        onView(withId(R.id.etMobileNumber)).check(matches(isDisplayed()))
        onView(withId(R.id.etPin)).check(matches(isDisplayed()))
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()))

        scenario.close()
    }

    @Test
    fun testSignUpSuccessActivity_rendersSummary() {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            SignUpSuccessActivity::class.java
        ).apply {
            putExtra("FULL_NAME", "Dr. Test Officer")
            putExtra("MOBILE_NUMBER", "9000000105")
            putExtra("VILLAGE", "BANGALORECITY")
            putExtra("FARMER_ID", "BLC-000-SRO-123456")
            putExtra("SELECTED_ROLE", "SENIOR_OFFICER")
            putExtra("IS_ACTIVE", false)
        }

        val scenario = ActivityScenario.launch<SignUpSuccessActivity>(intent)

        onView(withId(R.id.tvSummaryName)).check(matches(withText("Dr. Test Officer")))
        onView(withId(R.id.tvSummaryFarmerId)).check(matches(withText("BLC-000-SRO-123456")))
        onView(withId(R.id.tvSuccessSubtitle)).check(matches(withText("Registration successful. Your account is pending approval.")))

        scenario.close()
    }
}
