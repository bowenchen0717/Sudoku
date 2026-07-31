package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.SudokuViewModel
import com.example.utils.admob.AdMobManager

class MainActivity : ComponentActivity() {
  override fun getAttributionTag(): String? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      return "admob"
    }
    return super.getAttributionTag()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Google AdMob SDK
    AdMobManager.initialize(this)

    setContent {
      val viewModel: SudokuViewModel = viewModel()
      val appTheme by viewModel.appTheme.collectAsState()
      val isDarkMode by viewModel.isDarkMode.collectAsState()

      MyApplicationTheme(
        darkTheme = isDarkMode,
        sudokuTheme = appTheme
      ) {
        val navController = rememberNavController()
        NavHost(
          navController = navController,
          startDestination = "splash",
          modifier = Modifier.fillMaxSize()
        ) {
          composable("splash") {
            SplashScreen(navController = navController)
          }
          composable("home") {
            HomeScreen(navController = navController, viewModel = viewModel)
          }
          composable("game") {
            GameScreen(navController = navController, viewModel = viewModel)
          }
          composable("stats") {
            StatsScreen(navController = navController, viewModel = viewModel)
          }
          composable("tutorial") {
            TutorialScreen(navController = navController, viewModel = viewModel)
          }
        }
      }
    }
  }
}
