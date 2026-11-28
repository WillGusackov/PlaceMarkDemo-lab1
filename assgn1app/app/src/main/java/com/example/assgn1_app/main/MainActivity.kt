package com.example.assgn1_app.main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.assgn1_app.R
import com.example.assgn1_app.main.signinLoginMain.LoginActivity
import com.example.assgn1_app.main.signinLoginMain.SignInActivity
import com.example.assgn1_app.userPreferences.AppStorage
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
            val preferences = appStorage.appPreferencesFlow.first()
            if (preferences.userName.isNotEmpty()) {
                // User is already logged in then Show main dashboard
                setContentView(R.layout.activity_main)
                setupDashboard()
                Timber.i("User '${preferences.userName}' is logged in. Loaded dashboard.")
            } else {
                // Not logged in then Show sign-in / login welcome screen
                setContentView(R.layout.signin_or_login)
                setupAuthScreen()
                Timber.i("No logged in user found. Loaded signin_or_login.")
            }
        }
    }

    private fun setupDashboard() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val viewMarksButton = findViewById<Button>(R.id.viewMarksButton)
        val addMarkButton = findViewById<Button>(R.id.addMarkButton)
        val viewEventsButton = findViewById<Button>(R.id.viewEventsButton)

        viewMarksButton.setOnClickListener {
            startActivity(Intent(this, MarkListActivity::class.java))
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
