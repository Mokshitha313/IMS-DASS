package com.ims.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ims.data.repository.ExamRepository
import com.ims.data.repository.StudentRepository
import com.ims.ui.dashboard.DashboardViewModel
import com.ims.ui.examination.ExamViewModel
import com.ims.ui.studentdetails.StudentViewModel

class AppViewModelFactory(
    private val studentRepository: StudentRepository,
    private val examRepository: ExamRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(studentRepository, examRepository) as T
        }
        if (modelClass.isAssignableFrom(ExamViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExamViewModel(examRepository, studentRepository) as T
        }
        if (modelClass.isAssignableFrom(StudentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudentViewModel(studentRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
