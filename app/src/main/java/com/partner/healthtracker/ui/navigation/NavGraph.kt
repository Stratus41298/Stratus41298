package com.partner.healthtracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.partner.healthtracker.data.repository.HealthRepository
import com.partner.healthtracker.service.PatternDetectionEngine
import com.partner.healthtracker.ui.screens.cycle.CycleScreen
import com.partner.healthtracker.ui.screens.cycle.CycleViewModel
import com.partner.healthtracker.ui.screens.dailylog.DailyLogScreen
import com.partner.healthtracker.ui.screens.dailylog.DailyLogViewModel
import com.partner.healthtracker.ui.screens.dashboard.DashboardScreen
import com.partner.healthtracker.ui.screens.dashboard.DashboardViewModel
import com.partner.healthtracker.ui.screens.insights.InsightsScreen
import com.partner.healthtracker.ui.screens.insights.InsightsViewModel
import com.partner.healthtracker.ui.screens.mood.MoodScreen
import com.partner.healthtracker.ui.screens.mood.MoodViewModel

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Mood : Screen("mood")
    data object Cycle : Screen("cycle")
    data object DailyLog : Screen("daily_log")
    data object Insights : Screen("insights")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    repository: HealthRepository,
    patternEngine: PatternDetectionEngine
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            val viewModel: DashboardViewModel = viewModel(
                factory = DashboardViewModel.Factory(repository, patternEngine)
            )
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToMood = { navController.navigate(Screen.Mood.route) },
                onNavigateToCycle = { navController.navigate(Screen.Cycle.route) },
                onNavigateToDailyLog = { navController.navigate(Screen.DailyLog.route) },
                onNavigateToInsights = { navController.navigate(Screen.Insights.route) }
            )
        }

        composable(Screen.Mood.route) {
            val viewModel: MoodViewModel = viewModel(
                factory = MoodViewModel.Factory(repository)
            )
            MoodScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Cycle.route) {
            val viewModel: CycleViewModel = viewModel(
                factory = CycleViewModel.Factory(repository)
            )
            CycleScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.DailyLog.route) {
            val viewModel: DailyLogViewModel = viewModel(
                factory = DailyLogViewModel.Factory(repository)
            )
            DailyLogScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Insights.route) {
            val viewModel: InsightsViewModel = viewModel(
                factory = InsightsViewModel.Factory(patternEngine)
            )
            InsightsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
