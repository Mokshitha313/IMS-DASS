package com.ims.ui.examination

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ims.data.model.Exam
import com.ims.data.model.ExamType
import com.ims.ui.theme.PrimaryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExamScreen(
    viewModel: ExamViewModel,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var batch by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var maxMarks by remember { mutableStateOf("") }
    var examType by remember { mutableStateOf(ExamType.MARKS) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Exam", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Exam Name") },
                modifier = Modifier.fillMaxWidth()
            )
            
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject") },
                modifier = Modifier.fillMaxWidth()
            )
            
            OutlinedTextField(
                value = batch,
                onValueChange = { batch = it },
                label = { Text("Batch (e.g., Batch A)") },
                modifier = Modifier.fillMaxWidth()
            )
            
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date (e.g., 20 May 2025)") },
                modifier = Modifier.fillMaxWidth()
            )
            
            OutlinedTextField(
                value = maxMarks,
                onValueChange = { maxMarks = it },
                label = { Text("Max Marks") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            
            Text("Exam Type", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ExamType.values().forEach { type ->
                    FilterChip(
                        selected = examType == type,
                        onClick = { examType = type },
                        label = { Text(type.name) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val exam = Exam(
                        id = "exam_${System.currentTimeMillis()}",
                        name = name,
                        subject = subject,
                        batch = batch,
                        date = date,
                        maxMarks = maxMarks.toIntOrNull() ?: 100,
                        examType = examType
                    )
                    viewModel.createExam(exam)
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
            ) {
                Text("Create Exam")
            }
        }
    }
}
