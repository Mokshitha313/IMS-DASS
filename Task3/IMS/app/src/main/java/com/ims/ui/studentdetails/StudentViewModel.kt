package com.ims.ui.studentdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ims.data.model.Student
import com.ims.data.repository.StudentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {
    val allStudents: StateFlow<List<Student>> = studentRepository.getAllStudents()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun getStudentById(id: String) = studentRepository.getStudentById(id)

    fun saveStudent(student: Student) {
        viewModelScope.launch {
            studentRepository.insertStudent(student)
        }
    }
}
