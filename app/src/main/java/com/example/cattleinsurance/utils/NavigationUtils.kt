package com.example.cattleinsurance.utils

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Build
import android.text.TextUtils
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.ui.farmer.AnimalsActivity
import com.example.cattleinsurance.ui.assigner.AssignerDashboardActivity
import com.example.cattleinsurance.ui.assigner.AssignerNewRequestsActivity
import com.example.cattleinsurance.ui.assigner.AssignerWorksActivity
import com.example.cattleinsurance.ui.farmer.ClaimsActivity
import com.example.cattleinsurance.ui.farmer.HomeActivity
import com.example.cattleinsurance.ui.ProfileActivity
import com.example.cattleinsurance.ui.extendedagent.ExtendedAgentDashboardActivity
import com.example.cattleinsurance.ui.extendedagent.ExtendedAgentTasksActivity
import com.example.cattleinsurance.ui.farmer.RequestActivity

enum class BottomTab {
    HOME, ANIMALS, CLAIMS, REQUEST, PROFILE
}

object NavigationUtils {

    fun setupBottomNavigation(activity: Activity, currentTab: BottomTab) {
        val navHome = activity.findViewById<View>(R.id.navHome)
        val navAnimals = activity.findViewById<View>(R.id.navAnimals)
        val navClaims = activity.findViewById<View>(R.id.navClaims)
        val navRequest = activity.findViewById<View>(R.id.navRequest)
        val navProfile = activity.findViewById<View>(R.id.navProfile)

        val sessionManager = SessionManager(activity)
        val role = sessionManager.getSelectedRole()
        val isSeniorOfficerRole = RoleConstants.isSeniorOfficer(role)
        val isAssignerRole = RoleConstants.isAssigner(role)
        val isExtendedAgentRole = RoleConstants.isExtendedAgent(role)
        val isVetRole = RoleConstants.isVeterinarian(role)
        val isCampInchargeRole = RoleConstants.isCampIncharge(role)
        val isOfficeAttenderRole = RoleConstants.isOfficeAttender(role)

        if (isOfficeAttenderRole) {
            // Office Attender: 3 Tabs -> Home | Requests | Profile
            navClaims?.visibility = View.GONE
            navRequest?.visibility = View.GONE

            navAnimals?.findViewById<ImageView>(R.id.ivAnimalsIcon)?.setImageResource(R.drawable.ic_nav_request)
            navAnimals?.findViewById<TextView>(R.id.tvAnimalsLabel)?.text = "Requests"

            updateTabStyle(navHome, currentTab == BottomTab.HOME)
            updateTabStyle(navAnimals, currentTab == BottomTab.ANIMALS) // Serves as Requests tab
            updateTabStyle(navProfile, currentTab == BottomTab.PROFILE)

            navHome?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.officeattender.OfficeAttenderDashboardActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.officeattender.OfficeAttenderDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navAnimals?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.officeattender.OfficeAttenderRequestsActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.officeattender.OfficeAttenderRequestsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.officeattender.OfficeAttenderDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navProfile?.setOnClickListener {
                if (activity !is ProfileActivity) {
                    val intent = Intent(activity, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.officeattender.OfficeAttenderDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }
        } else if (isSeniorOfficerRole) {
            // Senior Officer: Home | Work | Person | Profile. Work is the one
            // authoritative MPCS-scoped queue; the former Requests screen used
            // a separate source and could be empty while live work existed.
            navRequest?.visibility = View.GONE
            navClaims?.visibility = View.VISIBLE

            navAnimals?.findViewById<ImageView>(R.id.ivAnimalsIcon)?.setImageResource(R.drawable.ic_nav_tasks_bag)
            navAnimals?.findViewById<TextView>(R.id.tvAnimalsLabel)?.text = "Work"

            navClaims?.findViewById<ImageView>(R.id.ivClaimsIcon)?.setImageResource(R.drawable.ic_role_farmer)
            navClaims?.findViewById<TextView>(R.id.tvClaimsLabel)?.text = "Person"

            updateTabStyle(navHome, currentTab == BottomTab.HOME)
            updateTabStyle(navAnimals, currentTab == BottomTab.ANIMALS) // Work tab
            updateTabStyle(navClaims, currentTab == BottomTab.CLAIMS)   // Person tab
            updateTabStyle(navProfile, currentTab == BottomTab.PROFILE)

            navHome?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerDashboardActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navAnimals?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerTasksActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerTasksActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navClaims?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerFarmersActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerFarmersActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navProfile?.setOnClickListener {
                if (activity !is ProfileActivity) {
                    val intent = Intent(activity, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }
        } else if (isCampInchargeRole) {
            // Camp In-charge reviews are all managed from one authoritative
            // Requests queue. There is no separate field-work/task tab.
            navClaims?.visibility = View.GONE
            navAnimals?.visibility = View.GONE

            navRequest?.findViewById<ImageView>(R.id.ivRequestIcon)?.setImageResource(R.drawable.ic_nav_works)
            navRequest?.findViewById<TextView>(R.id.tvRequestLabel)?.text = "Requests"

            updateTabStyle(navHome, currentTab == BottomTab.HOME)
            updateTabStyle(navRequest, currentTab == BottomTab.REQUEST)
            updateTabStyle(navProfile, currentTab == BottomTab.PROFILE)

            navHome?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.campincharge.CampInchargeDashboardActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.campincharge.CampInchargeDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navRequest?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.campincharge.CampInchargeRequestsActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.campincharge.CampInchargeRequestsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.campincharge.CampInchargeDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navProfile?.setOnClickListener {
                if (activity !is ProfileActivity) {
                    val intent = Intent(activity, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.campincharge.CampInchargeDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }
        } else if (isVetRole) {
            // Veterinarian: 3 Tabs -> Home | My Task | Profile
            navClaims?.visibility = View.GONE
            navRequest?.visibility = View.GONE

            navAnimals?.findViewById<ImageView>(R.id.ivAnimalsIcon)?.setImageResource(R.drawable.ic_nav_tasks_bag)
            navAnimals?.findViewById<TextView>(R.id.tvAnimalsLabel)?.text = "My Task"

            updateTabStyle(navHome, currentTab == BottomTab.HOME)
            updateTabStyle(navAnimals, currentTab == BottomTab.ANIMALS)
            updateTabStyle(navProfile, currentTab == BottomTab.PROFILE)

            navHome?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.veterinarian.VeterinarianDashboardActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.veterinarian.VeterinarianDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navAnimals?.setOnClickListener {
                if (activity !is com.example.cattleinsurance.ui.veterinarian.VeterinarianTasksActivity) {
                    val intent = Intent(activity, com.example.cattleinsurance.ui.veterinarian.VeterinarianTasksActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.veterinarian.VeterinarianDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navProfile?.setOnClickListener {
                if (activity !is ProfileActivity) {
                    val intent = Intent(activity, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is com.example.cattleinsurance.ui.veterinarian.VeterinarianDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }
        } else if (isExtendedAgentRole) {
            // Extended Agent: 3 Tabs -> Home | Tasks | Profile
            navClaims?.visibility = View.GONE
            navRequest?.visibility = View.GONE

            navAnimals?.findViewById<ImageView>(R.id.ivAnimalsIcon)?.setImageResource(R.drawable.ic_nav_tasks_bag)
            navAnimals?.findViewById<TextView>(R.id.tvAnimalsLabel)?.text = "Tasks"

            updateTabStyle(navHome, currentTab == BottomTab.HOME)
            updateTabStyle(navAnimals, currentTab == BottomTab.ANIMALS)
            updateTabStyle(navProfile, currentTab == BottomTab.PROFILE)

            navHome?.setOnClickListener {
                if (activity !is ExtendedAgentDashboardActivity) {
                    val intent = Intent(activity, ExtendedAgentDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navAnimals?.setOnClickListener {
                if (activity !is ExtendedAgentTasksActivity) {
                    val intent = Intent(activity, ExtendedAgentTasksActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is ExtendedAgentDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navProfile?.setOnClickListener {
                if (activity !is ProfileActivity) {
                    val intent = Intent(activity, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is ExtendedAgentDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }
        } else if (isAssignerRole) {
            // For Assigner screens: 4 Tabs -> Home | Works | Request (+) | Profile
            navClaims?.visibility = View.GONE

            navAnimals?.findViewById<ImageView>(R.id.ivAnimalsIcon)?.setImageResource(R.drawable.ic_nav_works)
            navAnimals?.findViewById<TextView>(R.id.tvAnimalsLabel)?.text = "Works"

            navRequest?.findViewById<ImageView>(R.id.ivRequestIcon)?.setImageResource(R.drawable.ic_nav_request)
            navRequest?.findViewById<TextView>(R.id.tvRequestLabel)?.text = "Request"

            updateTabStyle(navHome, currentTab == BottomTab.HOME)
            updateTabStyle(navAnimals, currentTab == BottomTab.ANIMALS) // Serves as Works
            updateTabStyle(navRequest, currentTab == BottomTab.REQUEST)
            updateTabStyle(navProfile, currentTab == BottomTab.PROFILE)

            navHome?.setOnClickListener {
                if (activity !is AssignerDashboardActivity) {
                    val intent = Intent(activity, AssignerDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navAnimals?.setOnClickListener {
                if (activity !is AssignerWorksActivity) {
                    val intent = Intent(activity, AssignerWorksActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is AssignerDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navRequest?.setOnClickListener {
                if (activity !is AssignerNewRequestsActivity) {
                    val intent = Intent(activity, AssignerNewRequestsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is AssignerDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navProfile?.setOnClickListener {
                if (activity !is ProfileActivity) {
                    val intent = Intent(activity, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is AssignerDashboardActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }
        } else {
            // Farmer Navigation (5 Tabs -> Home | Animals | Claims | Request | Profile)
            navClaims?.visibility = View.VISIBLE

            navAnimals?.findViewById<ImageView>(R.id.ivAnimalsIcon)?.setImageResource(R.drawable.ic_nav_animals)
            navAnimals?.findViewById<TextView>(R.id.tvAnimalsLabel)?.text = activity.getString(R.string.animals)

            navRequest?.findViewById<ImageView>(R.id.ivRequestIcon)?.setImageResource(R.drawable.ic_nav_request)
            navRequest?.findViewById<TextView>(R.id.tvRequestLabel)?.text = activity.getString(R.string.request)

            updateTabStyle(navHome, currentTab == BottomTab.HOME)
            updateTabStyle(navAnimals, currentTab == BottomTab.ANIMALS)
            updateTabStyle(navClaims, currentTab == BottomTab.CLAIMS)
            updateTabStyle(navRequest, currentTab == BottomTab.REQUEST)
            updateTabStyle(navProfile, currentTab == BottomTab.PROFILE)

            navHome?.setOnClickListener {
                if (activity !is HomeActivity) {
                    val intent = Intent(activity, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navAnimals?.setOnClickListener {
                if (activity !is AnimalsActivity) {
                    val intent = Intent(activity, AnimalsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is HomeActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navClaims?.setOnClickListener {
                if (activity !is ClaimsActivity) {
                    val intent = Intent(activity, ClaimsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is HomeActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navRequest?.setOnClickListener {
                if (activity !is RequestActivity) {
                    val intent = Intent(activity, RequestActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is HomeActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }

            navProfile?.setOnClickListener {
                if (activity !is ProfileActivity) {
                    val intent = Intent(activity, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    activity.startActivity(intent)
                    disableActivityTransition(activity)
                    if (activity !is HomeActivity) activity.finish()
                    disableActivityTransition(activity)
                }
            }
        }
    }

    private fun disableActivityTransition(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, 0, 0)
            activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            activity.overridePendingTransition(0, 0)
        }
    }

    private fun updateTabStyle(tabView: View?, isActive: Boolean) {
        if (tabView !is ViewGroup) return
        val context = tabView.context
        val blueColor = ContextCompat.getColor(context, R.color.blue)
        val grayColor = ContextCompat.getColor(context, R.color.grayText)

        for (i in 0 until tabView.childCount) {
            when (val child = tabView.getChildAt(i)) {
                is ImageView -> {
                    ImageViewCompat.setImageTintList(
                        child,
                        ColorStateList.valueOf(if (isActive) blueColor else grayColor)
                    )
                }
                is TextView -> {
                    child.setTextColor(if (isActive) blueColor else grayColor)
                    child.setTypeface(null, if (isActive) Typeface.BOLD else Typeface.NORMAL)
                }
            }
        }
    }

    fun applyWindowInsets(activity: Activity) {
        val mainView = activity.findViewById<View>(R.id.main) ?: return
        val layoutBottomNav = activity.findViewById<View>(R.id.layoutBottomNav)
        val density = activity.resources.displayMetrics.density

        // Dynamic API values (names, addresses, IDs and policy descriptions)
        // used to share a RelativeLayout row with their label. A long value
        // could paint over the label. Repair only rows that actually collide,
        // changing them to a simple label-above-value layout. This is applied
        // to every screen which uses the common inset setup.
        installSafeDetailRows(mainView)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(mainView) { view, insets ->
            val statusBarInsets = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars())
            val displayCutoutInsets = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.displayCutout())
            val navBarInsets = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars())
            val topInset = maxOf(statusBarInsets.top, displayCutoutInsets.top) + (8 * density).toInt()

            // Apply top inset padding to root view so header & content start cleanly below status bar/camera cutout
            view.setPadding(
                view.paddingLeft,
                topInset,
                view.paddingRight,
                0
            )

            layoutBottomNav?.setPadding(
                layoutBottomNav.paddingLeft,
                0,
                layoutBottomNav.paddingRight,
                navBarInsets.bottom
            )

            insets
        }
    }

    private fun installSafeDetailRows(root: View) {
        fun inspect(view: View) {
            if (view is RelativeLayout) {
                view.addOnLayoutChangeListener { changed, _, _, _, _, _, _, _, _ ->
                    repairOverlappingTextRow(changed as RelativeLayout)
                }
                view.post { repairOverlappingTextRow(view) }
            }
            if (view is ViewGroup) {
                for (index in 0 until view.childCount) inspect(view.getChildAt(index))
            }
        }
        inspect(root)
    }

    private fun repairOverlappingTextRow(parent: RelativeLayout) {
        val threshold = (8 * parent.resources.displayMetrics.density).toInt()
        val textChildren = (0 until parent.childCount)
            .mapNotNull { parent.getChildAt(it) as? TextView }
            .filter { it.visibility == View.VISIBLE }

        textChildren.filter { value ->
            (value.layoutParams as? RelativeLayout.LayoutParams)
                ?.getRule(RelativeLayout.ALIGN_PARENT_END) != 0
        }.forEach { value ->
            // Prefer a left-side sibling on the same visual row as the label.
            val label = textChildren
                .asSequence()
                .filter { it !== value && it.left <= value.left }
                .filter { kotlin.math.abs(it.top - value.top) <= maxOf(it.height, value.height) / 2 + threshold }
                .filter { candidate ->
                    (candidate.layoutParams as? RelativeLayout.LayoutParams)
                        ?.getRule(RelativeLayout.ALIGN_PARENT_END) == 0
                }
                .minByOrNull { kotlin.math.abs(it.top - value.top) }
                ?: return@forEach

            if (label.right <= value.left - threshold) return@forEach

            if (label.id == View.NO_ID) label.id = View.generateViewId()
            val params = value.layoutParams as RelativeLayout.LayoutParams
            params.removeRule(RelativeLayout.ALIGN_PARENT_END)
            params.addRule(RelativeLayout.BELOW, label.id)
            params.width = RelativeLayout.LayoutParams.MATCH_PARENT
            params.topMargin = threshold
            value.layoutParams = params
            value.maxLines = 3
            value.ellipsize = TextUtils.TruncateAt.END
            value.requestLayout()
        }
    }

    fun setupStepper(activity: Activity, hasAnimals: Boolean, currentStep: Int) {
        val tvStep1Num = activity.findViewById<TextView>(R.id.tvStep1Num)
        val tvStep1Label = activity.findViewById<TextView>(R.id.tvStep1Label)

        val tvStep2Num = activity.findViewById<TextView>(R.id.tvStep2Num)
        val tvStep2Label = activity.findViewById<TextView>(R.id.tvStep2Label)

        val tvStep3Num = activity.findViewById<TextView>(R.id.tvStep3Num)
        val tvStep3Label = activity.findViewById<TextView>(R.id.tvStep3Label)

        val tvStep4Num = activity.findViewById<TextView>(R.id.tvStep4Num)
        val tvStep4Label = activity.findViewById<TextView>(R.id.tvStep4Label)

        val step4Layout = activity.findViewById<View>(R.id.step4Layout)
        val lineStep3To4 = activity.findViewById<View>(R.id.lineStep3To4)

        val lineStep1To2 = activity.findViewById<View>(R.id.lineStep1To2)
        val lineStep2To3 = activity.findViewById<View>(R.id.lineStep2To3)

        val blueColor = android.graphics.Color.parseColor("#0072BC")
        val grayColor = android.graphics.Color.parseColor("#747574")

        if (hasAnimals) {
            // 4-step flow: Select Cattle (1) -> Select Request (2) -> Add Details (3) -> Review (4)
            tvStep1Label?.text = activity.getString(R.string.selectCattle)
            tvStep2Label?.text = activity.getString(R.string.selectType)
            tvStep3Label?.text = activity.getString(R.string.addDetails)
            tvStep4Label?.text = activity.getString(R.string.review)

            step4Layout?.visibility = View.VISIBLE
            lineStep3To4?.visibility = View.VISIBLE

            // Step 1
            tvStep1Num?.setBackgroundResource(if (currentStep >= 1) R.drawable.bg_circle_blue else R.drawable.bg_circle_gray)
            tvStep1Num?.setTextColor(if (currentStep >= 1) android.graphics.Color.WHITE else grayColor)
            tvStep1Label?.setTextColor(if (currentStep >= 1) blueColor else grayColor)

            lineStep1To2?.setBackgroundColor(if (currentStep >= 2) blueColor else android.graphics.Color.parseColor("#D0E2F0"))

            // Step 2
            tvStep2Num?.setBackgroundResource(if (currentStep >= 2) R.drawable.bg_circle_blue else R.drawable.bg_circle_gray)
            tvStep2Num?.setTextColor(if (currentStep >= 2) android.graphics.Color.WHITE else grayColor)
            tvStep2Label?.setTextColor(if (currentStep >= 2) blueColor else grayColor)

            lineStep2To3?.setBackgroundColor(if (currentStep >= 3) blueColor else android.graphics.Color.parseColor("#D0E2F0"))

            // Step 3
            tvStep3Num?.setBackgroundResource(if (currentStep >= 3) R.drawable.bg_circle_blue else R.drawable.bg_circle_gray)
            tvStep3Num?.setTextColor(if (currentStep >= 3) android.graphics.Color.WHITE else grayColor)
            tvStep3Label?.setTextColor(if (currentStep >= 3) blueColor else grayColor)

            lineStep3To4?.setBackgroundColor(if (currentStep >= 4) blueColor else android.graphics.Color.parseColor("#D0E2F0"))

            // Step 4
            tvStep4Num?.setBackgroundResource(if (currentStep >= 4) R.drawable.bg_circle_blue else R.drawable.bg_circle_gray)
            tvStep4Num?.setTextColor(if (currentStep >= 4) android.graphics.Color.WHITE else grayColor)
            tvStep4Label?.setTextColor(if (currentStep >= 4) blueColor else grayColor)
        } else {
            // 3-step flow: Select Request (1) -> Add Details (2) -> Review (3)
            tvStep1Label?.text = activity.getString(R.string.selectType)
            tvStep2Label?.text = activity.getString(R.string.addDetails)
            tvStep3Label?.text = activity.getString(R.string.review)

            step4Layout?.visibility = View.GONE
            lineStep3To4?.visibility = View.GONE

            // Step 1
            tvStep1Num?.setBackgroundResource(if (currentStep >= 1) R.drawable.bg_circle_blue else R.drawable.bg_circle_gray)
            tvStep1Num?.setTextColor(if (currentStep >= 1) android.graphics.Color.WHITE else grayColor)
            tvStep1Label?.setTextColor(if (currentStep >= 1) blueColor else grayColor)

            lineStep1To2?.setBackgroundColor(if (currentStep >= 2) blueColor else android.graphics.Color.parseColor("#D0E2F0"))

            // Step 2
            tvStep2Num?.setBackgroundResource(if (currentStep >= 2) R.drawable.bg_circle_blue else R.drawable.bg_circle_gray)
            tvStep2Num?.setTextColor(if (currentStep >= 2) android.graphics.Color.WHITE else grayColor)
            tvStep2Label?.setTextColor(if (currentStep >= 2) blueColor else grayColor)

            lineStep2To3?.setBackgroundColor(if (currentStep >= 3) blueColor else android.graphics.Color.parseColor("#D0E2F0"))

            // Step 3
            tvStep3Num?.setBackgroundResource(if (currentStep >= 3) R.drawable.bg_circle_blue else R.drawable.bg_circle_gray)
            tvStep3Num?.setTextColor(if (currentStep >= 3) android.graphics.Color.WHITE else grayColor)
            tvStep3Label?.setTextColor(if (currentStep >= 3) blueColor else grayColor)
        }
    }
}
