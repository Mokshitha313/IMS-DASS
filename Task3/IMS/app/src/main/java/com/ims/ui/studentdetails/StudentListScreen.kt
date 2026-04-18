package com.ims.ui.studentdetails

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.data.model.Student
import com.ims.data.model.UserRole
import com.ims.ui.components.SearchBar
import com.ims.ui.components.StudentCard
import com.ims.ui.theme.PrimaryColor
import com.ims.util.RoleManager

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun StudentListScreen(
    viewModel: StudentViewModel,
    onNavigateBack: () -> Unit,
    onStudentClick: (String) -> Unit,
    onAddStudent: () -> Unit
) {
    val role by RoleManager.currentRole.collectAsState()
    val allStudents by viewModel.allStudents.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filters = listOf("All", "Batch A", "Batch B", "Active", "Former")

    val filteredStudents = remember(allStudents, searchQuery, selectedFilter) {
        allStudents.filter { student ->
            val matchesSearch = student.name.contains(searchQuery, ignoreCase = true) || 
                                student.id.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                "Batch A" -> student.batch == "Batch A"
                "Batch B" -> student.batch == "Batch B"
                "Active" -> student.isActive
                "Former" -> !student.isActive
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    val groupedStudents = filteredStudents.groupBy { it.batch }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Details", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        },
        floatingActionButton = {
            if (role == UserRole.ADMIN) {
                FloatingActionButton(onClick = onAddStudent, containerColor = PrimaryColor) {
                    Icon(Icons.Default.Add, contentDescription = "Add Student", tint = Color.White)
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search by name or ID..."
            )

            LazyRow(
                modifier = Modifier.padding(vertical = 4.dp),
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

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                groupedStudents.forEach { (batch, students) ->
                    stickyHeader {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = batch,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                fontWeight = FontWeight.Bold,
                                color = PrimaryColor
                            )
                        }
                    }
                    items(students) { student ->
                        StudentCard(
                            student = student,
                            onClick = { onStudentClick(student.id) }
                        )
                    }
                }
            }
        }
    }
}
