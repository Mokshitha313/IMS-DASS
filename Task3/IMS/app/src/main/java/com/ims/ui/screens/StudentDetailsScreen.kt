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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.ui.window.Dialog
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
    
    var showFilterDialog by remember { mutableStateOf(false) }
    var selectedBatchFilter by remember { mutableStateOf("All") }
    var filterStatus by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Name A-Z") }

    val currentUser = AppState.currentUser
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val displayedStudents = remember(
        searchQuery, selectedBatchFilter, filterStatus, sortBy
    ) {
        var list = AppState.students.toList()
        if (searchQuery.length >= 1) {
            list = list.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.id.contains(searchQuery, ignoreCase = true) ||
                it.email.contains(searchQuery, ignoreCase = true)
            }
        }
        if (selectedBatchFilter != "All") {
            list = list.filter { it.batchId == selectedBatchFilter }
        }
        if (filterStatus != "All") {
            list = list.filter { it.status == filterStatus }
        }
        list = when (sortBy) {
            "Name Z-A" -> list.sortedByDescending { it.name }
            "ID Asc" -> list.sortedBy { it.id }
            "ID Desc" -> list.sortedByDescending { it.id }
            else -> list.sortedBy { it.name }
        }
        list
    }

    val groupedStudents = displayedStudents.groupBy { it.batchId }

    if (showFilterDialog) {
        Dialog(onDismissRequest = { showFilterDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter Students",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp, color = IMSNavy)
                        TextButton(onClick = {
                            selectedBatchFilter = "All"
                            filterStatus = "All"
                            sortBy = "Name A-Z"
                        }) { Text("Reset", color = IMSRed) }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Batch", fontWeight = FontWeight.SemiBold,
                        color = IMSTextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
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
                            repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                        Spacer(Modifier.height(4.dp))
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Status", fontWeight = FontWeight.SemiBold,
                        color = IMSTextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("All", "Active").forEach { s ->
                                FilterChip(
                                    selected = filterStatus == s,
                                    onClick = { filterStatus = s },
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
                            listOf("Former").forEach { s ->
                                FilterChip(
                                    selected = filterStatus == s,
                                    onClick = { filterStatus = s },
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

                    Spacer(Modifier.height(12.dp))
                    Text("Sort By", fontWeight = FontWeight.SemiBold,
                        color = IMSTextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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

    val activeFilters = listOf(
        selectedBatchFilter != "All",
        filterStatus != "All",
        sortBy != "Name A-Z"
    ).count { it }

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
                    BadgedBox(
                        badge = {
                            if (activeFilters > 0) {
                                Badge(containerColor = Color.Red) {
                                    Text("$activeFilters", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    ) {
                        IconButton(onClick = { showFilterDialog = true }) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filter",
                                tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        },
        floatingActionButton = {
            if (AppState.currentUser?.role == UserRole.ADMIN) {
                FloatingActionButton(
                    onClick = { navController.navigate("add_student") },
                    containerColor = IMSNavy
                ) {
                    Icon(
                        Icons.Default.PersonAdd,
                        contentDescription = "Add Student",
                        tint = Color.White
                    )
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

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val active = AppState.students.count { it.status == "Active" }
                    val former = AppState.students.count { it.status == "Former" }
                    StudentStatItem("Total", AppState.students.size.toString())
                    VerticalDivider(modifier = Modifier.height(32.dp), color = IMSLightGray)
                    StudentStatItem("Active", active.toString(), IMSGreen)
                    VerticalDivider(modifier = Modifier.height(32.dp), color = IMSLightGray)
                    StudentStatItem("Former", former.toString(), IMSAmber)
                    VerticalDivider(modifier = Modifier.height(32.dp), color = IMSLightGray)
                    StudentStatItem("Batches", MockData.batches.size.toString(), IMSNavy)
                }
            }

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
                    groupedStudents.forEach { (batchId, batchStudents) ->
                        item {
                            // Batch section header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFE8EAF6))
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(IMSNavy),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(batchId.take(2), color = Color.White,
                                        fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Text("$batchId", fontWeight = FontWeight.Bold,
                                    color = IMSNavy, fontSize = 15.sp)
                                Spacer(Modifier.weight(1f))
                                Text("${batchStudents.size} students",
                                    color = IMSGray, fontSize = 12.sp)
                            }
                        }
                        items(batchStudents) { student ->
                            StudentCard(student) {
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
fun StudentCard(student: com.ims.data.models.Student, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar with initials
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(IMSNavy),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    student.name.split(" ")
                        .mapNotNull { it.firstOrNull()?.toString() }
                        .take(2).joinToString(""),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(student.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = IMSTextPrimary)
                Text("${student.id} • ${student.batchId}",
                    color = IMSGray, fontSize = 12.sp)
                Text(student.email,
                    color = IMSGray, fontSize = 11.sp)
            }
            // Status badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (student.status == "Active")
                    Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
            ) {
                Text(
                    student.status,
                    modifier = Modifier.padding(
                        horizontal = 8.dp, vertical = 3.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (student.status == "Active")
                        IMSGreen else IMSAmber
                )
            }
            Spacer(Modifier.height(4.dp))
            val feeStatusColor = when (student.feeStatus) {
                com.ims.data.models.FeeStatus.PAID -> Color(0xFF4CAF50)
                com.ims.data.models.FeeStatus.PENDING -> Color(0xFFF44336)
                com.ims.data.models.FeeStatus.PARTIAL -> Color(0xFFFF9800)
                com.ims.data.models.FeeStatus.WAIVED -> Color(0xFF2196F3)
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = feeStatusColor.copy(alpha = 0.15f)
            ) {
                Text(
                    student.feeStatus.name,
                    modifier = Modifier.padding(
                        horizontal = 8.dp, vertical = 3.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = feeStatusColor
                )
            }
        }
    }
}

@Composable
fun StudentStatItem(
    label: String,
    value: String,
    color: Color = IMSTextPrimary
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold,
            fontSize = 18.sp, color = color)
        Text(label, fontSize = 11.sp, color = IMSGray)
    }
}
