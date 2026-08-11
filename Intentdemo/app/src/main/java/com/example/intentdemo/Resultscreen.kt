package com.example.intentdemo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class resultscreen : AppCompatActivity() {

    private val targetUsername = "admin"
    private val targetPassword = "1234"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resultscreen)

        val successMessage = findViewById<TextView>(R.id.successMessage)
        val btnOk = findViewById<Button>(R.id.btnOk)

        // Receive data from MainActivity
        val username = intent.getStringExtra("username") ?: ""
        val password = intent.getStringExtra("password") ?: ""

        val loginSuccess =
            username.trim() == targetUsername &&
                    password.trim() == targetPassword

        if (loginSuccess) {
            successMessage.text = "Login Successful!"
        } else {
            successMessage.text = "Login Failed!"
        }

        btnOk.setOnClickListener {

            if (loginSuccess) {
                // Open Dashboard
                val intent = Intent(this, Dashboard::class.java)
                startActivity(intent)
                finish()
            } else {
                // Return to Login Screen
                val intent = Intent(this, MainActivity::class.java)
                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}