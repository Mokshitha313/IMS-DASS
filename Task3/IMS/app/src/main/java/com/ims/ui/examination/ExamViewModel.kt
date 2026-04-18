package com.ims.ui.examination

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ims.data.model.Exam
import com.ims.data.model.ExamResult
import com.ims.data.repository.ExamRepository
import com.ims.data.repository.StudentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExamViewModel(
    private val examRepository: ExamRepository,
    private val studentRepository: StudentRepository
) : ViewModel() {
    val allExams: StateFlow<List<Exam>> = examRepository.getAllExams()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun getExamById(id: String): Flow<Exam?> = examRepository.getExamById(id)
    
    fun createExam(exam: Exam) {
        viewModelScope.launch {
            examRepository.insertExam(exam)
        }
    }
    
    fun getStudentsForBatch(batch: String) = studentRepository.getStudentsByBatch(batch)
    
    fun getResultsForExam(examId: String) = examRepository.getResultsForExam(examId)
    
    fun saveExamResults(results: List<ExamResult>) {
        viewModelScope.launch {
            examRepository.insertExamResults(results)
        }
    }
}
