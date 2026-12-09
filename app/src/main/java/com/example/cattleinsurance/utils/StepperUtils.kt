package com.example.cattleinsurance.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.TextView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.ui.extendedagent.BankAccountVerificationActivity
import com.example.cattleinsurance.ui.extendedagent.CattleDetailsNewTaggingActivity
import com.example.cattleinsurance.ui.extendedagent.CattleDetailsReentryTaggingActivity
import com.example.cattleinsurance.ui.extendedagent.FarmerEnrollmentDraft
import com.example.cattleinsurance.ui.extendedagent.FarmerKycActivity
import com.example.cattleinsurance.ui.extendedagent.InsuredAmountActivity
import com.example.cattleinsurance.ui.extendedagent.MuzzleEnrollmentActivity
import com.example.cattleinsurance.ui.extendedagent.RequiredDocumentsActivity
import com.example.cattleinsurance.ui.extendedagent.ReviewAndSubmitActivity
import com.example.cattleinsurance.ui.extendedagent.TaggingTypeActivity
import com.google.gson.Gson

object StepperUtils {

    fun configureStepper(stepperView: View?, activeStep: Int, badgeText: String) {
        if (stepperView == null) return

        val tvStepperBadge = stepperView.findViewById<TextView>(R.id.tvStepperBadge)
        val tvStepCountText = stepperView.findViewById<TextView>(R.id.tvStepCountText)

        tvStepperBadge?.text = badgeText
        // Aadhaar is part of Farmer KYC in the field-facing progress display.
        // The final Review and Submit are deliberately separate mandatory milestones.
        tvStepCountText?.text = "Step $activeStep of 8"

        val circles = listOf(
            stepperView.findViewById<TextView>(R.id.tvStep1Circle),
            stepperView.findViewById<TextView>(R.id.tvStep2Circle),
            stepperView.findViewById<TextView>(R.id.tvStep3Circle),
            stepperView.findViewById<TextView>(R.id.tvStep4Circle),
            stepperView.findViewById<TextView>(R.id.tvStep5Circle),
            stepperView.findViewById<TextView>(R.id.tvStep6Circle),
            stepperView.findViewById<TextView>(R.id.tvStep7Circle),
            stepperView.findViewById<TextView>(R.id.tvStep8Circle)
        )

        val labels = listOf(
            stepperView.findViewById<TextView>(R.id.tvStep1Label),
            stepperView.findViewById<TextView>(R.id.tvStep2Label),
            stepperView.findViewById<TextView>(R.id.tvStep3Label),
            stepperView.findViewById<TextView>(R.id.tvStep4Label),
            stepperView.findViewById<TextView>(R.id.tvStep5Label),
            stepperView.findViewById<TextView>(R.id.tvStep6Label),
            stepperView.findViewById<TextView>(R.id.tvStep7Label),
            stepperView.findViewById<TextView>(R.id.tvStep8Label)
        )
        val stepContainers = listOf(
            stepperView.findViewById<View>(R.id.step1Container),
            stepperView.findViewById<View>(R.id.step2Container),
            stepperView.findViewById<View>(R.id.step3Container),
            stepperView.findViewById<View>(R.id.step4Container),
            stepperView.findViewById<View>(R.id.step5Container),
            stepperView.findViewById<View>(R.id.step6Container),
            stepperView.findViewById<View>(R.id.step7Container),
            stepperView.findViewById<View>(R.id.step8Container)
        )

        // Keep the compact horizontal control usable on small phones, while making the
        // three formerly hidden mandatory field checks explicit.
        val visibleLabels = listOf("KYC", "Bank", "Tagging", "Cattle", "Docs", "Muzzle", "Amount", "Review")
        labels.forEachIndexed { index, label -> label?.text = visibleLabels[index] }

        for (i in 0 until 8) {
            val stepNumber = i + 1
            val circle = circles[i] ?: continue
            val label = labels[i]

            when {
                stepNumber < activeStep -> {
                    // Completed step -> Green checkmark
                    circle.setBackgroundResource(R.drawable.bg_pill_pending)
                    circle.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
                    circle.text = "✓"
                    circle.setTextColor(Color.parseColor("#16A34A"))
                    label?.setTextColor(Color.parseColor("#16A34A"))
                }
                stepNumber == activeStep -> {
                    // Active step -> Blue circle
                    circle.setBackgroundResource(R.drawable.bg_circle_blue)
                    circle.backgroundTintList = null
                    circle.text = stepNumber.toString()
                    circle.setTextColor(Color.WHITE)
                    label?.setTextColor(Color.parseColor("#0072BC"))
                }
                else -> {
                    // Upcoming step -> Gray circle
                    circle.setBackgroundResource(R.drawable.bg_circle_gray)
                    circle.backgroundTintList = null
                    circle.text = stepNumber.toString()
                    circle.setTextColor(Color.parseColor("#8C7365"))
                    label?.setTextColor(Color.parseColor("#8C7365"))
                }
            }
        }

        bindEditableEnrollmentSteps(stepperView, activeStep, circles, labels, stepContainers)
    }

    /**
     * Saved enrollment work is editable until the final submission.  This keeps
     * the compact progress control useful as navigation, not a read-only
     * decoration, while preserving the mandatory sequential order: future
     * steps remain unavailable and submitted enrollments are locked.
     */
    private fun bindEditableEnrollmentSteps(
        stepperView: View,
        activeStep: Int,
        circles: List<TextView?>,
        labels: List<TextView?>,
        stepContainers: List<View?>
    ) {
        // Layout views are inflated with the locale/theme wrapper, not always
        // the Activity directly.  A direct cast silently skipped every edit
        // listener and left the user on the current Documents screen.
        val activity = stepperView.context.findActivity() ?: return
        val taskId = activity.intent.getStringExtra("TASK_ID")?.takeIf { it.isNotBlank() } ?: return
        val draft = runCatching {
            val raw = SessionManager(activity).getEnrollmentDraft(taskId) ?: return
            Gson().fromJson(raw, FarmerEnrollmentDraft::class.java)
        }.getOrNull() ?: return
        if (draft.isSubmitted) return

        val destinations = listOf(
            FarmerKycActivity::class.java,
            BankAccountVerificationActivity::class.java,
            TaggingTypeActivity::class.java,
            if (draft.taggingType == "REENTRY_TAGGING") CattleDetailsReentryTaggingActivity::class.java else CattleDetailsNewTaggingActivity::class.java,
            RequiredDocumentsActivity::class.java,
            MuzzleEnrollmentActivity::class.java,
            InsuredAmountActivity::class.java,
            ReviewAndSubmitActivity::class.java
        )

        destinations.forEachIndexed { index, destination ->
            // Completed steps and the current step are editable; later steps
            // stay locked until their prerequisites are saved.
            if (index + 1 <= activeStep) {
                val openStep = View.OnClickListener {
                    activity.startActivity(Intent(activity, destination).apply {
                        putExtra("TASK_ID", taskId)
                    })
                }
                circles[index]?.apply {
                    isClickable = true
                    isFocusable = true
                    setOnClickListener(openStep)
                    contentDescription = "Edit ${labels[index]?.text ?: "enrollment step"}"
                }
                labels[index]?.apply {
                    isClickable = true
                    isFocusable = true
                    setOnClickListener(openStep)
                }
                stepContainers[index]?.apply {
                    isClickable = true
                    isFocusable = true
                    setOnClickListener(openStep)
                }
            }
        }
    }

    private fun Context.findActivity(): Activity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return current as? Activity
    }
}
