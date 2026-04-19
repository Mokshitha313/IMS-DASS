package com.ims.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.data.AppState
import com.ims.data.models.Exam
import com.ims.ui.theme.*
import androidx.navigation.NavController
import com.ims.navigation.Screen
import com.ims.data.models.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExaminationsScreen(navController: NavController) {
    var sortAscending by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedTab by remember { mutableStateOf(0) }

    val filters = listOf("All", "Batch A", "Batch B", "Upcoming", "Completed")

    val exams = remember(selectedFilter, sortAscending, AppState.examResults) {
        var list = AppState.exams.filter { exam ->
            val results = AppState.examResults.filter { it.examId == exam.id }
            val isCompleted = results.isNotEmpty() && results.all { it.marksObtained != null }
            val isUpcoming = results.isEmpty() || results.any { it.marksObtained == null }

            when (selectedFilter) {
                "Batch A" -> exam.batchId == "batchA"
                "Batch B" -> exam.batchId == "batchB"
                "Upcoming" -> isUpcoming
                "Completed" -> isCompleted
                else -> true
            }
        }

        list = if (sortAscending) {
            list.sortedBy { it.date }
        } else {
            list.sortedByDescending { it.date }
        }
        list
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Examinations", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { sortAscending = !sortAscending }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Toggle Sort", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        },
        floatingActionButton = {
            if (AppState.currentUser?.role == UserRole.ADMIN ||
                AppState.currentUser?.role == UserRole.TEACHER) {
                FloatingActionButton(
                    onClick = { navController.navigate("add_exam") },
                    containerColor = IMSNavy
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Exam", tint = Color.White)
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
            // Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(16.dp),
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

            // Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = IMSNavy
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    text = { Text("Exams", color = if (selectedTab==0) IMSNavy else IMSGray) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    text = { Text("Analytics", color = if (selectedTab==1) IMSNavy else IMSGray) })
            }

            when (selectedTab) {
                0 -> {
                    // Exam Cards
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(exams) { exam ->
                            ExamCard(
                                exam = exam,
                                onEnterMarks = { navController.navigate("enter_marks/${exam.id}") },
                                onViewResults = { navController.navigate("view_results/${exam.id}") }
                            )
                        }
                    }
                }
                1 -> {
                    // Analytics Section
                    if (exams.isNotEmpty()) {
                        ExamAnalyticsSection(exams.first().id)
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No exams available for analysis", color = IMSGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExamCard(
    exam: Exam,
    onEnterMarks: () -> Unit,
    onViewResults: () -> Unit
) {
    val results = AppState.examResults.filter { it.examId == exam.id }
    val isCompleted = results.isNotEmpty() && results.all { it.marksObtained != null }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(IMSNavy))
            
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = exam.name,
                        fontWeight = FontWeight.Bold,
                        color = IMSTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (isCompleted) {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "✓ Completed",
                                color = Color(0xFF2E7D32),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${exam.subjectName} • ${exam.batchName}",
                    color = IMSTextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Date: ${exam.date} | Max Marks: ${exam.maxMarks}",
                    color = IMSGray,
                    fontSize = 12.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (AppState.currentUser?.role != UserRole.STUDENT) {
                        TextButton(onClick = onEnterMarks) {
                            Text("Enter Marks", color = IMSNavy)
                        }
                    }
                    TextButton(onClick = onViewResults) {
                        Text("View Results", color = IMSNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ExamAnalyticsSection(examId: String) {
    val results = AppState.examResults.filter { it.examId == examId
        && it.marksObtained != null }
    if (results.isEmpty()) {
        Text("No results yet to analyze.", color = IMSGray,
            modifier = Modifier.padding(16.dp))
        return
    }
    val avg = results.map { it.marksObtained!! }.average()
    val max = results.maxOf { it.marksObtained!! }
    val min = results.minOf { it.marksObtained!! }
    val maxM = results.first().maxMarks
    val passCount = results.count { it.marksObtained!! >= (maxM * 0.4).toInt() }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Report Center", fontWeight = FontWeight.Bold,
            fontSize = 16.sp, color = IMSTextPrimary)
        Spacer(Modifier.height(12.dp))

        // Stat cards row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportStatCard("Average", "%.1f".format(avg), Modifier.weight(1f))
            ReportStatCard("Highest", max.toString(), Modifier.weight(1f))
            ReportStatCard("Lowest", min.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))

        // Pass/Fail bar chart
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Pass / Fail Analysis", fontWeight = FontWeight.SemiBold,
                    color = IMSTextPrimary)
                Spacer(Modifier.height(12.dp))
                val passRatio = passCount.toFloat() / results.size
                val failRatio = 1f - passRatio
                Row(
                    modifier = Modifier.fillMaxWidth().height(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    if (passRatio > 0) {
                        Box(
                            modifier = Modifier.weight(passRatio).fillMaxHeight()
                                .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp))
                                .background(IMSGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            if (passRatio > 0.2f)
                                Text("$passCount Pass", color = Color.White,
                                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (failRatio > 0) {
                        Box(
                            modifier = Modifier.weight(failRatio).fillMaxHeight()
                                .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                                .background(IMSRed),
                            contentAlignment = Alignment.Center
                        ) {
                            if (failRatio > 0.2f)
                                Text("${results.size - passCount} Fail",
                                    color = Color.White, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Pass rate: ${"%.0f".format(passRatio * 100)}%",
                    color = IMSGray, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(12.dp))

        // GPA/CCE/CWA breakdown
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Evaluation Methods", fontWeight = FontWeight.SemiBold,
                    color = IMSTextPrimary)
                Spacer(Modifier.height(8.dp))
                val gpa = (avg / maxM) * 10.0
                val cgpa = (avg / maxM) * 4.0
                val letter = when {
                    avg >= maxM * 0.9 -> "A+"
                    avg >= maxM * 0.8 -> "A"
                    avg >= maxM * 0.7 -> "B+"
                    avg >= maxM * 0.6 -> "B"
                    avg >= maxM * 0.5 -> "C"
                    avg >= maxM * 0.4 -> "D"
                    else -> "F"
                }
                EvalRow("GPA (0-10)", "%.2f".format(gpa))
                EvalRow("CGPA (0-4)", "%.2f".format(cgpa))
                EvalRow("Letter Grade (CCE)", letter)
                EvalRow("CWA Score", "%.1f%%".format((avg / maxM) * 100))
            }
        }

        Spacer(Modifier.height(12.dp))

        // Per-student bar chart
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Student Score Distribution",
                    fontWeight = FontWeight.SemiBold, color = IMSTextPrimary)
                Spacer(Modifier.height(12.dp))
                results.forEach { result ->
                    val ratio = (result.marksObtained ?: 0).toFloat() / maxM
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 3.dp)
                    ) {
                        Text(
                            result.studentName.split(" ").firstOrNull() ?: "",
                            modifier = Modifier.width(70.dp),
                            fontSize = 12.sp,
                            color = IMSTextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(IMSLightGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(ratio)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (ratio >= 0.4f) IMSNavy else IMSRed
                                    )
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${result.marksObtained}",
                            fontSize = 12.sp,
                            color = IMSTextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReportStatCard(label: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IMSNavy)
            Text(label, fontSize = 11.sp, color = IMSGray)
        }
    }
}

@Composable
fun EvalRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = IMSTextSecondary, fontSize = 13.sp)
        Text(value, color = IMSNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}
