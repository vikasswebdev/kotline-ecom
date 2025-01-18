package com.example.ecommerceapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Launch MainActivity after the splash screen
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)

        // Close SplashActivity
        finish()
    }
}
