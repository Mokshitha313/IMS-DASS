package com.ims.ui.dashboard

import androidx.lifecycle.ViewModel
import com.ims.data.repository.ExamRepository
import com.ims.data.repository.StudentRepository
import kotlinx.coroutines.flow.map

class DashboardViewModel(
    private val studentRepository: StudentRepository,
    private val examRepository: ExamRepository
) : ViewModel() {
    val totalStudents = studentRepository.getAllStudents().map { it.size }
    val activeExams = examRepository.getAllExams().map { it.size }
    val upcomingExams = examRepository.getAllExams().map { exams -> exams.filter { it.date.contains("May") }.size }
}
