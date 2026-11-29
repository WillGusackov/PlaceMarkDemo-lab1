package com.example.assgn1_app.userPreferences

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.lifecycleScope
import com.example.assgn1_app.R
import com.example.assgn1_app.main.MainActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber

class UserPrefActivity : AppCompatActivity() {
    private lateinit var appStorage: AppStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.user_prefrences)

        appStorage = AppStorage(this)

        val darkModeSwitch = findViewById<SwitchCompat>(R.id.darkModeSwitch)
        val notificationsSwitch = findViewById<SwitchCompat>(R.id.notificationsSwitch)
        val autoAddCalendarSwitch = findViewById<SwitchCompat>(R.id.autoAddCalendarSwitch)
        val backButton = findViewById<Button>(R.id.backButton)

        // Load saved preferences from DataStore
        lifecycleScope.launch {
            val prefs = appStorage.appPreferencesFlow.first()
            darkModeSwitch.isChecked = prefs.isDarkModeEnabled
            notificationsSwitch.isChecked = prefs.notificationsEnabled
            autoAddCalendarSwitch.isChecked = prefs.autoAddFavoritesToCalendar
        }

        // Toggle Night Mode immediately and save to DataStore
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                appStorage.saveDarkMode(isChecked)
                val mode = if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                AppCompatDelegate.setDefaultNightMode(mode)
                Timber.d("Dark mode set to: $isChecked")
            }
        }

        notificationsSwitch.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                appStorage.saveNotifications(isChecked)
                Timber.d("Notifications set to: $isChecked")
            }
        }

        autoAddCalendarSwitch.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                appStorage.saveAutoAddCalendar(isChecked)
                Timber.d("Auto-add calendar set to: $isChecked")
            }
        }

        backButton.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
