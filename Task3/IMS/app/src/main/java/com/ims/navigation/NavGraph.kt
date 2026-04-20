package com.ims.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ims.data.AppState
import com.ims.data.models.UserRole
import com.ims.ui.screens.AddExamScreen
import com.ims.ui.screens.AddStudentScreen
import com.ims.ui.screens.AdmissionApplyScreen
import com.ims.ui.screens.AdmissionsManagementScreen
import com.ims.ui.screens.DashboardScreen
import com.ims.ui.screens.EnterMarksScreen
import com.ims.ui.screens.ExaminationsScreen
import com.ims.ui.screens.ExamQuestionsScreen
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
            route = "exam_questions/{examId}",
            arguments = listOf(
                navArgument("examId") { type = NavType.StringType }
            )
        ) { back ->
            ExamQuestionsScreen(
                navController = navController,
                examId = back.arguments?.getString("examId") ?: ""
            )
        }

        composable(
            route = "enter_marks/{examId}",
            arguments = listOf(navArgument("examId") { type = NavType.StringType })
        ) { backStackEntry ->
            val examId = backStackEntry.arguments?.getString("examId") ?: ""
            val role = AppState.currentRole()
            if (role == UserRole.TEACHER) {
                EnterMarksScreen(navController = navController, examId = examId)
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(
            route = "view_results/{examId}",
            arguments = listOf(navArgument("examId") { type = NavType.StringType })
        ) { backStackEntry ->
            val examId = backStackEntry.arguments?.getString("examId") ?: ""
            val role = AppState.currentRole()
            if (role == UserRole.ADMIN || role == UserRole.TEACHER) {
                ViewResultsScreen(navController = navController, examId = examId)
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable("student_details") {
            val role = AppState.currentRole()
            if (role == UserRole.ADMIN || role == UserRole.TEACHER) {
                StudentDetailsScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(
            route = "student_profile/{studentId}",
            arguments = listOf(navArgument("studentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getString("studentId") ?: ""
            StudentProfileScreen(navController = navController, studentId = studentId)
        }

        composable("add_student") {
            val role = AppState.currentRole()
            if (role == UserRole.ADMIN) {
                AddStudentScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable("add_exam") {
            val role = AppState.currentRole()
            if (role == UserRole.ADMIN || role == UserRole.TEACHER) {
                AddExamScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable("admission_apply") {
            AdmissionApplyScreen(navController = navController)
        }

        composable("admissions") {
            val role = AppState.currentRole()
            if (role == UserRole.ADMIN) {
                AdmissionsManagementScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
    }
}
