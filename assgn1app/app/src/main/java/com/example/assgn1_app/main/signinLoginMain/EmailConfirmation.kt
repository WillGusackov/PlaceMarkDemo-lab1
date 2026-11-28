package com.example.assgn1_app.main.signinLoginMain

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.assgn1_app.R
import com.example.assgn1_app.main.MainActivity
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber

class EmailConfirmation : AppCompatActivity() {

    private lateinit var verifyButton: Button
    private lateinit var resendButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.email_confirmation)

        Timber.d("EmailConfirmation Activity created")

        verifyButton = findViewById(R.id.verifyButton)
        resendButton = findViewById(R.id.resendButton)

        verifyButton.setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                Toast.makeText(this, "Please sign in again", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            //reload() refreshes the user from Firebase so isEmailVerified is up to date
            user.reload()
                .addOnSuccessListener {
                    if (user.isEmailVerified) {
                        Timber.d("Email verified")
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            "Not verified yet. Check your inbox (and spam).",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
                }
        }

        resendButton.setOnClickListener {
            Timber.d("Resend verification email requested")
            FirebaseAuth.getInstance().currentUser?.sendEmailVerification()
                ?.addOnSuccessListener {
                    Toast.makeText(this, "Verification email sent", Toast.LENGTH_SHORT).show()
                }
                ?.addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
                }
        }
    }
}