package com.example.assgn1_app.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.assgn1_app.R
import com.example.assgn1_app.eventsPack.EventData
import com.example.assgn1_app.eventsPack.EventItem
import com.example.assgn1_app.eventsPack.EventParser
import com.example.assgn1_app.eventsPack.EventsFeed
import com.example.assgn1_app.eventsPack.extractPlace
import com.example.assgn1_app.main.signinLoginMain.LoginActivity
import com.example.assgn1_app.main.signinLoginMain.SignInActivity
import com.example.assgn1_app.userPreferences.AppStorage
import com.example.assgn1_app.userPreferences.UserPrefActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber

class MainActivity : AppCompatActivity() {
    private lateinit var appStorage: AppStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appStorage = AppStorage(this)

        //====== checking if user is already logged in (username exists in Jetpack DataStore) ==============
        lifecycleScope.launch {
            val prefs = appStorage.appPreferencesFlow.first()
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null && user.isEmailVerified) {
                // Logged in and verified: show the dashboard
                setContentView(R.layout.activity_main)
                setupDashboard()
                findViewById<View>(R.id.main)?.setBackgroundResource(
                    if (prefs.isDarkModeEnabled) R.drawable.backgroundblack else R.drawable.background_main_events
                )
                Timber.i("User '${user.email}' is logged in. Loaded dashboard.")
            } else {
                setContentView(R.layout.signin_or_login)
                setupAuthScreen()
                val rootLayout = findViewById<View>(R.id.developerSignInButton)?.rootView ?: findViewById<View>(android.R.id.content)
                rootLayout?.setBackgroundResource(
                    if (prefs.isDarkModeEnabled) R.drawable.backgroundblack else R.drawable.background_main_events
                )
                Timber.i("No verified user found. Loaded signin_or_login.")
            }
        }
    }

    private fun setupDashboard() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val usernameTextView = findViewById<android.widget.TextView>(R.id.usernameTextView)
        val logoutButton = findViewById<android.widget.ImageButton>(R.id.logoutButton)
        val userProfileLayout = findViewById<android.widget.LinearLayout>(R.id.userProfileLayout)

        userProfileLayout.setOnClickListener {
            startActivity(Intent(this, UserPrefActivity::class.java))
        }

        lifecycleScope.launch {
            val prefs = appStorage.appPreferencesFlow.first()
            val username = if (prefs.userName.isNotEmpty()) {
                prefs.userName
            } else {
                FirebaseAuth.getInstance().currentUser?.email?.substringBefore("@") ?: "User"
            }
            usernameTextView.text = username

            if (prefs.isDarkModeEnabled) {
                findViewById<android.widget.TextView>(R.id.mainTitle)?.setTextColor(android.graphics.Color.WHITE)
            }
        }

        logoutButton.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Timber.i("User logged out")
            recreate()
        }

        // Fetch and update events from EventsFeed every time the user enters the app
        lifecycleScope.launch {
            try {
                val devEvents = EventsFeed.load()
                if (devEvents.isNotEmpty()) {
                    EventData.eventsStore.clear()
                    for (devEvent in devEvents) {
                        val eventItem = EventItem(
                            title = devEvent.title,
                            link = devEvent.link,
                            pubDate = devEvent.date ?: "N/A",
                            description = devEvent.description,
                            category = devEvent.categories.joinToString(", "),
                            location = extractPlace(devEvent.description)
                        )
                        EventData.eventsStore.create(eventItem)
                    }
                    Timber.i("Successfully updated ${devEvents.size} events from EventsFeed on app entry.")
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to update events from EventsFeed on app entry; retaining local cache.")
                if (EventData.eventsStore.findAll().isEmpty()) {
                    EventParser.loadEventsFromXml(this@MainActivity, EventData.eventsStore)
                }
            }
        }

        val viewMarksButton = findViewById<Button>(R.id.viewMarksButton)
        val addMarkButton = findViewById<Button>(R.id.addMarkButton)
        val viewEventsButton = findViewById<Button>(R.id.viewEventsButton)

        viewMarksButton.setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }
        addMarkButton.setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }
        viewEventsButton.setOnClickListener {
            startActivity(Intent(this, EventListActivity::class.java))
        }
    }

    private fun setupAuthScreen() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.developerSignInButton)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val signUpButton = findViewById<Button>(R.id.signUpButton)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val developerSignInButton = findViewById<Button>(R.id.developerSignInButton)

        signUpButton.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
        }
        loginButton.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        developerSignInButton.setOnClickListener {
            Timber.d("Developer sign in clicked")
        }
    }
}
