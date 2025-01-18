package com.example.ecommerceapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.ecommerceapp.auth.LoginActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if user is logged in
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            // Redirect to login screen
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return // Stop further execution of onCreate
        }

        // Set content view for authenticated users
        setContentView(R.layout.activity_main)

        // Set up NavController
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
        if (navHostFragment != null) {
            val navController = navHostFragment.navController

            // Set up BottomNavigationView
            val bottomNavView = findViewById<BottomNavigationView>(R.id.bottom_nav)
            bottomNavView.setupWithNavController(navController)
        } else {
            throw IllegalStateException("NavHostFragment not found in activity_main.xml")
        }
    }
}
