package com.ims.ui.screens

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.data.AppState
import com.ims.data.MockData
import com.ims.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.navigation.NavController
import com.ims.utils.SmsNotifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnterMarksScreen(
    navController: NavController,
    examId: String
) {
    val context = LocalContext.current
    val exam = AppState.exams.find { it.id == examId } ?: return
    val results = AppState.examResults.filter { it.examId == examId }
    val examStatus = when {
        results.isEmpty() -> "Upcoming"
        results.all { it.marksObtained != null } -> "Completed"
        results.any { it.marksObtained != null } -> "Ongoing"
        else -> "Upcoming"
    }
    
    val marksMap = remember { mutableStateMapOf<String, String>() }
    
    LaunchedEffect(examId) {
        results.forEach { result ->
            if (result.marksObtained != null) {
                marksMap[result.studentId] = result.marksObtained.toString()
            } else {
                marksMap[result.studentId] = ""
            }
        }
    }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var pendingSmsStudentIds by remember { mutableStateOf<List<String>>(emptyList()) }
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            pendingSmsStudentIds = emptyList()
            return@rememberLauncherForActivityResult
        }
        val ids = pendingSmsStudentIds
        pendingSmsStudentIds = emptyList()
        ids.forEach { sid ->
            val student = AppState.students.find { it.id == sid } ?: return@forEach
            SmsNotifier.sendResultsPublished(context, student, exam)
        }
    }
    
    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(exam.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Enter Marks", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Button(
                    onClick = {
                        var hasError = false
                        results.forEach { result ->
                            val input = marksMap[result.studentId]
                            if (!input.isNullOrBlank()) {
                                val marks = input.toIntOrNull()
                                if (marks == null || marks < 0 || marks > exam.maxMarks) {
                                    hasError = true
                                }
                            }
                        }
                        
                        if (hasError) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Please fix errors before saving")
                            }
                        } else {
                            val updatedStudents = mutableSetOf<String>()
                            results.forEach { result ->
                                val input = marksMap[result.studentId]
                                if (!input.isNullOrBlank()) {
                                    val marks = input.toIntOrNull()
                                    if (marks != null) {
                                        AppState.saveMarks(examId, result.studentId, marks)
                                        updatedStudents.add(result.studentId)
                                    }
                                }
                            }

                            // SMS notification integration (best-effort)
                            if (updatedStudents.isNotEmpty()) {
                                if (SmsNotifier.canSendSms(context)) {
                                    updatedStudents.forEach { sid ->
                                        val student = AppState.students.find { it.id == sid } ?: return@forEach
                                        SmsNotifier.sendResultsPublished(context, student, exam)
                                    }
                                } else {
                                    pendingSmsStudentIds = updatedStudents.toList()
                                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                                }
                            }
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Marks saved successfully!")
                                delay(1000)
                                navController.popBackStack()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IMSNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save All Marks", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            // Header Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = IMSNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("${exam.subjectName} • ${exam.batchName}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Date: ${exam.date} | Max Marks: ${exam.maxMarks}", color = Color.White.copy(alpha=0.8f), fontSize = 14.sp)
                }
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when (examStatus) {
                        "Completed" -> Color(0xFFE8F5E9)
                        "Ongoing" -> Color(0xFFFFF8E1)
                        else -> Color(0xFFE3F2FD)
                    }
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Status: $examStatus",
                        color = when (examStatus) {
                            "Completed" -> IMSGreen
                            "Ongoing" -> IMSAmber
                            else -> Color(0xFF1565C0)
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when (examStatus) {
                            "Completed" -> "All marks entered"
                            "Ongoing" -> "Some marks pending"
                            else -> "No marks entered yet"
                        },
                        color = IMSGray,
                        fontSize = 12.sp
                    )
                }
            }
            
            // Student list
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results) { result ->
                    val currentValue = marksMap[result.studentId] ?: ""
                    val isError = currentValue.isNotBlank() && (currentValue.toIntOrNull() == null || currentValue.toInt() < 0 || currentValue.toInt() > exam.maxMarks)
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(result.studentName, fontWeight = FontWeight.Bold, color = IMSTextPrimary)
                                Text(result.studentId, color = Color.Gray, fontSize = 12.sp)
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                OutlinedTextField(
                                    value = currentValue,
                                    onValueChange = { marksMap[result.studentId] = it },
                                    modifier = Modifier.width(80.dp),
                                    placeholder = { Text("Marks", color = IMSGray) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    isError = isError,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = IMSTextPrimary,
                                        unfocusedTextColor = IMSTextPrimary,
                                        focusedBorderColor = IMSNavy,
                                        unfocusedBorderColor = IMSGray,
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        cursorColor = IMSNavy,
                                        errorBorderColor = Color.Red
                                    )
                                )
                                if (isError) {
                                    Text("Max: ${exam.maxMarks}", color = IMSRed, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
