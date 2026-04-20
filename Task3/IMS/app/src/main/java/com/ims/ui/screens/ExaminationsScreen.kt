package com.ims.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.ims.data.AppState
import com.ims.data.MockData
import com.ims.data.models.ChartData
import com.ims.data.models.ExamResult
import com.ims.data.models.Report
import com.ims.data.models.UserRole
import com.ims.ui.theme.*
import com.ims.utils.ReportCsv
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

fun parseExamDate(dateStr: String): Date? {
    return try {
        val formats = listOf(
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)
        )
        formats.firstNotNullOfOrNull { fmt ->
            try { fmt.parse(dateStr.trim()) } catch (e: Exception) { null }
        }
    } catch (e: Exception) { null }
}

fun getExamStatusByDate(dateStr: String): String {
    val examDate = parseExamDate(dateStr) ?: return "Upcoming"
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time
    val examDay = Calendar.getInstance().apply {
        time = examDate
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time
    return when {
        examDay.after(today) -> "Upcoming"
        examDay == today -> "Ongoing"
        else -> "Completed"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExaminationsScreen(navController: NavController) {
    val user = AppState.currentUser
    val context = LocalContext.current

    // Filter state
    var showFilterDialog by remember { mutableStateOf(false) }
    var selectedBatchFilter by remember { mutableStateOf("All") }
    var selectedTypeFilter by remember { mutableStateOf("All") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var selectedTab by remember { mutableStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var pendingExportCsv by remember { mutableStateOf<String?>(null) }
    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val csv = pendingExportCsv
        if (uri == null || csv.isNullOrBlank()) {
            pendingExportCsv = null
            return@rememberLauncherForActivityResult
        }
        try {
            val resolver = context.contentResolver
            resolver.openOutputStream(uri, "w")?.use { out ->
                out.write(csv.toByteArray(Charsets.UTF_8))
            }
            scope.launch { snackbarHostState.showSnackbar("Saved CSV to Files") }
        } catch (e: Exception) {
            scope.launch { snackbarHostState.showSnackbar("Failed to save CSV: ${e.message}") }
        } finally {
            pendingExportCsv = null
        }
    }

    // Compute filtered exams
    val filteredExams = remember(
        selectedBatchFilter, selectedTypeFilter, selectedStatusFilter,
        AppState.examResults.size  // recompute when results change
    ) {
        AppState.exams.filter { exam ->
            val batchMatch = selectedBatchFilter == "All" ||
                exam.batchId == selectedBatchFilter
            val typeMatch = selectedTypeFilter == "All" ||
                exam.type == selectedTypeFilter
    
            val examStatus = getExamStatusByDate(exam.date)
            val statusMatch = selectedStatusFilter == "All" ||
                selectedStatusFilter == examStatus
    
            batchMatch && typeMatch && statusMatch
        }
    }

    // Active filters count for badge
    val activeFiltersCount = listOf(
        selectedBatchFilter != "All",
        selectedTypeFilter != "All",
        selectedStatusFilter != "All"
    ).count { it }

    // Filter Dialog
    if (showFilterDialog) {
        Dialog(onDismissRequest = { showFilterDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter Exams", fontWeight = FontWeight.Bold,
                            fontSize = 18.sp, color = IMSNavy)
                        TextButton(onClick = {
                            selectedBatchFilter = "All"
                            selectedTypeFilter = "All"
                            selectedStatusFilter = "All"
                        }) {
                            Text("Reset", color = IMSRed)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Batch", fontWeight = FontWeight.SemiBold,
                        color = IMSTextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    // Batch grid — 4 per row
                    val batchOptions = listOf("All") + MockData.batches.map { it.id }
                    batchOptions.chunked(4).forEach { rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowItems.forEach { batch ->
                                FilterChip(
                                    selected = selectedBatchFilter == batch,
                                    onClick = { selectedBatchFilter = batch },
                                    label = { Text(batch, fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = IMSNavy,
                                        selectedLabelColor = Color.White,
                                        labelColor = IMSTextPrimary
                                    )
                                )
                            }
                            // fill empty cells in last row
                            repeat(4 - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Exam Type", fontWeight = FontWeight.SemiBold,
                        color = IMSTextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    val types = listOf("All") + MockData.examTypes
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        types.forEach { type ->
                            FilterChip(
                                selected = selectedTypeFilter == type,
                                onClick = { selectedTypeFilter = type },
                                label = { Text(type, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = IMSNavy,
                                    selectedLabelColor = Color.White,
                                    labelColor = IMSTextPrimary
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Status", fontWeight = FontWeight.SemiBold,
                        color = IMSTextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("All", "Upcoming").forEach { s ->
                                FilterChip(
                                    selected = selectedStatusFilter == s,
                                    onClick = { selectedStatusFilter = s },
                                    label = { Text(s, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = IMSNavy,
                                        selectedLabelColor = Color.White,
                                        labelColor = IMSTextPrimary
                                    )
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Ongoing", "Completed").forEach { s ->
                                FilterChip(
                                    selected = selectedStatusFilter == s,
                                    onClick = { selectedStatusFilter = s },
                                    label = { Text(s, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = IMSNavy,
                                        selectedLabelColor = Color.White,
                                        labelColor = IMSTextPrimary
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { showFilterDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
                    ) {
                        Text("Apply Filters", color = Color.White,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = IMSBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text("Examinations", color = Color.White,
                        fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    // Filter button with badge
                    BadgedBox(
                        badge = {
                            if (activeFiltersCount > 0) {
                                Badge(containerColor = Color.Red) {
                                    Text("$activeFiltersCount",
                                        color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    ) {
                        IconButton(onClick = { showFilterDialog = true }) {
                            Icon(Icons.Default.FilterList,
                                contentDescription = "Filter", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        },
        floatingActionButton = {
            if (user?.role == UserRole.ADMIN || user?.role == UserRole.TEACHER) {
                FloatingActionButton(
                    onClick = { navController.navigate("add_exam") },
                    containerColor = IMSNavy
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Exam",
                        tint = Color.White)
                }
            }
        }
    ) { paddingValues ->

        // IMPORTANT: Use LazyColumn for the whole screen so analytics scrolls too
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Active filter chips display row
            if (activeFiltersCount > 0) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filters:", fontSize = 12.sp, color = IMSGray)
                        if (selectedBatchFilter != "All") {
                            ActiveFilterChip(selectedBatchFilter) {
                                selectedBatchFilter = "All"
                            }
                        }
                        if (selectedTypeFilter != "All") {
                            ActiveFilterChip(selectedTypeFilter) {
                                selectedTypeFilter = "All"
                            }
                        }
                        if (selectedStatusFilter != "All") {
                            ActiveFilterChip(selectedStatusFilter) {
                                selectedStatusFilter = "All"
                            }
                        }
                    }
                }
            }

            // Tabs
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = IMSNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val showAnalyticsTab = user?.role != UserRole.STUDENT
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "Exams",
                                color = if (selectedTab == 0) IMSNavy else IMSGray,
                                fontWeight = if (selectedTab == 0)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                    if (showAnalyticsTab) {
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Text(
                                    "Analytics",
                                    color = if (selectedTab == 1) IMSNavy else IMSGray,
                                    fontWeight = if (selectedTab == 1)
                                        FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    } else {
                        if (selectedTab != 0) selectedTab = 0
                    }
                }
            }

            if (selectedTab == 0) {
                // EXAMS TAB
                if (filteredExams.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = IMSGray,
                                modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No exams found",
                                color = IMSGray, fontSize = 16.sp)
                            Text("Try changing your filters",
                                color = IMSGray, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(filteredExams) { exam ->
                        val status = getExamStatusByDate(exam.date)
                        val statusColor = when (status) {
                            "Completed" -> IMSGreen
                            "Ongoing" -> IMSAmber
                            else -> Color(0xFF1565C0)
                        }
                        val statusBg = when (status) {
                            "Completed" -> Color(0xFFE8F5E9)
                            "Ongoing" -> Color(0xFFFFF8E1)
                            else -> Color(0xFFE3F2FD)
                        }
                    
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                // Left colored border by type
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .height(130.dp)
                                        .background(
                                            when (exam.type) {
                                                "Mid Semester" -> IMSNavy
                                                "End Semester" -> Color(0xFFC62828)
                                                "Quiz 1" -> Color(0xFF2E7D32)
                                                "Quiz 2" -> Color(0xFFF57F17)
                                                else -> IMSNavy
                                            },
                                            RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(12.dp)
                                ) {
                                    // Title row with type badge and status badge
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            exam.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = IMSTextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        // Status badge
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = statusBg
                                        ) {
                                            Text(
                                                status,
                                                modifier = Modifier.padding(
                                                    horizontal = 8.dp, vertical = 3.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = statusColor
                                            )
                                        }
                                    }
                    
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "${exam.subjectName} • ${exam.batchName}",
                                        color = IMSTextSecondary,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        "Date: ${exam.date} | Max: ${exam.maxMarks} marks",
                                        color = IMSGray,
                                        fontSize = 12.sp
                                    )
                                    // Show time slot if available
                                    if (exam.startTime.isNotEmpty() && exam.endTime.isNotEmpty()) {
                                        Text(
                                            "🕐 ${exam.startTime} – ${exam.endTime}",
                                            color = IMSGray,
                                            fontSize = 12.sp
                                        )
                                    }
                    
                                    // Exam type and applicable group badges
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = when (exam.type) {
                                                "Mid Semester" -> Color(0xFFE8EAF6)
                                                "End Semester" -> Color(0xFFFFEBEE)
                                                "Quiz 1" -> Color(0xFFE8F5E9)
                                                "Quiz 2" -> Color(0xFFFFF8E1)
                                                else -> IMSLightGray
                                            }
                                        ) {
                                            Text(
                                                exam.type,
                                                modifier = Modifier.padding(
                                                    horizontal = 8.dp, vertical = 3.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = when (exam.type) {
                                                    "Mid Semester" -> IMSNavy
                                                    "End Semester" -> IMSRed
                                                    "Quiz 1" -> IMSGreen
                                                    "Quiz 2" -> IMSAmber
                                                    else -> IMSGray
                                                }
                                            )
                                        }

                                        if (exam.applicableGroup != "All Students") {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFE3F2FD)
                                            ) {
                                                Text(
                                                    exam.applicableGroup,
                                                    modifier = Modifier.padding(
                                                        horizontal = 8.dp, vertical = 3.dp),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF1565C0)
                                                )
                                            }
                                        }
                                    }
                    
                                    Spacer(Modifier.height(6.dp))
                    
                                    // Action buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        val currentUser = AppState.currentUser
                                        if (currentUser?.role == UserRole.STUDENT) {
                                            if (status == "Completed") {
                                                TextButton(
                                                    onClick = {
                                                        navController.navigate("exam_questions/${exam.id}")
                                                    }
                                                ) {
                                                    Text(
                                                        "Questions",
                                                        color = Color(0xFF6A1B9A),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        } else if (currentUser?.role == UserRole.TEACHER) {
                                            TextButton(
                                                onClick = {
                                                    navController.navigate("exam_questions/${exam.id}")
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.Quiz,
                                                    contentDescription = null,
                                                    tint = Color(0xFF6A1B9A),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    "Questions",
                                                    color = Color(0xFF6A1B9A),
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 13.sp
                                                )
                                            }
                                            if (status == "Completed") {
                                                TextButton(
                                                    onClick = {
                                                        navController.navigate("enter_marks/${exam.id}")
                                                    }
                                                ) {
                                                    Text(
                                                        if (AppState.examResults.filter {
                                                            it.examId == exam.id
                                                        }.all { it.marksObtained != null } &&
                                                        AppState.examResults.any { it.examId == exam.id })
                                                            "Edit Marks" else "Enter Marks",
                                                        color = IMSNavy,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            } else {
                                                TextButton(onClick = {}, enabled = false) {
                                                    Text("Enter Marks", color = IMSGray)
                                                }
                                            }
                                            TextButton(
                                                onClick = { navController.navigate("view_results/${exam.id}") }
                                            ) {
                                                Text(
                                                    "View Results",
                                                    color = IMSNavy,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        } else {
                                            // Admin: view-only
                                            TextButton(
                                                onClick = {
                                                    navController.navigate("exam_questions/${exam.id}")
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.Quiz,
                                                    contentDescription = null,
                                                    tint = Color(0xFF6A1B9A),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    "Questions",
                                                    color = Color(0xFF6A1B9A),
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 13.sp
                                                )
                                            }
                                            TextButton(
                                                onClick = { navController.navigate("view_results/${exam.id}") }
                                            ) {
                                                Text(
                                                    "View Results",
                                                    color = IMSNavy,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                    
                                    // Info text below disabled button for upcoming/ongoing exams
                                    if (status != "Completed" &&
                                        AppState.currentUser?.role != UserRole.STUDENT) {
                                        Text(
                                            when (status) {
                                                "Upcoming" -> "📅 Exam not yet conducted"
                                                "Ongoing"  -> "🔄 Exam is today"
                                                else -> ""
                                            },
                                            fontSize = 10.sp,
                                            color = IMSGray,
                                            modifier = Modifier.padding(end = 8.dp, bottom = 4.dp)
                                                .align(Alignment.End)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // ANALYTICS TAB — all items in LazyColumn so scroll works
                item {
                    ExamAnalyticsSummary(
                        onExportCsv = { exam, results ->
                            val scoredResults = results.filter { it.marksObtained != null }
                            if (scoredResults.isEmpty()) {
                                scope.launch { snackbarHostState.showSnackbar("No scored results to export") }
                                return@ExamAnalyticsSummary
                            }
                            pendingExportCsv = ReportCsv.examResultsCsv(exam, scoredResults)
                            val safeName = exam.name
                                .replace(Regex("[^a-zA-Z0-9 _-]"), "")
                                .trim()
                                .replace(" ", "_")
                                .ifBlank { "exam_report" }
                            createCsvLauncher.launch("${safeName}_${exam.id}.csv")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveFilterChip(label: String, onRemove: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = IMSNavy
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color.White, fontSize = 12.sp)
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Default.Close,
                contentDescription = "Remove filter",
                tint = Color.White,
                modifier = Modifier
                    .size(14.dp)
                    .clickable { onRemove() }
            )
        }
    }
}

@Composable
fun ExamAnalyticsSummary(
    onExportCsv: (com.ims.data.models.Exam, List<ExamResult>) -> Unit
) {
    // Aggregate analytics across all exams with results
    val allResults = AppState.examResults.filter { it.marksObtained != null }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        if (allResults.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.BarChart, contentDescription = null,
                        tint = IMSGray, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No marks entered yet",
                        color = IMSGray, fontSize = 15.sp)
                    Text("Enter marks to see analytics",
                        color = IMSGray, fontSize = 12.sp)
                }
            }
            return
        }

        Text("Analytics", fontWeight = FontWeight.Bold,
            fontSize = 18.sp, color = IMSTextPrimary)
        Spacer(Modifier.height(4.dp))
        Text("Across all exams with results",
            fontSize = 12.sp, color = IMSGray)
        Spacer(Modifier.height(16.dp))

        // Per-exam analytics
        AppState.exams.forEach { exam ->
            val results = AppState.examResults.filter {
                it.examId == exam.id && it.marksObtained != null
            }
            if (results.isEmpty()) return@forEach

            val avg = results.map { it.marksObtained!! }.average()
            val maxScore = results.maxOf { it.marksObtained!! }
            val minScore = results.minOf { it.marksObtained!! }
            val maxM = exam.maxMarks
            val passCount = results.count {
                it.marksObtained!! >= (maxM * 0.4).toInt()
            }
            val passRatio = passCount.toFloat() / results.size
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exam.name, fontWeight = FontWeight.Bold,
                                fontSize = 14.sp, color = IMSTextPrimary)
                            Text("${exam.batchName} • ${results.size} students",
                                fontSize = 12.sp, color = IMSGray)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFE8EAF6)
                        ) {
                            Text(exam.type,
                                modifier = Modifier.padding(
                                    horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                color = IMSNavy,
                                fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = IMSLightGray)
                    Spacer(Modifier.height(12.dp))

                    // Stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBox("Avg", "%.1f".format(avg), Modifier.weight(1f))
                        StatBox("High", maxScore.toString(), Modifier.weight(1f))
                        StatBox("Low", minScore.toString(), Modifier.weight(1f))
                        StatBox("Pass", "$passCount/${results.size}",
                            Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(12.dp))

                    // Pass/Fail bar
                    Text("Pass / Fail", fontSize = 12.sp,
                        color = IMSGray, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(20.dp),
                    ) {
                        if (passRatio > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(passRatio)
                                    .fillMaxHeight()
                                    .clip(if (passRatio == 1f)
                                        RoundedCornerShape(6.dp)
                                    else RoundedCornerShape(topStart = 6.dp,
                                        bottomStart = 6.dp))
                                    .background(IMSGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$passCount P", color = Color.White,
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        val failCount = results.size - passCount
                        val failRatio = 1f - passRatio
                        if (failRatio > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(failRatio)
                                    .fillMaxHeight()
                                    .clip(if (failRatio == 1f)
                                        RoundedCornerShape(6.dp)
                                    else RoundedCornerShape(topEnd = 6.dp,
                                        bottomEnd = 6.dp))
                                    .background(IMSRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$failCount F", color = Color.White,
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Pass rate: ${"%.0f".format(passRatio * 100)}%",
                        color = IMSGray, fontSize = 11.sp)

                    Spacer(Modifier.height(12.dp))

                    // Evaluation Methods
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { onExportCsv(exam, results) }
                        ) {
                            Icon(
                                Icons.Default.FileDownload,
                                contentDescription = null,
                                tint = IMSNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Export CSV", color = IMSNavy, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Per-student bars
                    Text("Score Distribution", fontSize = 12.sp,
                        color = IMSGray, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    results.forEach { result ->
                        val ratio = (result.marksObtained ?: 0).toFloat() / maxM
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Text(
                                result.studentName.split(" ")
                                    .firstOrNull() ?: "",
                                modifier = Modifier.width(65.dp),
                                fontSize = 12.sp,
                                color = IMSTextPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(16.dp)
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
                                "${result.marksObtained}/${maxM}",
                                fontSize = 11.sp,
                                color = IMSTextPrimary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.width(45.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatBox(label: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = IMSNavy)
            Text(label, fontSize = 10.sp, color = IMSGray)
        }
    }
}

@Composable
fun EvalMiniCard(label: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4FF)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(6.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = IMSNavy)
            Text(label, fontSize = 10.sp, color = IMSGray)
        }
    }
}

object ReportCenter {
    fun generateReport(examResults: List<ExamResult>): Report {
        return Report(
            reportId = "R-${System.currentTimeMillis()}",
            type = "Exam Report",
            generatedAt = Date()
        )
    }

    fun getChartData(examResults: List<ExamResult>): ChartData {
        val grades = listOf("A+", "A", "B+", "B", "C", "D", "F")
        val values = grades.map { grade ->
            examResults.count { result ->
                val marks = result.marksObtained ?: return@count false
                val percent = marks.toFloat() / result.maxMarks
                when (grade) {
                    "A+" -> percent >= 0.9f
                    "A" -> percent >= 0.8f && percent < 0.9f
                    "B+" -> percent >= 0.7f && percent < 0.8f
                    "B" -> percent >= 0.6f && percent < 0.7f
                    "C" -> percent >= 0.5f && percent < 0.6f
                    "D" -> percent >= 0.4f && percent < 0.5f
                    else -> percent < 0.4f
                }
            }.toFloat()
        }
        return ChartData(labels = grades, values = values, chartType = "Grade Distribution")
    }

    fun getTopPerformers(examResults: List<ExamResult>): List<ExamResult> {
        return examResults
            .filter { it.marksObtained != null }
            .sortedByDescending { it.marksObtained ?: 0 }
            .take(3)
    }
}
