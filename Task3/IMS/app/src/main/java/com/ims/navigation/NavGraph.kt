package com.ims.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ims.ui.screens.AddExamScreen
import com.ims.ui.screens.AddStudentScreen
import com.ims.ui.screens.DashboardScreen
import com.ims.ui.screens.EnterMarksScreen
import com.ims.ui.screens.ExaminationsScreen
import com.ims.ui.screens.LoginScreen
import com.ims.ui.screens.StudentDetailsScreen
import com.ims.ui.screens.StudentProfileScreen
import com.ims.ui.screens.ViewResultsScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(navController = navController)
        }

        composable("dashboard") {
            DashboardScreen(navController = navController)
        }

        composable("examinations") {
            ExaminationsScreen(navController = navController)
        }

        composable(
            route = "enter_marks/{examId}",
            arguments = listOf(navArgument("examId") { type = NavType.StringType })
        ) { backStackEntry ->
            val examId = backStackEntry.arguments?.getString("examId") ?: ""
            EnterMarksScreen(navController = navController, examId = examId)
        }

        composable(
            route = "view_results/{examId}",
            arguments = listOf(navArgument("examId") { type = NavType.StringType })
        ) { backStackEntry ->
            val examId = backStackEntry.arguments?.getString("examId") ?: ""
            ViewResultsScreen(navController = navController, examId = examId)
        }

        composable("student_details") {
            StudentDetailsScreen(navController = navController)
        }

        composable(
            route = "student_profile/{studentId}",
            arguments = listOf(navArgument("studentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getString("studentId") ?: ""
            StudentProfileScreen(navController = navController, studentId = studentId)
        }

        composable("add_student") {
            AddStudentScreen(navController = navController)
        }

        composable("add_exam") {
            AddExamScreen(navController = navController)
        }
    }
}
