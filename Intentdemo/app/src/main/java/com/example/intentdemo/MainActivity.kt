package com.example.intentdemo
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val username = findViewById<EditText>(R.id.etUsername)
        val password = findViewById<EditText>(R.id.etPassword)
        val login = findViewById<Button>(R.id.btnLogin)
        val clear = findViewById<Button>(R.id.btnClear)

        login.setOnClickListener {

            val user = username.text.toString().trim()
            val pass = password.text.toString().trim()

            if (user.isEmpty()) {
                username.error = "Username is required"
                username.requestFocus()
                return@setOnClickListener
            }

            if (pass.isEmpty()) {
                password.error = "Password is required"
                password.requestFocus()
                return@setOnClickListener
            }

            // Send username and password to Result Screen
            val intent = Intent(this, resultscreen::class.java)
            intent.putExtra("username", user)
            intent.putExtra("password", pass)
            startActivity(intent)
        }

        clear.setOnClickListener {
            username.text.clear()
            password.text.clear()
        }
    }
}