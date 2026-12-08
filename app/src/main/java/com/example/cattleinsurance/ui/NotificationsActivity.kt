package com.example.cattleinsurance.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.NotificationModel
import com.example.cattleinsurance.ui.farmer.NotificationDetailActivity
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.google.android.material.card.MaterialCardView

class NotificationsActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var rvNotifications: RecyclerView
    private lateinit var btnViewAll: MaterialCardView

    private val notificationList = mutableListOf<NotificationModel>()
    private lateinit var adapter: NotificationsAdapter

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupSampleNotifications()
        setupRecyclerView()
        NavigationUtils.setupBottomNavigation(this, BottomTab.PROFILE)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        rvNotifications = findViewById(R.id.rvNotifications)
        btnViewAll = findViewById(R.id.btnViewAll)

        btnBack.setOnClickListener { finish() }

        btnViewAll.setOnClickListener {
            setupAllNotifications()
            adapter.notifyDataSetChanged()
            Toast.makeText(this, "Showing all available notifications", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupSampleNotifications() {
        notificationList.clear()
        notificationList.add(
            NotificationModel(
                id = "NOTIF-1",
                title = "Request Assigned",
                body = "Your veterinary visit request (REQ-001245) has been assigned to a veterinarian.",
                time = "2h ago",
                isUnread = true,
                iconType = "stethoscope",
                doctorName = "Dr. Mahesh",
                doctorNote = "He will contact you soon.",
                dateFull = "12 May 2025, 09:15 AM",
                status = "Inprogress"
            )
        )
        notificationList.add(
            NotificationModel(
                id = "NOTIF-2",
                title = "Verification Completed",
                body = "Insurance verification completed for Cow KA-67890.",
                time = "1d ago",
                isUnread = false,
                iconType = "shield",
                doctorName = "Verification Officer",
                doctorNote = "All policy details verified successfully.",
                dateFull = "11 May 2025, 04:30 PM",
                status = "Completed"
            )
        )
        notificationList.add(
            NotificationModel(
                id = "NOTIF-3",
                title = "Claim Under Review",
                body = "Your claim (CLM-000987) is under review.",
                time = "1d ago",
                isUnread = false,
                iconType = "search",
                doctorName = "Claims Investigator",
                doctorNote = "Documents under review by panel.",
                dateFull = "11 May 2025, 11:00 AM",
                status = "In Progress"
            )
        )
    }

    private fun setupAllNotifications() {
        setupSampleNotifications()
        notificationList.add(
            NotificationModel(
                id = "NOTIF-4",
                title = "Payment Processed",
                body = "Insurance payout of ₹40,000 processed for Claim CLM-2024-0814.",
                time = "3d ago",
                isUnread = false,
                iconType = "shield",
                doctorName = "Accounts Desk",
                doctorNote = "Transferred directly to bank account.",
                dateFull = "09 May 2025, 02:15 PM",
                status = "Disbursed"
            )
        )
        notificationList.add(
            NotificationModel(
                id = "NOTIF-5",
                title = "Policy Renewal Due",
                body = "Policy for Cow KA-24680 is due for renewal in 15 days.",
                time = "5d ago",
                isUnread = false,
                iconType = "search",
                doctorName = "Insurance Desk",
                doctorNote = "Renew early to maintain continuous coverage.",
                dateFull = "07 May 2025, 10:00 AM",
                status = "Expiring Soon"
            )
        )
    }

    private fun setupRecyclerView() {
        adapter = NotificationsAdapter(
            notificationList = notificationList,
            onItemClick = { notif ->
                val intent = Intent(this, NotificationDetailActivity::class.java).apply {
                    putExtra("TITLE", notif.title)
                    putExtra("BODY", notif.body)
                    putExtra("DOCTOR_NAME", notif.doctorName)
                    putExtra("DOCTOR_NOTE", notif.doctorNote)
                    putExtra("DATE_FULL", notif.dateFull)
                    putExtra("STATUS", notif.status)
                    putExtra("ICON_TYPE", notif.iconType)
                }
                startActivity(intent)
            },
            onItemDelete = { pos ->
                if (pos in 0 until notificationList.size) {
                    notificationList.removeAt(pos)
                    adapter.notifyItemRemoved(pos)
                    Toast.makeText(this, "Notification deleted", Toast.LENGTH_SHORT).show()
                }
            }
        )

        rvNotifications.layoutManager = LinearLayoutManager(this)
        rvNotifications.adapter = adapter

        // Swipe Left to Delete ItemTouchHelper
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (pos in 0 until notificationList.size) {
                    notificationList.removeAt(pos)
                    adapter.notifyItemRemoved(pos)
                    Toast.makeText(this@NotificationsActivity, "Notification deleted", Toast.LENGTH_SHORT).show()
                }
            }
        }

        ItemTouchHelper(swipeHandler).attachToRecyclerView(rvNotifications)
    }
}
