package com.ims.ui.examination

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ims.data.model.ExamResult
import com.ims.ui.theme.PrimaryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkEntryScreen(
    examId: String,
    viewModel: ExamViewModel,
    onNavigateBack: () -> Unit
) {
    val exam by viewModel.getExamById(examId).collectAsState(initial = null)
    val students by viewModel.getStudentsForBatch(exam?.batch ?: "").collectAsState(initial = emptyList())
    
    val marksState = remember { mutableStateMapOf<String, String>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enter Marks — ${exam?.name.orEmpty()}", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = Color.White, tonalElevation = 8.dp) {
                Button(
                    onClick = {
                        val results = students.map { student ->
                            val marks = marksState[student.id]?.toFloatOrNull() ?: 0f
                            val grade = calculateGrade(marks, exam?.maxMarks ?: 100)
                            ExamResult(
                                id = "res_${examId}_${student.id}",
                                examId = examId,
                                studentId = student.id,
                                marksObtained = marks,
                                grade = grade,
                                remarks = "Entered"
                            )
                        }
                        viewModel.saveExamResults(results)
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                ) {
                    Text("Save All Marks")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            exam?.let { e ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryColor.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Subject: ${e.subject}", fontWeight = FontWeight.Bold)
                        Text(text = "Batch: ${e.batch} | Max Marks: ${e.maxMarks}")
                    }
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(students) { student ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = student.name, fontWeight = FontWeight.SemiBold)
                            Text(text = student.id, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        
                        OutlinedTextField(
                            value = marksState[student.id] ?: "",
                            onValueChange = { marksState[student.id] = it },
                            modifier = Modifier.width(100.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            placeholder = { Text("0") }
                        )
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        val marks = marksState[student.id]?.toFloatOrNull() ?: 0f
                        val grade = calculateGrade(marks, exam?.maxMarks ?: 100)
                        
                        Surface(
                            color = PrimaryColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = grade,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = PrimaryColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

fun calculateGrade(marks: Float, maxMarks: Int): String {
    val percentage = (marks / maxMarks) * 100
    return when {
        percentage >= 90 -> "A+"
        percentage >= 80 -> "A"
        percentage >= 70 -> "B+"
        percentage >= 60 -> "B"
        percentage >= 50 -> "C"
        else -> "F"
    }
}
