package com.ims.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.data.AppState
import com.ims.data.MockData
import com.ims.ui.theme.*
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentProfileScreen(
    navController: NavController,
    studentId: String
) {
    val student = AppState.students.find { it.id == studentId }
    val batchName = MockData.batches.find { it.id == student?.batchId }?.name ?: student?.batchId
    val examResults = AppState.examResults.filter { it.studentId == studentId }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Student Profile", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        }
    ) { paddingValues ->
        if (student == null) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Student not found", color = IMSRed, fontWeight = FontWeight.Bold)
            }
            return@Scaffold
        }
        
        val initials = student.name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IMSNavy)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, color = IMSNavy, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(student.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(student.id, color = Color.White.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val statusColor = if (student.status == "Active") Color(0xFF4CAF50) else Color.Gray
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, statusColor)
                    ) {
                        Text(
                            text = student.status,
                            color = statusColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                // Personal Info
                InfoCard(title = "Personal Information") {
                    InfoRow(icon = Icons.Default.Email, tint = Color(0xFF2196F3), label = "Email", value = student.email)
                    InfoRow(icon = Icons.Default.Phone, tint = Color(0xFF4CAF50), label = "Phone", value = student.phone)
                    InfoRow(icon = Icons.Default.Home, tint = Color(0xFFFF9800), label = "Address", value = student.address)
                    InfoRow(icon = Icons.Default.Person, tint = IMSNavy, label = "Category", value = student.category)
                    InfoRow(icon = Icons.Default.School, tint = Color(0xFF9C27B0), label = "Previous Education", value = student.previousEducation)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Guardian Info
                InfoCard(title = "Guardian Information") {
                    InfoRow(icon = Icons.Default.PersonOutline, tint = Color.Gray, label = "Guardian Name", value = student.guardianName)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Batch Info
                InfoCard(title = "Batch & Academic Info") {
                    InfoRow(icon = Icons.Default.Class, tint = IMSNavy, label = "Batch", value = batchName ?: "")
                    InfoRow(icon = Icons.Default.AccountBalance, tint = Color.Gray, label = "Institution", value = "IIIT Hyderabad")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Exam Results
                Text("Exam History", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IMSTextPrimary, modifier = Modifier.padding(bottom = 8.dp))
                if (examResults.isEmpty()) {
                    Text("No exam records found", color = IMSGray)
                } else {
                    examResults.forEach { result ->
                        val exam = AppState.exams.find { it.id == result.examId }
                        val passCutoff = (exam?.maxMarks ?: 100) * 0.4f
                        val marks = result.marksObtained
                        val isPass = marks != null && marks >= passCutoff
                        
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exam?.name ?: result.examId, fontWeight = FontWeight.Bold, color = IMSTextPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${marks ?: "--"} / ${exam?.maxMarks ?: 100}", color = IMSGray, fontSize = 14.sp)
                                }
                                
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
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IMSTextPrimary, modifier = Modifier.padding(bottom = 8.dp))
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            content()
        }
    }
}

@Composable
fun InfoRow(icon: ImageVector, tint: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(label, color = IMSGray, fontSize = 12.sp)
            Text(value, color = IMSTextPrimary, fontSize = 14.sp)
        }
    }
}
