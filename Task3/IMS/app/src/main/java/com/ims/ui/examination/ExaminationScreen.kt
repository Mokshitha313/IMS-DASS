package com.ims.ui.examination

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.data.model.UserRole
import com.ims.ui.components.ExamCard
import com.ims.ui.theme.PrimaryColor
import com.ims.util.RoleManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExaminationScreen(
    viewModel: ExamViewModel,
    onNavigateBack: () -> Unit,
    onCreateExam: () -> Unit,
    onViewResults: (String) -> Unit,
    onEnterMarks: (String) -> Unit
) {
    val role by RoleManager.currentRole.collectAsState()
    val allExams by viewModel.allExams.collectAsState(initial = emptyList())
    var selectedFilter by remember { mutableStateOf("All") }

    val filters = listOf("All", "Batch A", "Batch B", "Upcoming", "Completed")

    val filteredExams = remember(allExams, selectedFilter) {
        when (selectedFilter) {
            "Batch A" -> allExams.filter { it.batch == "Batch A" }
            "Batch B" -> allExams.filter { it.batch == "Batch B" }
            "Upcoming" -> allExams.filter { it.date.contains("Upcoming") }
            "Completed" -> allExams.filter { !it.date.contains("Upcoming") }
            else -> allExams
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Examinations", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        },
        floatingActionButton = {
            if (role == UserRole.ADMIN) {
                FloatingActionButton(onClick = onCreateExam, containerColor = PrimaryColor) {
                    Icon(Icons.Default.Add, contentDescription = "Create Exam", tint = Color.White)
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // Filters
            LazyRow(
                modifier = Modifier.padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    FilterChip(
                        selected = filter == selectedFilter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryColor.copy(alpha = 0.2f),
                            selectedLabelColor = PrimaryColor
                        )
                    )
                }
            }

            // List
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredExams) { exam ->
                    ExamCard(exam = exam, onClick = { /* Action */ })
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (role == UserRole.ADMIN || role == UserRole.TEACHER) {
                            TextButton(onClick = { onEnterMarks(exam.id) }) {
                                Text("Enter Marks")
                            }
                        }
                        TextButton(onClick = { onViewResults(exam.id) }) {
                            Text("View Results", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
