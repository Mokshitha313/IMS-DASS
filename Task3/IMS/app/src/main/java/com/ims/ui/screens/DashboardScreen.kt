package com.ims.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.ims.data.AppState
import com.ims.data.MockData
import com.ims.data.models.UserRole
import com.ims.ui.theme.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    val user = AppState.currentUser
    var searchQuery by remember { mutableStateOf("") }
    var showSearchResults by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showManageDialog by remember { mutableStateOf(false) }
    var showProfileMenu by remember { mutableStateOf(false) }

    // Settings state
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedCountry by remember { mutableStateOf("India") }
    var selectedCurrency by remember { mutableStateOf("INR (₹)") }
    var selectedTimezone by remember { mutableStateOf("IST (UTC+5:30)") }
    var selectedGrading by remember { mutableStateOf("Marks (0-100)") }
    var autoUniqueId by remember { mutableStateOf(true) }

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }

    val filteredStudents = remember(searchQuery) {
        if (searchQuery.length < 2) emptyList()
        else AppState.students.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.id.contains(searchQuery, ignoreCase = true)
        }.take(4)
    }
    val filteredExams = remember(searchQuery) {
        if (searchQuery.length < 2) emptyList()
        else AppState.exams.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.subjectName.contains(searchQuery, ignoreCase = true)
        }.take(4)
    }

    if (showSettingsDialog) {
        Dialog(onDismissRequest = { showSettingsDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Settings", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = IMSTextPrimary)
                    Spacer(Modifier.height(16.dp))
                    SettingDropdownRow("Language", listOf("English", "Hindi", "Telugu"), selectedLanguage) { selectedLanguage = it }
                    Spacer(Modifier.height(12.dp))
                    SettingDropdownRow("Country", listOf("India", "USA", "UK"), selectedCountry) { selectedCountry = it }
                    Spacer(Modifier.height(12.dp))
                    SettingDropdownRow("Currency", listOf("INR (₹)", "USD ($)", "GBP (£)"), selectedCurrency) { selectedCurrency = it }
                    Spacer(Modifier.height(12.dp))
                    SettingDropdownRow("Timezone", listOf("IST (UTC+5:30)", "UTC", "PST"), selectedTimezone) { selectedTimezone = it }
                    Spacer(Modifier.height(12.dp))
                    SettingDropdownRow("Grading", listOf("Marks (0-100)", "GPA (0.0-4.0)", "Letter (A-F)"), selectedGrading) { selectedGrading = it }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auto-generate Student IDs", color = IMSTextPrimary, fontWeight = FontWeight.Medium)
                        Switch(
                            checked = autoUniqueId,
                            onCheckedChange = { autoUniqueId = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = IMSNavy, checkedTrackColor = IMSNavy.copy(alpha = 0.5f))
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showSettingsDialog = false }) {
                            Text("Cancel", color = IMSGray)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { showSettingsDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
                        ) {
                            Text("Save", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showManageDialog) {
        Dialog(onDismissRequest = { showManageDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Manage Modules", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = IMSTextPrimary)
                    Spacer(Modifier.height(16.dp))
                    Text("Module management is restricted to Administrators.", color = IMSGray, fontSize = 14.sp)
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { showManageDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = IMSNavy),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = IMSBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("IMS Dashboard", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { showProfileMenu = true }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = Color.White)
                    }
                    DropdownMenu(
                        expanded = showProfileMenu,
                        onDismissRequest = { showProfileMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Logout") },
                            onClick = {
                                showProfileMenu = false
                                navController.navigate(com.ims.navigation.Screen.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IMSNavy,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            if (user?.role == UserRole.ADMIN) {
                FloatingActionButton(
                    onClick = { navController.navigate("add_student") },
                    containerColor = IMSNavy
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add Student", tint = Color.White)
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "$greeting, ${user?.name?.split(" ")?.firstOrNull() ?: "User"} 👋",
                            color = IMSTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${user?.institution ?: "IIIT Hyderabad"} • April 2026",
                            color = IMSGray,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            StatChip("${AppState.students.size} Students")
                            StatChip("${AppState.exams.size} Exams")
                            StatChip("${MockData.batches.size} Batches")
                        }
                    }
                }
            }

            // Search bar
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            showSearchResults = it.length >= 2
                        },
                        placeholder = {
                            Text("Search students, exams, modules...",
                                color = IMSGray, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = IMSGray)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = ""; showSearchResults = false }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear",
                                        tint = IMSGray)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = IMSTextPrimary,
                            unfocusedTextColor = IMSTextPrimary,
                            focusedBorderColor = IMSNavy,
                            unfocusedBorderColor = IMSCardBorder,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            cursorColor = IMSNavy
                        )
                    )

                    // Search results dropdown
                    if (showSearchResults &&
                        (filteredStudents.isNotEmpty() || filteredExams.isNotEmpty())) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                            elevation = CardDefaults.cardElevation(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column {
                                if (filteredStudents.isNotEmpty()) {
                                    Text("Students", modifier = Modifier.padding(
                                        start = 16.dp, top = 10.dp, bottom = 4.dp),
                                        fontSize = 11.sp, color = IMSGray,
                                        fontWeight = FontWeight.SemiBold)
                                    filteredStudents.forEach { student ->
                                        ListItem(
                                            headlineContent = {
                                                Text(student.name, color = IMSTextPrimary,
                                                    fontWeight = FontWeight.Medium)
                                            },
                                            supportingContent = {
                                                Text("${student.id} • ${student.batchId}",
                                                    color = IMSGray, fontSize = 12.sp)
                                            },
                                            leadingContent = {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(IMSNavy),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        student.name.split(" ")
                                                            .mapNotNull { it.firstOrNull()?.toString() }
                                                            .take(2).joinToString(""),
                                                        color = Color.White,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            },
                                            modifier = Modifier.clickable {
                                                showSearchResults = false
                                                searchQuery = ""
                                                navController.navigate("student_profile/${student.id}")
                                            },
                                            colors = ListItemDefaults.colors(
                                                containerColor = Color.White)
                                        )
                                        HorizontalDivider(color = IMSLightGray)
                                    }
                                }
                                if (filteredExams.isNotEmpty()) {
                                    Text("Exams", modifier = Modifier.padding(
                                        start = 16.dp, top = 10.dp, bottom = 4.dp),
                                        fontSize = 11.sp, color = IMSGray,
                                        fontWeight = FontWeight.SemiBold)
                                    filteredExams.forEach { exam ->
                                        ListItem(
                                            headlineContent = {
                                                Text(exam.name, color = IMSTextPrimary,
                                                    fontWeight = FontWeight.Medium)
                                            },
                                            supportingContent = {
                                                Text("${exam.batchName} • ${exam.date}",
                                                    color = IMSGray, fontSize = 12.sp)
                                            },
                                            leadingContent = {
                                                Icon(Icons.Default.Assignment,
                                                    contentDescription = null, tint = IMSNavy)
                                            },
                                            modifier = Modifier.clickable {
                                                showSearchResults = false
                                                searchQuery = ""
                                                navController.navigate("examinations")
                                            },
                                            colors = ListItemDefaults.colors(
                                                containerColor = Color.White)
                                        )
                                        HorizontalDivider(color = IMSLightGray)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            // Quick Actions (Admin only)
            if (user?.role == UserRole.ADMIN) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text("Quick Actions", fontWeight = FontWeight.Bold,
                            fontSize = 16.sp, color = IMSTextPrimary)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionButton(
                                icon = Icons.Default.PersonAdd,
                                label = "Add Student",
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("add_student") }
                            )
                            QuickActionButton(
                                icon = Icons.Default.Add,
                                label = "Add Exam",
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("add_exam") }
                            )
                            QuickActionButton(
                                icon = Icons.Default.Settings,
                                label = "Settings",
                                modifier = Modifier.weight(1f),
                                onClick = { showSettingsDialog = true }
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }

            // Modules
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Modules", fontWeight = FontWeight.Bold,
                            fontSize = 16.sp, color = IMSTextPrimary)
                        TextButton(onClick = { showManageDialog = true }) {
                            Text("View All", color = IMSNavy, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    val modules = listOf(
                        ModuleItem(Icons.Default.Assignment, "Examinations",
                            Color(0xFFE8EAF6), IMSNavy, true, "examinations"),
                        ModuleItem(Icons.Default.Group, "Student Details",
                            Color(0xFFE3F2FD), Color(0xFF1565C0), true, "student_details"),
                        ModuleItem(Icons.Default.CheckBox, "Attendance",
                            IMSLightGray, IMSGray, false, ""),
                        ModuleItem(Icons.Default.AccountBalance, "Finance",
                            IMSLightGray, IMSGray, false, ""),
                        ModuleItem(Icons.Default.Work, "Human Resources",
                            IMSLightGray, IMSGray, false, ""),
                        ModuleItem(Icons.Default.CalendarToday, "Time Table",
                            IMSLightGray, IMSGray, false, ""),
                        ModuleItem(Icons.Default.Message, "Messages",
                            IMSLightGray, IMSGray, false, ""),
                        ModuleItem(Icons.Default.Newspaper, "Manage News",
                            IMSLightGray, IMSGray, false, "")
                    )

                    // 2-column grid using rows
                    modules.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { module ->
                                ModuleCard(
                                    module = module,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (module.active && module.route.isNotEmpty()) {
                                            navController.navigate(module.route)
                                        }
                                    }
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Recent Announcements
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("Recent Announcements", fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, color = IMSTextPrimary)
                    Spacer(Modifier.height(10.dp))
                }
            }

            items(MockData.announcements) { announcement ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(80.dp)
                                .background(IMSNavy,
                                    RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(12.dp)
                        ) {
                            Text(announcement.title, fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp, color = IMSTextPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(announcement.description, fontSize = 12.sp,
                                color = IMSTextSecondary)
                        }
                        Text(
                            announcement.date,
                            fontSize = 11.sp,
                            color = IMSGray,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

// Helper composables for DashboardScreen

data class ModuleItem(
    val icon: ImageVector,
    val name: String,
    val bgColor: Color,
    val iconColor: Color,
    val active: Boolean,
    val route: String
)

@Composable
fun StatChip(text: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.2f)
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = IMSNavy,
                modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, fontSize = 11.sp, color = IMSNavy,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
fun ModuleCard(
    module: ModuleItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(if (module.active) 3.dp else 1.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(module.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(module.icon, contentDescription = null,
                        tint = module.iconColor, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    module.name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (module.active) IMSTextPrimary else IMSGray,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            if (!module.active) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.7f)
                    ) {
                        Text(
                            "Coming Soon",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingDropdownRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = IMSTextPrimary, fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f))
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, IMSCardBorder)
            ) {
                Text(selected, color = IMSNavy, fontSize = 13.sp)
                Icon(Icons.Default.ArrowDropDown, contentDescription = null,
                    tint = IMSNavy)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = IMSTextPrimary) },
                        onClick = { onSelect(option); expanded = false }
                    )
                }
            }
        }
    }
}
