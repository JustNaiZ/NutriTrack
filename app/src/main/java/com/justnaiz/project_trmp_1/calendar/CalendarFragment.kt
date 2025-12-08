package com.justnaiz.project_trmp_1.calendar

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.justnaiz.project_trmp_1.diary.DailyMeals
import com.justnaiz.project_trmp_1.DataManager
import com.justnaiz.project_trmp_1.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CalendarFragment : Fragment() {

    private var selectedCalendarDate: Long = 0
    private lateinit var calendarView: CalendarView
    private lateinit var tvSelectedDate: TextView
    private lateinit var tvTotalCalories: TextView
    private lateinit var tvTotalWater: TextView
    private lateinit var dataManager: DataManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dataManager = DataManager.Companion.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_calendar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        calendarView = view.findViewById(R.id.calendarView)
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate)
        tvTotalCalories = view.findViewById(R.id.tvTotalCalories)
        tvTotalWater = view.findViewById(R.id.tvTotalWater)

        restoreSelectedDate()

        setupCalendar()
        updateDailyInfo()
    }

    override fun onResume() {
        super.onResume()
        val currentActiveDate = dataManager.loadSelectedDate()

        if (currentActiveDate.isNotEmpty()) {
            try {
                selectedCalendarDate = parseDateToMillis(currentActiveDate)
                calendarView.date = selectedCalendarDate
                updateSelectedDateText(selectedCalendarDate, tvSelectedDate)
                updateDailyInfoForDate(currentActiveDate)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun restoreSelectedDate() {
        val savedDate = dataManager.loadSelectedDate()

        if (savedDate.isNotEmpty()) {
            try {
                selectedCalendarDate = parseDateToMillis(savedDate)
                calendarView.date = selectedCalendarDate
                updateSelectedDateText(selectedCalendarDate, tvSelectedDate)
                updateDailyInfoForDate(savedDate)
            } catch (e: Exception) {
                e.printStackTrace()
                setCurrentDate()
            }
        } else {
            setCurrentDate()
        }
    }

    private fun parseDateToMillis(date: String): Long {
        return try {
            val englishFormat = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH)
            englishFormat.parse(date)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    private fun setCurrentDate() {
        val currentDate = dataManager.getSafeCurrentDate()
        selectedCalendarDate = parseDateToMillis(currentDate)
        calendarView.date = selectedCalendarDate
        updateSelectedDateText(selectedCalendarDate, tvSelectedDate)
    }

    private fun setupCalendar() {
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = Calendar.getInstance().apply {
                set(year, month, dayOfMonth)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val dateMillis = selectedDate.timeInMillis

            selectedCalendarDate = dateMillis
            updateSelectedDateText(dateMillis, tvSelectedDate)

            val newSelectedDate = formatDate(dateMillis)

            dataManager.saveSelectedDate(newSelectedDate)

            updateDailyInfoForDate(newSelectedDate)
            navigateToDiaryForDate(newSelectedDate)
        }
    }

    private fun updateDailyInfo() {
        val currentDate = dataManager.loadSelectedDate()
        updateDailyInfoForDate(currentDate)
    }

    private fun updateDailyInfoForDate(date: String) {
        val totalCalories = getActualCaloriesForDate(date)
        val waterConsumed = dataManager.loadWaterConsumption(date)

        tvTotalCalories.text = getString(R.string.total_calories, totalCalories)
        tvTotalWater.text = getString(R.string.total_water, waterConsumed)
    }

    private fun getActualCaloriesForDate(date: String): Int {
        return try {
            val savedMeals = dataManager.loadDailyMeals()
            val normalizedDate = dataManager.normalizeDate(date)
            val mealsForDate = savedMeals[normalizedDate] ?: DailyMeals(normalizedDate)

            val calories = mealsForDate.getTotalActualCalories()

            calories
        } catch (e: Exception) {
            0
        }
    }

    private fun updateSelectedDateText(dateMillis: Long, textView: TextView?) {
        val formattedDate = formatDate(dateMillis)
        textView?.text = getString(R.string.selected_date, formattedDate)
    }

    private fun formatDate(dateMillis: Long): String {
        val currentLocale = getCurrentLocale(requireContext())
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", currentLocale)
        return dateFormat.format(Date(dateMillis))
    }

    private fun getCurrentLocale(context: Context): Locale {
        val sharedPreferences = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val savedLanguage = sharedPreferences.getString("app_language", "ru")
        return Locale(savedLanguage ?: "ru")
    }

    private fun navigateToDiaryForDate(date: String) {
        val normalizedDate = dataManager.normalizeDate(date)
        dataManager.saveSelectedDate(normalizedDate)

        findNavController().navigate(R.id.navigation_diary)
    }
}