package com.example.cattleinsurance.ui

import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DateFilterDialog(
    private val context: Context,
    private val onFilterApplied: (fromDate: Calendar?, toDate: Calendar?, fromTime: String, toTime: String) -> Unit
) {

    private val dialog: Dialog = Dialog(context)

    private lateinit var btnCloseDialog: ImageView
    private lateinit var cardFromDate: MaterialCardView
    private lateinit var cardToDate: MaterialCardView
    private lateinit var tvFromDateValue: TextView
    private lateinit var tvToDateValue: TextView

    private lateinit var btnPrevMonth: ImageView
    private lateinit var btnNextMonth: ImageView
    private lateinit var tvMonthYear: TextView
    private lateinit var rvCalendarGrid: RecyclerView

    private lateinit var cardFromTime: MaterialCardView
    private lateinit var cardToTime: MaterialCardView
    private lateinit var tvFromTimeValue: TextView
    private lateinit var tvToTimeValue: TextView

    private lateinit var btnClearFilter: MaterialButton
    private lateinit var btnApplyFilter: MaterialButton

    // 3 Years Past and 3 Years Future Range Bounds
    private val minCalendar: Calendar = Calendar.getInstance().apply {
        add(Calendar.YEAR, -3)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    private val maxCalendar: Calendar = Calendar.getInstance().apply {
        add(Calendar.YEAR, 3)
        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
    }

    private var currentDisplayedCalendar: Calendar = Calendar.getInstance()

    private var selectedStartDate: Calendar? = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_MONTH, -5)
    }
    private var selectedEndDate: Calendar? = Calendar.getInstance()

    private var fromTimeStr: String = "09:00 AM"
    private var toTimeStr: String = "05:00 PM"

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    init {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_date_filter, null)
        dialog.setContentView(view)

        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        initializeViews(view)
        setupListeners()
        updateCalendarDisplay()
    }

    private fun initializeViews(view: View) {
        btnCloseDialog = view.findViewById(R.id.btnCloseDialog)
        cardFromDate = view.findViewById(R.id.cardFromDate)
        cardToDate = view.findViewById(R.id.cardToDate)
        tvFromDateValue = view.findViewById(R.id.tvFromDateValue)
        tvToDateValue = view.findViewById(R.id.tvToDateValue)

        btnPrevMonth = view.findViewById(R.id.btnPrevMonth)
        btnNextMonth = view.findViewById(R.id.btnNextMonth)
        tvMonthYear = view.findViewById(R.id.tvMonthYear)
        rvCalendarGrid = view.findViewById(R.id.rvCalendarGrid)

        cardFromTime = view.findViewById(R.id.cardFromTime)
        cardToTime = view.findViewById(R.id.cardToTime)
        tvFromTimeValue = view.findViewById(R.id.tvFromTimeValue)
        tvToTimeValue = view.findViewById(R.id.tvToTimeValue)

        btnClearFilter = view.findViewById(R.id.btnClearFilter)
        btnApplyFilter = view.findViewById(R.id.btnApplyFilter)

        rvCalendarGrid.layoutManager = GridLayoutManager(context, 7)
    }

    private fun setupListeners() {
        btnCloseDialog.setOnClickListener { dialog.dismiss() }

        btnPrevMonth.setOnClickListener {
            val prevMonthCal = (currentDisplayedCalendar.clone() as Calendar).apply {
                add(Calendar.MONTH, -1)
            }
            if (prevMonthCal.get(Calendar.YEAR) >= minCalendar.get(Calendar.YEAR) ||
                (prevMonthCal.get(Calendar.YEAR) == minCalendar.get(Calendar.YEAR) &&
                        prevMonthCal.get(Calendar.MONTH) >= minCalendar.get(Calendar.MONTH))) {
                currentDisplayedCalendar.add(Calendar.MONTH, -1)
                updateCalendarDisplay()
            } else {
                Toast.makeText(context, "Cannot go beyond 3 years in the past", Toast.LENGTH_SHORT).show()
            }
        }

        btnNextMonth.setOnClickListener {
            val nextMonthCal = (currentDisplayedCalendar.clone() as Calendar).apply {
                add(Calendar.MONTH, 1)
            }
            if (nextMonthCal.get(Calendar.YEAR) <= maxCalendar.get(Calendar.YEAR) ||
                (nextMonthCal.get(Calendar.YEAR) == maxCalendar.get(Calendar.YEAR) &&
                        nextMonthCal.get(Calendar.MONTH) <= maxCalendar.get(Calendar.MONTH))) {
                currentDisplayedCalendar.add(Calendar.MONTH, 1)
                updateCalendarDisplay()
            } else {
                Toast.makeText(context, "Cannot go beyond 3 years in the future", Toast.LENGTH_SHORT).show()
            }
        }

        cardFromTime.setOnClickListener {
            showTimePicker(fromTimeStr) { time ->
                fromTimeStr = time
                tvFromTimeValue.text = time
            }
        }

        cardToTime.setOnClickListener {
            showTimePicker(toTimeStr) { time ->
                toTimeStr = time
                tvToTimeValue.text = time
            }
        }

        btnClearFilter.setOnClickListener {
            selectedStartDate = null
            selectedEndDate = null
            tvFromDateValue.text = "Select"
            tvToDateValue.text = "Select"
            updateCalendarDisplay()
        }

        btnApplyFilter.setOnClickListener {
            onFilterApplied(selectedStartDate, selectedEndDate, fromTimeStr, toTimeStr)
            dialog.dismiss()
        }
    }

    private fun updateCalendarDisplay() {
        tvMonthYear.text = monthYearFormat.format(currentDisplayedCalendar.time)

        if (selectedStartDate != null) {
            tvFromDateValue.text = dateFormat.format(selectedStartDate!!.time)
        } else {
            tvFromDateValue.text = "Select"
        }

        if (selectedEndDate != null) {
            tvToDateValue.text = dateFormat.format(selectedEndDate!!.time)
        } else {
            tvToDateValue.text = "Select"
        }

        val daysList = buildDaysListForMonth(currentDisplayedCalendar)
        rvCalendarGrid.adapter = CalendarAdapter(daysList)
    }

    private fun buildDaysListForMonth(cal: Calendar): List<CalendarDayItem> {
        val days = mutableListOf<CalendarDayItem>()

        val monthCal = (cal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }

        val firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK) - 1 // 0 for Sunday
        val maxDaysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Previous month filler days
        for (i in 0 until firstDayOfWeek) {
            days.add(CalendarDayItem(dayNumber = 0, date = null, isCurrentMonth = false))
        }

        // Current month days
        for (day in 1..maxDaysInMonth) {
            val dateCal = (monthCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, day)
            }
            days.add(CalendarDayItem(dayNumber = day, date = dateCal, isCurrentMonth = true))
        }

        return days
    }

    private fun showTimePicker(currentTimeStr: String, onTimeSelected: (String) -> Unit) {
        val cal = Calendar.getInstance()
        var hour = cal.get(Calendar.HOUR_OF_DAY)
        var minute = cal.get(Calendar.MINUTE)

        val timePicker = TimePickerDialog(context, { _, selectedHour, selectedMinute ->
            val isPm = selectedHour >= 12
            val formattedHour = when {
                selectedHour == 0 -> 12
                selectedHour > 12 -> selectedHour - 12
                else -> selectedHour
            }
            val formattedMinute = String.format(Locale.getDefault(), "%02d", selectedMinute)
            val amPm = if (isPm) "PM" else "AM"
            onTimeSelected(String.format(Locale.getDefault(), "%02d:%s %s", formattedHour, formattedMinute, amPm))
        }, hour, minute, false)

        timePicker.show()
    }

    fun show() {
        dialog.show()
    }

    inner class CalendarAdapter(private val days: List<CalendarDayItem>) :
        RecyclerView.Adapter<CalendarAdapter.DayViewHolder>() {

        inner class DayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val cardDayBg: MaterialCardView = itemView.findViewById(R.id.cardDayBg)
            val tvDayNumber: TextView = itemView.findViewById(R.id.tvDayNumber)
            val layoutDayContainer: View = itemView.findViewById(R.id.layoutDayContainer)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_calendar_day, parent, false)
            return DayViewHolder(view)
        }

        override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
            val item = days[position]

            if (!item.isCurrentMonth || item.date == null) {
                holder.tvDayNumber.text = ""
                holder.cardDayBg.setCardBackgroundColor(Color.TRANSPARENT)
                holder.layoutDayContainer.setBackgroundColor(Color.TRANSPARENT)
                holder.itemView.setOnClickListener(null)
                return
            }

            holder.tvDayNumber.text = item.dayNumber.toString()
            val dayCal = item.date

            val isStart = isSameDay(dayCal, selectedStartDate)
            val isEnd = isSameDay(dayCal, selectedEndDate)
            val isInRange = isBetweenDays(dayCal, selectedStartDate, selectedEndDate)

            val terracottaColor = ContextCompat.getColor(context, R.color.terracotta)
            val darkText = ContextCompat.getColor(context, R.color.darkText)
            val rangeBgColor = Color.parseColor("#FDE8E0")

            when {
                isStart || isEnd -> {
                    holder.cardDayBg.setCardBackgroundColor(terracottaColor)
                    holder.tvDayNumber.setTextColor(Color.WHITE)
                    holder.layoutDayContainer.setBackgroundColor(Color.TRANSPARENT)
                }
                isInRange -> {
                    holder.cardDayBg.setCardBackgroundColor(rangeBgColor)
                    holder.tvDayNumber.setTextColor(darkText)
                    holder.layoutDayContainer.setBackgroundColor(rangeBgColor)
                }
                else -> {
                    holder.cardDayBg.setCardBackgroundColor(Color.TRANSPARENT)
                    holder.tvDayNumber.setTextColor(darkText)
                    holder.layoutDayContainer.setBackgroundColor(Color.TRANSPARENT)
                }
            }

            holder.itemView.setOnClickListener {
                if (selectedStartDate == null || (selectedStartDate != null && selectedEndDate != null)) {
                    selectedStartDate = dayCal
                    selectedEndDate = null
                } else if (selectedStartDate != null && selectedEndDate == null) {
                    if (dayCal.before(selectedStartDate)) {
                        selectedStartDate = dayCal
                        selectedEndDate = null
                    } else {
                        selectedEndDate = dayCal
                    }
                }
                updateCalendarDisplay()
            }
        }

        override fun getItemCount(): Int = days.size

        private fun isSameDay(cal1: Calendar?, cal2: Calendar?): Boolean {
            if (cal1 == null || cal2 == null) return false
            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                    cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        }

        private fun isBetweenDays(cal: Calendar, start: Calendar?, end: Calendar?): Boolean {
            if (start == null || end == null) return false
            val calTime = cal.timeInMillis
            val startTime = start.timeInMillis
            val endTime = end.timeInMillis
            return calTime in (startTime + 86400000)..<endTime
        }
    }
}

data class CalendarDayItem(
    val dayNumber: Int,
    val date: Calendar?,
    val isCurrentMonth: Boolean
)
