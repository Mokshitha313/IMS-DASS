package com.ims.ui.navigation

enum class Screen(val route: String) {
    SPLASH("splash"),
    LOGIN("login"),
    DASHBOARD("dashboard"),
    EXAM_LIST("exam_list"),
    CREATE_EXAM("create_exam"),
    MARK_ENTRY("mark_entry/{examId}"),
    RESULT("result/{examId}"),
    STUDENT_LIST("student_list"),
    STUDENT_DETAIL("student_detail/{studentId}"),
    ADD_STUDENT("add_student?studentId={studentId}")
}
