package com.example.brawlhub.ui.screens.common

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.brawlhub.ui.screens.clan.ClanDetailScreen
import com.example.brawlhub.ui.screens.clan.ClanScreen
import com.yourpackage.ui.screens.common.HomeScreen

sealed class Routes(val route: String) {
    object Home : Routes("home")
    object Clan : Routes("clans")               // changed from "clanSearch"
    object Player : Routes("playerSearch")
    object ClanDetails : Routes("clanDetails/{clanId}") // for details screen
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = Routes.Home.route) {

        // Home
        composable(Routes.Home.route) {
            HomeScreen(
                onNavigateToClan = { navController.navigate(Routes.Clan.route) }
            )
        }

        // Clan List
        composable(Routes.Clan.route) {
            ClanScreen(
                onBack = { navController.popBackStack() },
                onClanClick = { clanId ->
                    navController.navigate("clanDetails/$clanId")
                }
            )
        }

        // Clan Details
        composable(
            route = "clanDetails/{clanId}",
            arguments = listOf(navArgument("clanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val clanId = backStackEntry.arguments?.getInt("clanId") ?: 0
            ClanDetailScreen(
                clanId = clanId,
                onBack = { navController.popBackStack() }
            )
        }

    }
}
