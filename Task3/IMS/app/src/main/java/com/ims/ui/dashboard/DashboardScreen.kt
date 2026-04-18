package com.ims.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ims.data.model.UserRole
import com.ims.ui.components.RoleSwitcher
import com.ims.ui.components.SearchBar
import com.ims.ui.navigation.Screen
import com.ims.ui.theme.PrimaryColor
import com.ims.util.RoleManager
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateTo: (String) -> Unit
) {
    val role by RoleManager.currentRole.collectAsState()
    val totalStudents by viewModel.totalStudents.collectAsState(initial = 0)
    val activeExams by viewModel.activeExams.collectAsState(initial = 0)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("IMS", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = PrimaryColor, modifier = Modifier.size(24.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            RoleSwitcher()
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Greeting Card
            GreetingCard(role, totalStudents, activeExams)

            // Search
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search students, exams, modules..."
            )

            // Modules
            SectionHeader(title = "Modules", onActionClick = {})
            ModuleGrid(
                onModuleClick = { module ->
                    if (module.route.isNotEmpty()) {
                        onNavigateTo(module.route)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("This module is coming soon!")
                        }
                    }
                }
            )

            // Announcements
            SectionHeader(title = "Recent Announcements", onActionClick = null)
            AnnouncementsList()

            // Quick Stats (Admin Only)
            if (role == UserRole.ADMIN) {
                SectionHeader(title = "Quick Stats", onActionClick = null)
                QuickStatsRow(totalStudents, activeExams, 0)
            }
            
            Spacer(modifier = Modifier.height(80.dp)) // Space for FAB
        }
    }
}

@Composable
fun GreetingCard(role: UserRole, students: Int, exams: Int) {
    val currentMonthYear = remember {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        } else {
            "April 2025" // Fallback
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Good Morning, ${role.name.lowercase().replaceFirstChar { it.uppercase() }} \uD83D\uDC4B",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "IIIT Hyderabad • $currentMonthYear",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "$students Students | $exams Exams | 2 Batches",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, onActionClick: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        if (onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text("View All")
            }
        }
    }
}

data class DashboardModule(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val route: String = ""
)

@Composable
fun ModuleGrid(onModuleClick: (DashboardModule) -> Unit) {
    val modules = listOf(
        DashboardModule("Examinations", Icons.Default.Assignment, Color(0xFFE91E63), Screen.EXAM_LIST.route),
        DashboardModule("Student Details", Icons.Default.People, Color(0xFF2196F3), Screen.STUDENT_LIST.route),
        DashboardModule("Attendance", Icons.Default.FactCheck, Color(0xFF4CAF50)),
        DashboardModule("Finance", Icons.Default.AccountBalanceWallet, Color(0xFFFF9800)),
        DashboardModule("Human Resources", Icons.Default.Badge, Color(0xFF9C27B0)),
        DashboardModule("Time Table", Icons.Default.CalendarToday, Color(0xFF00BCD4)),
        DashboardModule("Messages", Icons.Default.Message, Color(0xFFFF5722)),
        DashboardModule("Manage News", Icons.Default.Newspaper, Color(0xFF607D8B))
    )

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        for (i in modules.indices step 2) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(1f).padding(4.dp)) {
                    ModuleCard(modules[i], onModuleClick)
                }
                Box(modifier = Modifier.weight(1f).padding(4.dp)) {
                    if (i + 1 < modules.size) {
                        ModuleCard(modules[i + 1], onModuleClick)
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleCard(module: DashboardModule, onClick: (DashboardModule) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(module) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(module.color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(module.icon, contentDescription = module.title, tint = module.color)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.DarkGray
                )
            }
            if (module.route.isEmpty()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.LightGray.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            "Coming Soon",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnnouncementsList() {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        AnnouncementCard(
            title = "Mid Semester Exams scheduled for May 10",
            subtitle = "Please check the timetable module for details.",
            date = "May 01"
        )
        AnnouncementCard(
            title = "Holiday Notice: Eid-ul-Fitr",
            subtitle = "Institute will remain closed on May 03.",
            date = "Apr 28"
        )
    }
}

@Composable
fun AnnouncementCard(title: String, subtitle: String, date: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF607D8B))
            )
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(subtitle, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
            Surface(
                color = Color.LightGray.copy(alpha = 0.3f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.padding(12.dp).align(Alignment.CenterVertically)
            ) {
                Text(
                    text = date,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun QuickStatsRow(students: Int, exams: Int, upcoming: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(modifier = Modifier.weight(1f), title = "Total\nStudents", value = students.toString(), color = Color(0xFF2196F3))
        StatCard(modifier = Modifier.weight(1f), title = "Active\nExams", value = exams.toString(), color = Color(0xFFE91E63))
        StatCard(modifier = Modifier.weight(1f), title = "Upcoming\nExams", value = upcoming.toString(), color = Color(0xFFFF9800))
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, value: String, color: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = Color.DarkGray, textAlign = TextAlign.Center)
        }
    }
}
