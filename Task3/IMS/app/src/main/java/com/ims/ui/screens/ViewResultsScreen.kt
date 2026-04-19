package com.ims.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.data.AppState
import com.ims.data.MockData
import com.ims.ui.theme.*
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewResultsScreen(
    navController: NavController,
    examId: String
) {
    val exam = AppState.exams.find { it.id == examId } ?: return
    val allResults = AppState.examResults.filter { it.examId == examId }
    
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Passed", "Failed")
    
    val totalStudents = allResults.size
    val appeared = allResults.count { it.marksObtained != null }
    val totalScore = allResults.sumOf { it.marksObtained ?: 0 }
    val avgScore = if (appeared > 0) totalScore / appeared else 0
    val isAllEntered = appeared == totalStudents && totalStudents > 0
    
    val passCutoff = exam.maxMarks * 0.4f
    val passed = allResults.count { it.marksObtained != null && it.marksObtained!! >= passCutoff }
    val passRate = if (appeared > 0) (passed * 100) / appeared else 0
    
    val filteredResults = remember(selectedFilter, allResults) {
        allResults.filter { result ->
            val marks = result.marksObtained
            when (selectedFilter) {
                "Passed" -> marks != null && marks >= passCutoff
                "Failed" -> marks != null && marks < passCutoff
                else -> true
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Results - ${exam.name}", color = Color.White, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = IMSNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Students", color = Color.White.copy(alpha=0.8f), fontSize = 12.sp)
                            Text("$totalStudents", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Appeared", color = Color.White.copy(alpha=0.8f), fontSize = 12.sp)
                            Text("$appeared", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        if (isAllEntered) {
                            Column {
                                Text("Avg Score", color = Color.White.copy(alpha=0.8f), fontSize = 12.sp)
                                Text("$avgScore", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Pass Rate: $passRate%", color = Color.White, fontSize = 14.sp)
                }
            }
            
            // Filter Tabs
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IMSNavy,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = IMSNavy
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = IMSNavy,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }
            
            // Results list
            if (appeared == 0 && allResults.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No marks entered yet.\nTap 'Enter Marks' to begin.", textAlign = TextAlign.Center, color = IMSGray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredResults) { result ->
                        val marks = result.marksObtained
                        val isPass = marks != null && marks >= passCutoff
                        val initials = result.studentName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("")
                        
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Avatar
                                    Box(
                                        modifier = Modifier.size(40.dp).clip(CircleShape).background(IMSNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(result.studentName, fontWeight = FontWeight.Bold, color = IMSTextPrimary)
                                        Text(result.studentId, color = IMSGray, fontSize = 12.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${marks ?: "--"} / ${exam.maxMarks}",
                                            fontWeight = FontWeight.Bold,
                                            color = IMSTextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        val chipColor = if (marks == null) Color.Gray else if (isPass) Color(0xFF4CAF50) else Color.Red
                                        val chipText = if (marks == null) "PENDING" else if (isPass) "PASS" else "FAIL"
                                        Surface(
                                            color = chipColor.copy(alpha=0.1f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = chipText,
                                                color = chipColor,
                                                fontSize = 10.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                val ratio = if (marks != null) (marks.toFloat() / exam.maxMarks).coerceIn(0f, 1f) else 0f
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = IMSNavy,
                                    trackColor = IMSCardBorder,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
