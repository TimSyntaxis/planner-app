package com.example.planner

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.planner.presentation.calendar.CalendarScreen
import com.example.planner.presentation.create.CreateTaskScreen
import com.example.planner.presentation.detail.DetailScreen

sealed class Screen(val route: String) {
    object Calendar : Screen("calendar")
    object Detail : Screen("detail/{taskId}") {
        fun createRoute(taskId: Long) = "detail/$taskId"
    }
    object CreateTask : Screen("create_task")
}

@Composable
fun PlannerNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Calendar.route
    ) {
        composable(Screen.Calendar.route) {
            CalendarScreen(
                onTaskClick = { taskId ->
                    navController.navigate(Screen.Detail.createRoute(taskId))
                },
                onCreateClick = {
                    navController.navigate(Screen.CreateTask.route)
                }
            )
        }
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: return@composable
            DetailScreen(
                taskId = taskId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.CreateTask.route) {
            CreateTaskScreen(
                onBackClick = { navController.popBackStack() },
                onTaskCreated = { navController.popBackStack() }
            )
        }
    }
}