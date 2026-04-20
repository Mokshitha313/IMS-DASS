package com.ims.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object Examinations : Screen("examinations")
    object StudentDetails : Screen("student_details")
    object AddStudent : Screen("add_student")
    object AddExam : Screen("add_exam")
    object AdmissionApply : Screen("admission_apply")
    object Admissions : Screen("admissions")

    companion object {
        fun enterMarks(examId: String) = "enter_marks/$examId"
        fun viewResults(examId: String) = "view_results/$examId"
        fun studentProfile(studentId: String) = "student_profile/$studentId"
    }
}
