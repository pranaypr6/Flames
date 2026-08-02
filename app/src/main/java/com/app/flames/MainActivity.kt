package com.app.flames

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.flames.ui.screens.HomeScreen
import com.app.flames.ui.screens.ResultScreen
import com.app.flames.ui.theme.FlamesTheme
import com.app.flames.util.AdMobHelper
import com.app.flames.util.FlamesCalculation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize AdMob SDK
        AdMobHelper.initialize(this)

        setContent {
            FlamesTheme {
                val navController = rememberNavController()
                var currentCalculation by remember { mutableStateOf<FlamesCalculation?>(null) }

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            onCalculate = { calculation ->
                                currentCalculation = calculation
                                navController.navigate("result")
                            }
                        )
                    }

                    composable("result") {
                        val calc = currentCalculation
                        if (calc != null) {
                            ResultScreen(
                                calculation = calc,
                                onBack = {
                                    navController.popBackStack("home", inclusive = false)
                                }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                navController.navigate("home")
                            }
                        }
                    }
                }
            }
        }
    }
}
