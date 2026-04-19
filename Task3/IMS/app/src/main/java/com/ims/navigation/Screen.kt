package com.ims.navigation

object Screen {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val EXAMINATIONS = "examinations"
    const val STUDENT_DETAILS = "student_details"
    const val ADD_STUDENT = "add_student"
    const val ADD_EXAM = "add_exam"

    fun enterMarks(examId: String) = "enter_marks/$examId"
    fun viewResults(examId: String) = "view_results/$examId"
    fun studentProfile(studentId: String) = "student_profile/$studentId"
}
