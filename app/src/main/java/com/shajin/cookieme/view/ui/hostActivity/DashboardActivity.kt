package com.shajin.cookieme.view.ui.hostActivity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.RecipeDataHolder
import com.shajin.cookieme.databinding.ActivityDashboardBinding
import com.shajin.cookieme.view.ui.dashboard.RecipeDetailsFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor = ContextCompat.getColor(this, R.color.purple_main)
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.isAppearanceLightStatusBars = false

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            val recipe = RecipeDataHolder.selectedRecipe
            if (recipe != null) {
                val fragment = RecipeDetailsFragment().apply {
                    arguments = Bundle().apply {
                        putSerializable("recipe_data", recipe)
                    }
                }

                supportFragmentManager.beginTransaction()
                    .replace(R.id.navHostFragment, fragment)
                    .commit()
            }
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        val navOptions = NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setRestoreState(true)
            .setPopUpTo(
                navController.graph.startDestinationId,
                inclusive = false,
                saveState = true
            )
            .build()

        binding.bottomNav.setOnItemSelectedListener { item ->
            try {
                navController.navigate(item.itemId, null, navOptions)
                true
            } catch (e: Exception) {
                false
            }
        }

        binding.bottomNav.setOnItemReselectedListener { }
    }
}