package com.ims.ui.examination

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.data.model.Student
import com.ims.ui.theme.ErrorColor
import com.ims.ui.theme.PrimaryColor
import com.ims.ui.theme.SuccessColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    examId: String,
    viewModel: ExamViewModel,
    onNavigateBack: () -> Unit
) {
    val exam by viewModel.getExamById(examId).collectAsState(initial = null)
    val results by viewModel.getResultsForExam(examId).collectAsState(initial = emptyList())
    val students by viewModel.getStudentsForBatch(exam?.batch ?: "").collectAsState(initial = emptyList())

    val sortedResults = results.sortedByDescending { it.marksObtained }
    val maxMarks = exam?.maxMarks ?: 100
    
    val average = if (results.isNotEmpty()) results.map { it.marksObtained }.average() else 0.0
    val passCount = results.count { calculateGrade(it.marksObtained, maxMarks) != "F" }
    val failCount = results.size - passCount
    val highest = results.maxOfOrNull { it.marksObtained } ?: 0f
    val lowest = results.minOfOrNull { it.marksObtained } ?: 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Results — ${exam?.name.orEmpty()}", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            // Stats Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Class Average", color = Color.White.copy(alpha = 0.8f))
                            Text(String.format("%.1f", average), color = Color.White, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Pass: $passCount", color = SuccessColor, fontWeight = FontWeight.Bold)
                            Text("Fail: $failCount", color = ErrorColor, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Highest: $highest", color = Color.White)
                        Text("Lowest: $lowest", color = Color.White)
                    }
                }
            }

            // Results List
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(sortedResults) { index, result ->
                    val student = students.find { it.id == result.studentId }
                    val isPass = result.grade != "F"
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${index + 1}",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.width(32.dp)
                        )
                        
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isPass) SuccessColor.copy(alpha = 0.2f) else ErrorColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = student?.name?.take(2)?.uppercase() ?: "?",
                                color = if (isPass) SuccessColor else ErrorColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = student?.name ?: "Unknown", fontWeight = FontWeight.SemiBold)
                            Text(text = student?.id ?: "", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        
                        Surface(
                            color = if (isPass) SuccessColor.copy(alpha = 0.1f) else ErrorColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "${result.marksObtained} / $maxMarks",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = if (isPass) SuccessColor else ErrorColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Surface(
                            color = PrimaryColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = result.grade,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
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
