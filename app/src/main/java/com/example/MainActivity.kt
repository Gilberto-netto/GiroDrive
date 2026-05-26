package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.RideRepository
import com.example.ui.AnalyzeRideScreen
import com.example.ui.DashboardScreen
import com.example.ui.SettingsScreen
import com.example.ui.GiroViewModel
import com.example.ui.GiroViewModelFactory
import com.example.ui.theme.MyApplicationTheme

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.util.GiroPreferences
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    
    val database = AppDatabase.getDatabase(this)
    val repository = RideRepository(database.rideDao())
    val factory = GiroViewModelFactory(repository)

    val initialTheme = GiroPreferences.getIsNavyTheme(this)

    setContent {
      val viewModel: GiroViewModel = viewModel(factory = factory)
      
      LaunchedEffect(Unit) {
          viewModel.setInitialTheme(initialTheme)
      }

      val isNavyTheme by viewModel.isNavyTheme.collectAsStateWithLifecycle()
      
      LaunchedEffect(isNavyTheme) {
          GiroPreferences.setIsNavyTheme(this@MainActivity, isNavyTheme)
      }

      MyApplicationTheme(isNavyTheme = isNavyTheme) {
        val navController = rememberNavController()
        
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
          ) {
            composable("dashboard") {
              DashboardScreen(
                viewModel = viewModel,
                onNavigateToAnalyze = { navController.navigate("analyze") },
                onNavigateToSettings = { navController.navigate("settings") }
              )
            }
            composable("analyze") {
              AnalyzeRideScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
              )
            }
            composable("settings") {
              SettingsScreen(
                onBack = { navController.popBackStack() }
              )
            }
          }
        }
      }
    }
  }
}

