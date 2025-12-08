package com.justnaiz.project_trmp_1

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.justnaiz.project_trmp_1.diary.DiaryFragment
import java.util.*

class MainActivity : AppCompatActivity() {

    companion object {
        lateinit var dataManager: DataManager
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        applySavedTheme()
        applySavedLanguage()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dataManager = DataManager.getInstance(this)
        loadInitialData()

        val savedDate = dataManager.loadSelectedDate() //!!!
        if (savedDate.isEmpty()) {
            dataManager.saveSelectedDate(dataManager.getSafeCurrentDate()) //!!!
        }

        setupNavigation()
    }

    private fun loadInitialData() {
        val savedMeals = dataManager.loadDailyMeals()
        DiaryFragment.dailyMealsMap.clear()
        DiaryFragment.dailyMealsMap.putAll(savedMeals)
    }

    private fun setupNavigation() {
        val navView: BottomNavigationView = findViewById(R.id.bottom_navigation)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        navView.setupWithNavController(navController)

        navView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_calendar -> {
                    if (navController.currentDestination?.id != R.id.navigation_calendar) {
                        navController.navigate(R.id.navigation_calendar)
                    }
                    true
                }
                R.id.navigation_diary -> {
                    val currentDate = dataManager.loadSelectedDate()
                    val bundle = Bundle().apply {
                        putString("selected_date", currentDate)
                    }

                    val currentDest = navController.currentDestination?.id
                    if (currentDest != R.id.navigation_diary &&
                        currentDest != R.id.navigation_meal_products &&
                        currentDest != R.id.navigation_create_product) {
                        navController.navigate(R.id.navigation_diary, bundle)
                    } else {
                        navController.popBackStack(R.id.navigation_diary, false)
                    }
                    true
                }
                R.id.navigation_articles -> {
                    if (navController.currentDestination?.id != R.id.navigation_articles) {
                        navController.navigate(R.id.navigation_articles)
                    }
                    true
                }
                R.id.navigation_profile -> {
                    val currentDest = navController.currentDestination?.id
                    if (currentDest != R.id.navigation_profile &&
                        currentDest != R.id.navigation_change_profile) {
                        navController.navigate(R.id.navigation_profile)
                    } else {
                        navController.popBackStack(R.id.navigation_profile, false)
                    }
                    true
                }
                else -> false
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(updateBaseContextLocale(newBase))
    }

    private fun updateBaseContextLocale(context: Context): Context {
        val sharedPreferences = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val savedLanguage = sharedPreferences.getString("app_language", "ru") ?: "ru"

        val locale = Locale(savedLanguage)
        Locale.setDefault(locale)

        val resources: Resources = context.resources
        val configuration: Configuration = resources.configuration
        configuration.setLocale(locale)

        return context.createConfigurationContext(configuration)
    }
    private fun applySavedLanguage() {
        val sharedPreferences = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val savedLanguage = sharedPreferences.getString("app_language", "ru") ?: "ru"
        setAppLocale(this, savedLanguage)
    }

    private fun setAppLocale(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val resources: Resources = context.resources
        val configuration: Configuration = resources.configuration
        configuration.setLocale(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)

        val sharedPreferences = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        sharedPreferences.edit().putString("app_language", languageCode).apply()
    }

    private fun applySavedTheme() {
        val sharedPreferences = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val savedTheme = sharedPreferences.getString("app_theme", "light") ?: "light"

        when (savedTheme) {
            "light" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            "dark" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}