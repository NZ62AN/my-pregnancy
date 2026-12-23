package com.faridsolgi.persiandatepicker

import android.app.AlertDialog
import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.TextView

class PersianDate(var year: Int = 1403, var month: Int = 1, var day: Int = 1)

class PersianDatePickerDialog(private val context: Context) {

    interface Listener {
        fun onDateSelected(date: PersianDate)
        fun onDismissed()
    }

    private var titleText: String = "انتخاب تاریخ"
    private var positiveText: String = "تایید"
    private var negativeText: String = "لغو"
    private var todayText: String = "امروز"
    private var isTodayVisible: Boolean = true
    private var isEnglish: Boolean = false
    private var selectedYear: Int = 1403
    private var selectedMonth: Int = 1
    private var selectedDay: Int = 1
    private var listener: Listener? = null

    fun setTitle(title: String) = apply { this.titleText = title }
    fun setInitialDate(year: Int, month: Int, day: Int) = apply {
        this.selectedYear = year
        this.selectedMonth = month
        this.selectedDay = day
    }
    fun setPositiveButtonString(text: String) = apply { this.positiveText = text }
    fun setNegativeButton(text: String) = apply { this.negativeText = text }
    fun setTodayButton(text: String) = apply { this.todayText = text }
    fun setTodayButtonVisible(visible: Boolean) = apply { this.isTodayVisible = visible }
    fun setEnglish(isEnglish: Boolean) = apply { this.isEnglish = isEnglish }
    fun setListener(listener: Listener) = apply { this.listener = listener }

    fun show() {
        val rootLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(32, 24, 32, 24)
        }

        val yearPicker = NumberPicker(context).apply {
            minValue = 1380
            maxValue = 1430
            value = selectedYear
        }

        val monthPicker = NumberPicker(context).apply {
            minValue = 1
            maxValue = 12
            value = selectedMonth
        }

        val dayPicker = NumberPicker(context).apply {
            minValue = 1
            maxValue = 31
            value = selectedDay
        }

        monthPicker.setOnValueChangedListener { _, _, newMonth ->
            dayPicker.maxValue = if (newMonth <= 6) 31 else if (newMonth <= 11) 30 else 29
        }

        rootLayout.addView(yearPicker, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f))
        rootLayout.addView(monthPicker, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        rootLayout.addView(dayPicker, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        val builder = AlertDialog.Builder(context)
            .setTitle(titleText)
            .setView(rootLayout)
            .setPositiveButton(positiveText) { _, _ ->
                val date = PersianDate(yearPicker.value, monthPicker.value, dayPicker.value)
                listener?.onDateSelected(date)
            }
            .setNegativeButton(negativeText) { dialog, _ ->
                dialog.dismiss()
                listener?.onDismissed()
            }

        if (isTodayVisible) {
            builder.setNeutralButton(todayText) { _, _ ->
                val now = java.util.Calendar.getInstance()
                val jNow = com.abidarteam.JalaliCalendar.gregorianToJalali(
                    now.get(java.util.Calendar.YEAR),
                    now.get(java.util.Calendar.MONTH) + 1,
                    now.get(java.util.Calendar.DAY_OF_MONTH)
                )
                val date = PersianDate(jNow.year, jNow.month, jNow.day)
                listener?.onDateSelected(date)
            }
        }

        builder.setOnCancelListener { listener?.onDismissed() }
        builder.create().show()
    }
}
