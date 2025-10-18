package com.example.health

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.health.R

class MainActivity : AppCompatActivity() {
    
    private lateinit var bottomNavigationView: BottomNavigationView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        setupNavigation()
    }
    
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        // Bottom Navigation
        bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.setupWithNavController(navController)
        
        // Set navigation bar colors
        bottomNavigationView.setBackgroundColor(ContextCompat.getColor(this, R.color.nav_background))
        bottomNavigationView.itemIconTintList = ContextCompat.getColorStateList(this, R.color.nav_item_colors)
        bottomNavigationView.itemTextColor = ContextCompat.getColorStateList(this, R.color.nav_item_colors)
        
        // Optional: Add custom navigation logic
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    // Navigate to Dashboard Fragment
                    navController.navigate(R.id.nav_dashboard)
                    true
                }
                R.id.nav_habits -> {
                    // Navigate to Habits Fragment
                    navController.navigate(R.id.nav_habits)
                    true
                }
                R.id.nav_mood_journal -> {
                    // Navigate to Mood Journal Fragment
                    navController.navigate(R.id.nav_mood_journal)
                    true
                }
                R.id.nav_settings -> {
                    // Navigate to Settings Fragment
                    navController.navigate(R.id.nav_settings)
                    true
                }
                else -> false
            }
        }
        
        // Optional: Set default selected item (Dashboard is already set as startDestination in nav_graph)
        bottomNavigationView.selectedItemId = R.id.nav_dashboard
    }
}