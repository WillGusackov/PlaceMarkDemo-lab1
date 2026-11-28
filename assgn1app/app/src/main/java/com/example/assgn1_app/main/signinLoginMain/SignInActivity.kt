package com.example.assgn1_app.main.signinLoginMain

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.assgn1_app.R
import com.example.assgn1_app.userPreferences.AppStorage
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import timber.log.Timber
import android.widget.Toast

class SignInActivity : AppCompatActivity() {
    private lateinit var appStorage: AppStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.signin_screen)
        Timber.i("SignInActivity initialized")

        appStorage = AppStorage(this)

        val userNameInput = findViewById<EditText>(R.id.userName)
        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val signUpButton = findViewById<Button>(R.id.signUpButton)

        signUpButton.setOnClickListener {
            val username = userNameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (username.isEmpty()) {
                userNameInput.error = "Please enter a username"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                emailInput.error = "Please enter an email"
                return@setOnClickListener
            }
            if (password.length < 6) {
                passwordInput.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }

            // Save username to Jetpack DataStore
            lifecycleScope.launch {
                appStorage.saveUserName(username)
                Timber.d("Username '$username' saved to Jetpack DataStore")

                // Proceed to Email Confirmation screen
                val intent = Intent(this@SignInActivity, EmailConfirmation::class.java)
                intent.putExtra("email", email)
                startActivity(intent)
            }

            FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    result.user?.sendEmailVerification()
                    lifecycleScope.launch {
                        appStorage.saveUserName(username)
                        startActivity(
                            Intent(this@SignInActivity, EmailConfirmation::class.java)
                                .putExtra("email", email)
                        )
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()
                }
        }
    }
}
