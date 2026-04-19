package com.ims.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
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
import com.ims.data.MockData
import com.ims.data.models.UserRole
import com.ims.ui.theme.*
import androidx.navigation.NavController
import com.ims.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailsScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var showAdvancedFilter by remember { mutableStateOf(false) }
    var filterCategory by remember { mutableStateOf("All") }
    var filterStatus by remember { mutableStateOf("All") }
    var filterBatch by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Name A-Z") }

    val filters = listOf("All", "Batch A", "Batch B", "Active", "Former")
    val currentUser = AppState.currentUser

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val displayedStudents = remember(searchQuery, filterBatch, filterCategory,
        filterStatus, sortBy) {
        var list = AppState.students.toList()
        if (searchQuery.length >= 1) {
            list = list.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.id.contains(searchQuery, ignoreCase = true)
            }
        }
        if (filterBatch != "All") list = list.filter {
            (if (filterBatch == "Batch A") "batchA" else "batchB") == it.batchId
        }
        if (filterCategory != "All") list = list.filter { it.category == filterCategory }
        if (filterStatus != "All") list = list.filter { it.status == filterStatus }
        list = when (sortBy) {
            "Name Z-A" -> list.sortedByDescending { it.name }
            "ID Asc" -> list.sortedBy { it.id }
            "ID Desc" -> list.sortedByDescending { it.id }
            else -> list.sortedBy { it.name }
        }
        list
    }

    val groupedStudents = displayedStudents.groupBy { it.batchId }
    val batchNames = MockData.batches.associateBy({ it.id }, { it.name })

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Student Details", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { showAdvancedFilter = !showAdvancedFilter }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter",
                            tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        },
        floatingActionButton = {
            if (currentUser?.role == UserRole.ADMIN) {
                FloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Full admission form coming soon!")
                        }
                    },
                    containerColor = IMSNavy,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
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
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by name or ID...", color = IMSGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = IMSGray) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = IMSTextPrimary,
                    unfocusedTextColor = IMSTextPrimary,
                    focusedBorderColor = IMSNavy,
                    unfocusedBorderColor = IMSGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = IMSNavy
                ),
                singleLine = true
            )

            // Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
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

            // Advanced Filter Panel
            AnimatedVisibility(visible = showAdvancedFilter) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Advanced Filters", fontWeight = FontWeight.Bold,
                            color = IMSNavy, fontSize = 14.sp)
                        Spacer(Modifier.height(10.dp))

                        Text("Category", fontSize = 12.sp, color = IMSGray)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            listOf("All","General","OBC","SC","ST").forEach { cat ->
                                FilterChip(
                                    selected = filterCategory == cat,
                                    onClick = { filterCategory = cat },
                                    label = { Text(cat, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = IMSNavy,
                                        selectedLabelColor = Color.White,
                                        labelColor = IMSTextPrimary
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("Sort By", fontSize = 12.sp, color = IMSGray)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            listOf("Name A-Z","Name Z-A","ID Asc","ID Desc").forEach { sort ->
                                FilterChip(
                                    selected = sortBy == sort,
                                    onClick = { sortBy = sort },
                                    label = { Text(sort, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = IMSNavy,
                                        selectedLabelColor = Color.White,
                                        labelColor = IMSTextPrimary
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = {
                            filterCategory = "All"; filterStatus = "All"
                            filterBatch = "All"; sortBy = "Name A-Z"
                        }) {
                            Text("Clear All Filters", color = IMSRed)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Student List
            if (displayedStudents.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(48.dp), tint = IMSGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No students found", color = IMSGray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    groupedStudents.forEach { (batchId, students) ->
                        val batchName = batchNames[batchId] ?: batchId
                        item {
                            Surface(
                                color = Color(0xFFE8EAF6),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Text(
                                    text = batchName,
                                    color = IMSNavy,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                        items(students) { student ->
                            val batchForStudent = batchNames[student.batchId] ?: student.batchId
                            StudentCard(student, batchForStudent) {
                                navController.navigate("student_profile/${student.id}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentCard(student: com.ims.data.models.Student, batchName: String, onClick: () -> Unit) {
    val initials = student.name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase()

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(IMSNavy),
                contentAlignment = Alignment.Center
            ) {
                Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IMSTextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("${student.id} • $batchName • ${student.category}", color = IMSGray, fontSize = 12.sp)
            }
        }
    }
}
