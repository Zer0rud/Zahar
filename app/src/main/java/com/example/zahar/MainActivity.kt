package com.example.zahar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.zahar.ui.theme.ZaharTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZaharTheme {
                EcoClickerApp()
            }
        }
    }
}

@Composable
fun EcoClickerApp(vm: GameViewModel = viewModel()) {
    if (vm.playerName.isEmpty()) {
        LoginScreen(onRegister = { name -> vm.registerPlayer(name) })
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = listOf("game", "boosts", "quests")

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = currentRoute == "game",
                        onClick = {
                            navController.navigate("game") {
                                popUpTo("game") { inclusive = true }
                            }
                        },
                        icon = { Icon(Icons.Default.SportsEsports, contentDescription = "Игра") },
                        label = { Text("Игра") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "boosts",
                        onClick = {
                            navController.navigate("boosts") {
                                popUpTo("game")
                            }
                        },
                        icon = { Icon(Icons.Default.Bolt, contentDescription = "Бусты") },
                        label = { Text("Бусты") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "quests",
                        onClick = {
                            navController.navigate("quests") {
                                popUpTo("game")
                            }
                        },
                        icon = { Icon(Icons.Default.Checklist, contentDescription = "Задания") },
                        label = { Text("Задания") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "game",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("game") {
                GameScreen(
                    vm = vm,
                    onOpenProfile = { navController.navigate("profile") },
                    onOpenDaily = { navController.navigate("daily") }
                )
            }
            composable("boosts") {
                BoostsScreen(vm = vm)
            }
            composable("quests") {
                QuestsScreen(vm = vm)
            }
            composable("profile") {
                ProfileScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onOpenLeaderboard = { navController.navigate("leaderboard") }
                )
            }
            composable("daily") {
                DailyBonusScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("leaderboard") {
                LeaderboardScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
