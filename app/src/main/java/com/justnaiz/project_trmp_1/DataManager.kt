package com.justnaiz.project_trmp_1

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.justnaiz.project_trmp_1.diary.DailyMeals
import com.justnaiz.project_trmp_1.profile.ProfileData
import java.text.SimpleDateFormat
import java.util.*

class DataManager private constructor(context: Context) {

    companion object {
        @Volatile private var INSTANCE: DataManager? = null

        fun getInstance(context: Context): DataManager =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: DataManager(context.applicationContext).also { INSTANCE = it }
            }
    }

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("app_data", Context.MODE_PRIVATE)

    private val appContext: Context = context.applicationContext

    fun saveSelectedDate(date: String) {
        val normalizedDate = normalizeDate(date)
        sharedPreferences.edit().putString("selected_date", normalizedDate).apply()
    }

    fun loadSelectedDate(): String {
        val date = sharedPreferences.getString("selected_date", "") ?: ""
        return date
    }

    fun saveDailyMeals(dailyMealsMap: Map<String, DailyMeals>) {
        val normalizedMap = mutableMapOf<String, DailyMeals>()

        dailyMealsMap.forEach { (date, meals) ->
            val normalizedDate = normalizeDate(date)
            normalizedMap[normalizedDate] = meals.copy(date = normalizedDate)
        }

        val json = Gson().toJson(normalizedMap)
        sharedPreferences.edit().putString("daily_meals", json).apply()
    }

    fun loadDailyMeals(): Map<String, DailyMeals> {
        val json = sharedPreferences.getString("daily_meals", null)
        return if (json != null) {
            try {
                val type = object : TypeToken<Map<String, DailyMeals>>() {}.type
                val loadedMap = Gson().fromJson<Map<String, DailyMeals>>(json, type) ?: mutableMapOf()

                val normalizedMap = mutableMapOf<String, DailyMeals>()
                loadedMap.forEach { (date, meals) ->
                    val normalizedDate = normalizeDate(date)
                    normalizedMap[normalizedDate] = meals.copy(date = normalizedDate)
                }

                normalizedMap
            } catch (e: Exception) {
                mutableMapOf()
            }
        } else {
            mutableMapOf()
        }
    }

    fun normalizeDate(date: String): String {
        return try {
            val locales = listOf(Locale("ru"), Locale("en"))
            var parsedDate: Date? = null

            for (locale in locales) {
                try {
                    val dateFormat = SimpleDateFormat("dd MMMM yyyy", locale)
                    parsedDate = dateFormat.parse(date)
                    if (parsedDate != null) break
                } catch (e: Exception) {
                    continue
                }
            }

            parsedDate?.let {
                val englishFormat = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH)
                englishFormat.format(it)
            } ?: date
        } catch (e: Exception) {
            date
        }
    }

    fun formatDateForDisplay(date: String): String {
        return try {
            val englishFormat = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH)
            val parsedDate = englishFormat.parse(date)

            val currentLocale = getCurrentLocale()
            val displayFormat = SimpleDateFormat("dd MMMM yyyy", currentLocale)
            parsedDate?.let { displayFormat.format(it) } ?: date
        } catch (e: Exception) {
            date
        }
    }

    fun getCurrentLocale(): Locale {
        val sharedPreferences = appContext.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val savedLanguage = sharedPreferences.getString("app_language", "ru")
        return Locale(savedLanguage ?: "ru")
    }

    fun saveProfile(profileData: ProfileData) {
        with(sharedPreferences.edit()) {
            putString("username", profileData.username)
            putFloat("currentWeight", profileData.currentWeight.toFloat())
            putFloat("targetWeight", profileData.targetWeight.toFloat())
            putInt("age", profileData.age)
            putString("gender", profileData.gender)

            val activityFloat = profileData.activityLevel.toFloat()
            putFloat("activityLevel", activityFloat)

            putFloat("height", profileData.height.toFloat())
            putInt("dailyCalorieGoal", profileData.dailyCalorieGoal)
            apply()
        }
    }

    fun loadProfile(): ProfileData {
        val activityLevelFloat = sharedPreferences.getFloat("activityLevel", 1.375f)
        val activityLevelDouble = activityLevelFloat.toDouble()

        val profile = ProfileData(
            username = sharedPreferences.getString("username", "Anonymous") ?: "Anonymous",
            currentWeight = sharedPreferences.getFloat("currentWeight", 70.0f).toDouble(),
            targetWeight = sharedPreferences.getFloat("targetWeight", 65.0f).toDouble(),
            age = sharedPreferences.getInt("age", 25),
            gender = sharedPreferences.getString("gender", "male") ?: "male",
            activityLevel = activityLevelDouble,
            height = sharedPreferences.getFloat("height", 170.0f).toDouble(),
            dailyCalorieGoal = sharedPreferences.getInt("dailyCalorieGoal", 0)
        )
        return profile
    }

    fun getSafeCurrentDate(): String {
        return try {
            val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH)
            val calendar = Calendar.getInstance()
            dateFormat.format(calendar.time)
        } catch (e: Exception) {
            val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH)
            val calendar = Calendar.getInstance()
            dateFormat.format(calendar.time)
        }
    }

    fun saveWaterConsumption(date: String, milliliters: Int) {
        val normalizedDate = normalizeDate(date)
        sharedPreferences.edit().putInt("water_$normalizedDate", milliliters).apply()
    }

    fun loadWaterConsumption(date: String): Int {
        val normalizedDate = normalizeDate(date)
        return sharedPreferences.getInt("water_$normalizedDate", 0)
    }

}