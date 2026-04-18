package com.ims.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ims.data.repository.ExamRepository
import com.ims.data.repository.StudentRepository
import com.ims.ui.dashboard.DashboardScreen
import com.ims.ui.dashboard.DashboardViewModel
import com.ims.ui.dashboard.LoginScreen
import com.ims.ui.dashboard.SplashScreen
import com.ims.ui.examination.CreateExamScreen
import com.ims.ui.examination.ExamViewModel
import com.ims.ui.examination.ExaminationScreen
import com.ims.ui.examination.MarkEntryScreen
import com.ims.ui.examination.ResultScreen
import com.ims.ui.studentdetails.AddStudentScreen
import com.ims.ui.studentdetails.StudentDetailScreen
import com.ims.ui.studentdetails.StudentListScreen
import com.ims.ui.studentdetails.StudentViewModel
import com.ims.util.AppViewModelFactory

@Composable
fun NavGraph(
    navController: NavHostController,
    studentRepository: StudentRepository,
    examRepository: ExamRepository
) {
    val factory = AppViewModelFactory(studentRepository, examRepository)

    NavHost(
        navController = navController,
        startDestination = Screen.SPLASH.route
    ) {
        composable(Screen.SPLASH.route) {
            SplashScreen(onNavigateToLogin = {
                navController.navigate(Screen.LOGIN.route) {
                    popUpTo(Screen.SPLASH.route) { inclusive = true }
                }
            })
        }
        
        composable(Screen.LOGIN.route) {
            LoginScreen(onNavigateToDashboard = {
                navController.navigate(Screen.DASHBOARD.route) {
                    popUpTo(Screen.LOGIN.route) { inclusive = true }
                }
            })
        }
        
        composable(Screen.DASHBOARD.route) {
            val viewModel: DashboardViewModel = viewModel(factory = factory)
            DashboardScreen(
                viewModel = viewModel,
                onNavigateTo = { route -> navController.navigate(route) }
            )
        }
        
        composable(Screen.EXAM_LIST.route) {
            val viewModel: ExamViewModel = viewModel(factory = factory)
            ExaminationScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onCreateExam = { navController.navigate(Screen.CREATE_EXAM.route) },
                onViewResults = { examId -> navController.navigate(Screen.RESULT.route.replace("{examId}", examId)) },
                onEnterMarks = { examId -> navController.navigate(Screen.MARK_ENTRY.route.replace("{examId}", examId)) }
            )
        }
        
        composable(Screen.CREATE_EXAM.route) {
            val viewModel: ExamViewModel = viewModel(factory = factory)
            CreateExamScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.MARK_ENTRY.route,
            arguments = listOf(navArgument("examId") { type = NavType.StringType })
        ) { backStackEntry ->
            val examId = backStackEntry.arguments?.getString("examId") ?: return@composable
            val viewModel: ExamViewModel = viewModel(factory = factory)
            MarkEntryScreen(
                examId = examId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.RESULT.route,
            arguments = listOf(navArgument("examId") { type = NavType.StringType })
        ) { backStackEntry ->
            val examId = backStackEntry.arguments?.getString("examId") ?: return@composable
            val viewModel: ExamViewModel = viewModel(factory = factory)
            ResultScreen(
                examId = examId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.STUDENT_LIST.route) {
            val viewModel: StudentViewModel = viewModel(factory = factory)
            StudentListScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onStudentClick = { studentId -> navController.navigate(Screen.STUDENT_DETAIL.route.replace("{studentId}", studentId)) },
                onAddStudent = { navController.navigate("add_student") }
            )
        }
        
        composable(
            route = Screen.STUDENT_DETAIL.route,
            arguments = listOf(navArgument("studentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getString("studentId") ?: return@composable
            val viewModel: StudentViewModel = viewModel(factory = factory)
            StudentDetailScreen(
                studentId = studentId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditStudent = { id -> navController.navigate("add_student?studentId=$id") }
            )
        }
        
        composable(
            route = Screen.ADD_STUDENT.route,
            arguments = listOf(navArgument("studentId") { 
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getString("studentId")
            val viewModel: StudentViewModel = viewModel(factory = factory)
            AddStudentScreen(
                studentId = studentId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
