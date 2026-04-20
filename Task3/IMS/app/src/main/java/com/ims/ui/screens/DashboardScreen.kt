package com.ims.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.NavController
import com.ims.data.AppState
import com.ims.data.MockData
import com.ims.data.models.UserRole
import com.ims.ui.theme.*
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import android.telephony.SmsManager
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    val user = AppState.currentUser
    val context = LocalContext.current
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
    var selectedCgpaScale by remember { mutableStateOf("10 Point") }
    var passMarkPercent by remember { mutableStateOf("40") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled on send */ }

    // Manage state
    var manageTab by remember { mutableStateOf(0) }

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }

    val studentMessages = remember { mutableStateListOf<String>() }
    LaunchedEffect(user?.role) {
        if (user?.role == UserRole.STUDENT) {
            val msgs = AppState.consumeMessagesForCurrentStudent()
            if (msgs.isNotEmpty()) {
                studentMessages.clear()
                studentMessages.addAll(msgs.takeLast(5))
            }
        }
    }

    val trimmedQuery = searchQuery.trim()
    val filteredStudents = remember(trimmedQuery, user?.role) {
        if (trimmedQuery.length < 1) emptyList()
        else AppState.students.filter {
            it.name.contains(trimmedQuery, ignoreCase = true) ||
                it.id.contains(trimmedQuery, ignoreCase = true) ||
                it.email.contains(trimmedQuery, ignoreCase = true)
        }.let { list ->
            if (user?.role == UserRole.STUDENT) {
                val currentStudentId = AppState.currentStudent()?.id
                if (currentStudentId == null) emptyList()
                else list.filter { it.id == currentStudentId }
            } else list
        }.take(6)
    }
    val filteredTeachers = remember(trimmedQuery, user?.role) {
        if (trimmedQuery.length < 1) emptyList()
        else MockData.users
            .filter { it.role == UserRole.TEACHER }
            .filter {
                it.name.contains(trimmedQuery, ignoreCase = true) ||
                    it.email.contains(trimmedQuery, ignoreCase = true)
            }
            .take(6)
    }
    val filteredCourses = remember(trimmedQuery) {
        if (trimmedQuery.length < 1) emptyList()
        else MockData.courses.filter {
            it.contains(trimmedQuery, ignoreCase = true)
        }.take(6)
    }
    val filteredBatches = remember(trimmedQuery) {
        if (trimmedQuery.length < 1) emptyList()
        else MockData.batches.filter {
            it.id.contains(trimmedQuery, ignoreCase = true) ||
                it.name.contains(trimmedQuery, ignoreCase = true)
        }.take(6)
    }
    val filteredExams = remember(trimmedQuery) {
        if (trimmedQuery.length < 1) emptyList()
        else AppState.exams.filter {
            it.name.contains(trimmedQuery, ignoreCase = true) ||
                it.subjectName.contains(trimmedQuery, ignoreCase = true) ||
                it.batchId.contains(trimmedQuery, ignoreCase = true)
        }.take(6)
    }
    val filteredAnnouncements = remember(trimmedQuery) {
        if (trimmedQuery.length < 1) emptyList()
        else MockData.announcements.filter {
            it.title.contains(trimmedQuery, ignoreCase = true) ||
                it.description.contains(trimmedQuery, ignoreCase = true)
        }.take(6)
    }

    if (showSettingsDialog) {
        Dialog(onDismissRequest = { showSettingsDialog = false }) {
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
                        Text("⚙ General Settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp, color = IMSNavy)
                        IconButton(onClick = { showSettingsDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close",
                                tint = IMSGray)
                        }
                    }
    
                    Spacer(Modifier.height(12.dp))
    
                    // ── LANGUAGE & REGION ──
                    SectionHeader("🌍 Language & Region")
                    Spacer(Modifier.height(8.dp))
    
                    SettingDropdownRow("Language",
                        listOf("English", "Hindi", "Telugu", "Tamil", "Kannada"),
                        selectedLanguage) { selectedLanguage = it }
                    Spacer(Modifier.height(6.dp))
                    SettingDropdownRow("Country",
                        listOf("India", "USA", "UK", "Australia", "Singapore"),
                        selectedCountry) { selectedCountry = it }
                    Spacer(Modifier.height(6.dp))
                    SettingDropdownRow("Currency",
                        listOf("INR (₹)", "USD ($)", "GBP (£)", "AUD (A$)"),
                        selectedCurrency) { selectedCurrency = it }
                    Spacer(Modifier.height(6.dp))
                    SettingDropdownRow("Timezone",
                        listOf("IST (UTC+5:30)", "UTC (UTC+0)",
                               "EST (UTC-5)", "PST (UTC-8)"),
                        selectedTimezone) { selectedTimezone = it }
    
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = IMSLightGray)
                    Spacer(Modifier.height(12.dp))

                    // ── GRADING SYSTEM ── (hidden for students)
                    if (user?.role != UserRole.STUDENT) {
                        SectionHeader("📊 Grading System")
                        Spacer(Modifier.height(8.dp))

                        SettingDropdownRow(
                            "Grading Method",
                            listOf(
                                "Marks (0-100)",
                                "GPA (0-10)",
                                "CGPA (0-4)",
                                "Letter Grade (CCE)"
                            ),
                            selectedGrading
                        ) { selectedGrading = it }
                        Spacer(Modifier.height(6.dp))
                        SettingDropdownRow(
                            "CGPA Scale",
                            listOf("10 Point", "4 Point"),
                            selectedCgpaScale
                        ) { selectedCgpaScale = it }
                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = passMarkPercent,
                            onValueChange = { if (it.length <= 3) passMarkPercent = it },
                            label = { Text("Pass Mark %", color = IMSGray) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = IMSTextPrimary,
                                unfocusedTextColor = IMSTextPrimary,
                                focusedBorderColor = IMSNavy,
                                unfocusedBorderColor = IMSGray,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                cursorColor = IMSNavy
                            )
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Auto-generate Unique IDs",
                                    color = IMSTextPrimary,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "Format: 2024101001 (branch-based)",
                                    fontSize = 11.sp,
                                    color = IMSGray
                                )
                            }
                            Switch(
                                checked = autoUniqueId,
                                onCheckedChange = { autoUniqueId = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = IMSNavy
                                )
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = IMSLightGray)
                        Spacer(Modifier.height(12.dp))
                    }

                    // ── SMS ALERTS ── (Admin only; restored)
                    if (user?.role == UserRole.ADMIN) {
                        SectionHeader("📱 SMS Module")
                        Spacer(Modifier.height(8.dp))
                        var smsMessage by remember { mutableStateOf("") }
                        var smsTarget by remember { mutableStateOf("All Students") }
                        var smsStudentId by remember { mutableStateOf("") }
                        var smsBatchId by remember { mutableStateOf("CSE") }
                        var smsTeacherEmail by remember { mutableStateOf("teacher@ims.edu") }

                        val targetOptions = listOf("All Students", "Batch", "Single Student", "Teacher")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            targetOptions.forEach { opt ->
                                FilterChip(
                                    selected = smsTarget == opt,
                                    onClick = { smsTarget = opt },
                                    label = { Text(opt, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = IMSNavy,
                                        selectedLabelColor = Color.White,
                                        labelColor = IMSTextPrimary
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))

                        if (smsTarget == "Single Student") {
                            OutlinedTextField(
                                value = smsStudentId,
                                onValueChange = { smsStudentId = it },
                                label = { Text("Student Roll No / ID", color = IMSGray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = IMSTextPrimary,
                                    unfocusedTextColor = IMSTextPrimary,
                                    focusedBorderColor = IMSNavy,
                                    unfocusedBorderColor = IMSGray,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                )
                            )
                            Spacer(Modifier.height(6.dp))
                        }

                        if (smsTarget == "Batch") {
                            OutlinedTextField(
                                value = smsBatchId,
                                onValueChange = { smsBatchId = it },
                                label = { Text("Batch ID", color = IMSGray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = IMSTextPrimary,
                                    unfocusedTextColor = IMSTextPrimary,
                                    focusedBorderColor = IMSNavy,
                                    unfocusedBorderColor = IMSGray,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                )
                            )
                            Spacer(Modifier.height(6.dp))
                        }

                        if (smsTarget == "Teacher") {
                            OutlinedTextField(
                                value = smsTeacherEmail,
                                onValueChange = { smsTeacherEmail = it },
                                label = { Text("Teacher Email", color = IMSGray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = IMSTextPrimary,
                                    unfocusedTextColor = IMSTextPrimary,
                                    focusedBorderColor = IMSNavy,
                                    unfocusedBorderColor = IMSGray,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                )
                            )
                            Spacer(Modifier.height(6.dp))
                        }

                        OutlinedTextField(
                            value = smsMessage,
                            onValueChange = { smsMessage = it },
                            label = { Text("Message", color = IMSGray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = IMSTextPrimary,
                                unfocusedTextColor = IMSTextPrimary,
                                focusedBorderColor = IMSNavy,
                                unfocusedBorderColor = IMSGray,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                        Spacer(Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (smsMessage.isBlank()) return@Button
                                val hasSmsPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.SEND_SMS
                                ) == PackageManager.PERMISSION_GRANTED

                                if (!hasSmsPermission) {
                                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                                    return@Button
                                }

                                val smsManager = context.getSystemService(SmsManager::class.java)
                                fun sendToNumbers(numbers: List<String>) {
                                    val phones = numbers.map { it.trim() }.filter { it.isNotBlank() }.distinct()
                                    if (phones.isEmpty()) {
                                        scope.launch { snackbarHostState.showSnackbar("No phone numbers found") }
                                        return
                                    }
                                    var successCount = 0
                                    phones.forEach { phone ->
                                        try {
                                            smsManager?.sendTextMessage(phone, null, smsMessage, null, null)
                                            successCount++
                                        } catch (_: Exception) { }
                                    }
                                    scope.launch {
                                        snackbarHostState.showSnackbar("SMS sent to $successCount recipient(s)")
                                    }
                                }

                                when (smsTarget) {
                                    "All Students" -> {
                                        val phones = AppState.students
                                            .filter { it.status == "Active" && it.phone.isNotBlank() }
                                            .map { it.phone }
                                        sendToNumbers(phones)
                                    }
                                    "Batch" -> {
                                        val phones = AppState.students
                                            .filter {
                                                it.status == "Active" &&
                                                    it.batchId.equals(smsBatchId.trim(), ignoreCase = true) &&
                                                    it.phone.isNotBlank()
                                            }
                                            .map { it.phone }
                                        sendToNumbers(phones)
                                    }
                                    "Single Student" -> {
                                        val student = AppState.students.find { it.id == smsStudentId.trim() }
                                        if (student == null) {
                                            scope.launch { snackbarHostState.showSnackbar("Student not found: $smsStudentId") }
                                        } else {
                                            sendToNumbers(listOf(student.phone))
                                        }
                                    }
                                    "Teacher" -> {
                                        val teacher = MockData.users.firstOrNull {
                                            it.role == UserRole.TEACHER &&
                                                it.email.trim().equals(smsTeacherEmail.trim(), ignoreCase = true)
                                        }
                                        if (teacher == null) {
                                            scope.launch { snackbarHostState.showSnackbar("Teacher not found: $smsTeacherEmail") }
                                        } else {
                                            // demo app: teachers don't have phone numbers; show success state cleanly
                                            scope.launch { snackbarHostState.showSnackbar("Teacher SMS not available (no phone in data)") }
                                        }
                                    }
                                }

                                smsMessage = ""
                                smsStudentId = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
                        ) {
                            Icon(Icons.Default.Sms, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Send Alert", color = Color.White)
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = IMSLightGray)
                        Spacer(Modifier.height(12.dp))
                    }

                    Button(
                        onClick = { showSettingsDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
                    ) {
                        Text("Save Settings", color = Color.White,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showManageDialog && user?.role == UserRole.ADMIN) {
        Dialog(onDismissRequest = { showManageDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(0.dp)) {
                    // Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(IMSNavy,
                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .padding(16.dp)
                    ) {
                        Text("Manage Institute",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp)
                    }
    
                    // Tab row
                    TabRow(
                        selectedTabIndex = manageTab,
                        containerColor = Color.White,
                        contentColor = IMSNavy
                    ) {
                        listOf("Batches", "Courses", "Transfers").forEachIndexed { i, t ->
                            Tab(selected = manageTab == i,
                                onClick = { manageTab = i },
                                text = {
                                    Text(t, fontSize = 12.sp,
                                        color = if (manageTab == i) IMSNavy else IMSGray,
                                        fontWeight = if (manageTab == i)
                                            FontWeight.Bold else FontWeight.Normal)
                                }
                            )
                        }
                    }
    
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        when (manageTab) {
                            0 -> {
                                // BATCHES TAB
                                Text("Current Batches",
                                    fontWeight = FontWeight.SemiBold,
                                    color = IMSNavy, fontSize = 14.sp)
                                Spacer(Modifier.height(8.dp))
                                MockData.batches.forEach { batch ->
                                    val count = AppState.students.count {
                                        it.batchId == batch.id }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFE8EAF6)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(batch.id.take(2),
                                                    color = IMSNavy,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp)
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(batch.name,
                                                    color = IMSTextPrimary,
                                                    fontWeight = FontWeight.Medium)
                                                Text("$count students",
                                                    color = IMSGray, fontSize = 12.sp)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = Color(0xFFE8F5E9)
                                        ) {
                                            Text("Active",
                                                modifier = Modifier.padding(
                                                    horizontal = 8.dp, vertical = 3.dp),
                                                fontSize = 11.sp, color = IMSGreen)
                                        }
                                    }
                                    HorizontalDivider(color = IMSLightGray)
                                }
                            }
                            1 -> {
                                // COURSES TAB
                                Text("Available Courses",
                                    fontWeight = FontWeight.SemiBold,
                                    color = IMSNavy, fontSize = 14.sp)
                                Spacer(Modifier.height(8.dp))
                                val courseIcons = listOf(
                                    Icons.Default.Computer,
                                    Icons.Default.Science,
                                    Icons.Default.MenuBook,
                                    Icons.Default.Hub,
                                    Icons.Default.Psychology,
                                    Icons.Default.ModelTraining
                                )
                                MockData.courses.forEachIndexed { i, course ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    Color(0xFFE3F2FD)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                courseIcons.getOrElse(i) {
                                                    Icons.Default.Book },
                                                contentDescription = null,
                                                tint = Color(0xFF1565C0),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Text(course,
                                            color = IMSTextPrimary,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp)
                                    }
                                    HorizontalDivider(color = IMSLightGray)
                                }
                                Spacer(Modifier.height(8.dp))
                                // Electives note
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(0xFFFFF8E1)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("⭐ Electives: Students can choose "
                                        + "optional subjects within their batch.",
                                        modifier = Modifier.padding(10.dp),
                                        fontSize = 12.sp,
                                        color = Color(0xFF795548))
                                }
                            }
                            2 -> {
                                // BATCH TRANSFER TAB
                                Text("Batch Transfer",
                                    fontWeight = FontWeight.SemiBold,
                                    color = IMSNavy, fontSize = 14.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("Transfer a student to a different batch.",
                                    fontSize = 12.sp, color = IMSGray)
                                Spacer(Modifier.height(12.dp))
    
                                var transferStudentId by remember { mutableStateOf("") }
                                var transferToBatch by remember { mutableStateOf("CSE") }
                                var transferDropdown by remember { mutableStateOf(false) }
                                var transferResult by remember { mutableStateOf("") }
    
                                OutlinedTextField(
                                    value = transferStudentId,
                                    onValueChange = { transferStudentId = it },
                                    label = { Text("Student Roll No.", color = IMSGray) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = IMSTextPrimary,
                                        unfocusedTextColor = IMSTextPrimary,
                                        focusedBorderColor = IMSNavy,
                                        unfocusedBorderColor = IMSGray,
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White
                                    )
                                )
                                Spacer(Modifier.height(8.dp))
    
                                ExposedDropdownMenuBox(
                                    expanded = transferDropdown,
                                    onExpandedChange = { transferDropdown = it }
                                ) {
                                    OutlinedTextField(
                                        value = "Transfer to: $transferToBatch",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults
                                                .TrailingIcon(expanded = transferDropdown)
                                        },
                                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = IMSTextPrimary,
                                            unfocusedTextColor = IMSTextPrimary,
                                            focusedBorderColor = IMSNavy,
                                            unfocusedBorderColor = IMSGray,
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White
                                        )
                                    )
                                    ExposedDropdownMenu(
                                        expanded = transferDropdown,
                                        onDismissRequest = { transferDropdown = false }
                                    ) {
                                        MockData.batches.forEach { b ->
                                            DropdownMenuItem(
                                                text = { Text(b.name, color = IMSTextPrimary) },
                                                onClick = {
                                                    transferToBatch = b.id
                                                    transferDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }
    
                                if (transferResult.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(transferResult,
                                        color = if (transferResult.startsWith("✓"))
                                            IMSGreen else IMSRed,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium)
                                }
    
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val idx = AppState.students.indexOfFirst {
                                            it.id == transferStudentId.trim()
                                        }
                                        if (idx < 0) {
                                            transferResult = "✗ Student not found"
                                        } else {
                                            val s = AppState.students[idx]
                                            AppState.students[idx] = s.copy(
                                                batchId = transferToBatch)
                                            transferResult =
                                                "✓ ${s.name} transferred to $transferToBatch"
                                            transferStudentId = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = IMSNavy)
                                ) {
                                    Text("Transfer Student", color = Color.White,
                                        fontWeight = FontWeight.Bold)
                                }
                            }
                        }
    
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = { showManageDialog = false },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Close", color = IMSGray)
                        }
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
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                    // existing notification/profile icon button stays here
                    IconButton(onClick = { showProfileMenu = true }) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                user?.name?.take(1) ?: "U",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        DropdownMenu(
                            expanded = showProfileMenu,
                            onDismissRequest = { showProfileMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(user?.name ?: "", color = IMSTextPrimary,
                                    fontWeight = FontWeight.SemiBold) },
                                onClick = {}
                            )
                            DropdownMenuItem(
                                text = { Text(user?.role?.name ?: "", color = IMSGray,
                                    fontSize = 13.sp) },
                                onClick = {}
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Logout", color = IMSRed) },
                                onClick = {
                                    AppState.logout()
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Logout, contentDescription = null, tint = IMSRed)
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IMSNavy,
                    titleContentColor = Color.White
                )
            )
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
                    colors = CardDefaults.cardColors(containerColor = IMSNavy),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "$greeting, ${user?.name?.split(" ")?.firstOrNull() ?: "User"} 👋",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${user?.institution ?: "IIIT Hyderabad"} • April 2026",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }

            if (user?.role == UserRole.STUDENT && studentMessages.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Messages", fontWeight = FontWeight.Bold, color = IMSTextPrimary)
                            Spacer(Modifier.height(8.dp))
                            studentMessages.forEach { msg ->
                                Text("• $msg", color = IMSTextSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Search bar
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            showSearchResults = it.trim().isNotEmpty()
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
                        (
                            (user?.role == UserRole.ADMIN &&
                                (filteredStudents.isNotEmpty() || filteredTeachers.isNotEmpty() ||
                                    filteredCourses.isNotEmpty() || filteredBatches.isNotEmpty() ||
                                    filteredExams.isNotEmpty() || filteredAnnouncements.isNotEmpty())) ||
                            (user?.role == UserRole.TEACHER &&
                                (filteredStudents.isNotEmpty() || filteredCourses.isNotEmpty() ||
                                    filteredBatches.isNotEmpty() || filteredExams.isNotEmpty())) ||
                            (user?.role == UserRole.STUDENT &&
                                (filteredCourses.isNotEmpty() || filteredExams.isNotEmpty() ||
                                    filteredAnnouncements.isNotEmpty()))
                        )
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                            elevation = CardDefaults.cardElevation(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column {
                                if (user?.role != UserRole.STUDENT && filteredStudents.isNotEmpty()) {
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
                                if (user?.role == UserRole.ADMIN && filteredTeachers.isNotEmpty()) {
                                    Text("Teachers", modifier = Modifier.padding(
                                        start = 16.dp, top = 10.dp, bottom = 4.dp),
                                        fontSize = 11.sp, color = IMSGray,
                                        fontWeight = FontWeight.SemiBold)
                                    filteredTeachers.forEach { teacher ->
                                        ListItem(
                                            headlineContent = {
                                                Text(teacher.name, color = IMSTextPrimary,
                                                    fontWeight = FontWeight.Medium)
                                            },
                                            supportingContent = {
                                                Text(teacher.email, color = IMSGray, fontSize = 12.sp)
                                            },
                                            leadingContent = {
                                                Icon(Icons.Default.School,
                                                    contentDescription = null, tint = IMSNavy)
                                            },
                                            modifier = Modifier.clickable {
                                                showSearchResults = false
                                                searchQuery = ""
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Teacher: ${teacher.name}")
                                                }
                                            },
                                            colors = ListItemDefaults.colors(containerColor = Color.White)
                                        )
                                        HorizontalDivider(color = IMSLightGray)
                                    }
                                }
                                if ((user?.role == UserRole.ADMIN || user?.role == UserRole.TEACHER || user?.role == UserRole.STUDENT) &&
                                    filteredCourses.isNotEmpty()) {
                                    Text("Courses", modifier = Modifier.padding(
                                        start = 16.dp, top = 10.dp, bottom = 4.dp),
                                        fontSize = 11.sp, color = IMSGray,
                                        fontWeight = FontWeight.SemiBold)
                                    filteredCourses.forEach { course ->
                                        ListItem(
                                            headlineContent = {
                                                Text(course, color = IMSTextPrimary, fontWeight = FontWeight.Medium)
                                            },
                                            supportingContent = {
                                                Text("Course", color = IMSGray, fontSize = 12.sp)
                                            },
                                            leadingContent = {
                                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = IMSNavy)
                                            },
                                            modifier = Modifier.clickable {
                                                showSearchResults = false
                                                searchQuery = ""
                                                scope.launch { snackbarHostState.showSnackbar("Course: $course") }
                                            },
                                            colors = ListItemDefaults.colors(containerColor = Color.White)
                                        )
                                        HorizontalDivider(color = IMSLightGray)
                                    }
                                }
                                if ((user?.role == UserRole.ADMIN || user?.role == UserRole.TEACHER) &&
                                    filteredBatches.isNotEmpty()) {
                                    Text("Batches", modifier = Modifier.padding(
                                        start = 16.dp, top = 10.dp, bottom = 4.dp),
                                        fontSize = 11.sp, color = IMSGray,
                                        fontWeight = FontWeight.SemiBold)
                                    filteredBatches.forEach { batch ->
                                        ListItem(
                                            headlineContent = {
                                                Text(batch.name, color = IMSTextPrimary, fontWeight = FontWeight.Medium)
                                            },
                                            supportingContent = {
                                                Text(batch.id, color = IMSGray, fontSize = 12.sp)
                                            },
                                            leadingContent = {
                                                Icon(Icons.Default.Groups, contentDescription = null, tint = IMSNavy)
                                            },
                                            modifier = Modifier.clickable {
                                                showSearchResults = false
                                                searchQuery = ""
                                                scope.launch { snackbarHostState.showSnackbar("Batch: ${batch.id}") }
                                            },
                                            colors = ListItemDefaults.colors(containerColor = Color.White)
                                        )
                                        HorizontalDivider(color = IMSLightGray)
                                    }
                                }
                                if (filteredExams.isNotEmpty() && user?.role != UserRole.ADMIN) {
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
                                if (user?.role == UserRole.ADMIN && filteredExams.isNotEmpty()) {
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
                                if (user?.role == UserRole.STUDENT && filteredAnnouncements.isNotEmpty()) {
                                    Text("Announcements", modifier = Modifier.padding(
                                        start = 16.dp, top = 10.dp, bottom = 4.dp),
                                        fontSize = 11.sp, color = IMSGray,
                                        fontWeight = FontWeight.SemiBold)
                                    filteredAnnouncements.forEach { a ->
                                        ListItem(
                                            headlineContent = {
                                                Text(a.title, color = IMSTextPrimary, fontWeight = FontWeight.Medium)
                                            },
                                            supportingContent = {
                                                Text(a.date, color = IMSGray, fontSize = 12.sp)
                                            },
                                            leadingContent = {
                                                Icon(Icons.Default.Campaign, contentDescription = null, tint = IMSNavy)
                                            },
                                            modifier = Modifier.clickable {
                                                showSearchResults = false
                                                searchQuery = ""
                                                scope.launch { snackbarHostState.showSnackbar(a.title) }
                                            },
                                            colors = ListItemDefaults.colors(containerColor = Color.White)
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

            // Quick Actions removed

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
                        if (user?.role == UserRole.ADMIN) {
                            TextButton(onClick = { showManageDialog = true }) {
                                Text("Manage", color = IMSNavy, fontSize = 13.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    val studentIdForProfile = AppState.currentStudent()?.id
                    val baseModules = listOf(
                        ModuleItem(Icons.Default.Assignment, "Examinations",
                            Color(0xFFE8EAF6), IMSNavy, true, "examinations"),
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
                    val modules = when (user?.role) {
                        UserRole.STUDENT -> {
                            val profileRoute =
                                if (!studentIdForProfile.isNullOrBlank())
                                    "student_profile/$studentIdForProfile"
                                else ""
                            listOf(
                                ModuleItem(
                                    Icons.Default.AccountCircle,
                                    "Student Profile",
                                    Color(0xFFE3F2FD),
                                    Color(0xFF1565C0),
                                    profileRoute.isNotEmpty(),
                                    profileRoute
                                ),
                                ModuleItem(
                                    Icons.Default.Assignment,
                                    "Examinations",
                                    Color(0xFFE8EAF6),
                                    IMSNavy,
                                    true,
                                    "examinations"
                                )
                            ) + baseModules.drop(1)
                        }
                        else -> {
                            val adminExtra = if (user?.role == UserRole.ADMIN) {
                                listOf(
                                    ModuleItem(
                                        Icons.Default.HowToReg,
                                        "Admissions",
                                        Color(0xFFFFF8E1),
                                        IMSAmber,
                                        true,
                                        "admissions"
                                    )
                                )
                            } else emptyList()
                            listOf(
                                ModuleItem(Icons.Default.Assignment, "Examinations",
                                    Color(0xFFE8EAF6), IMSNavy, true, "examinations"),
                                ModuleItem(Icons.Default.Group, "Student Details",
                                    Color(0xFFE3F2FD), Color(0xFF1565C0), true, "student_details"),
                            ) + adminExtra + baseModules.drop(1)
                        }
                    }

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
        color = Color.White.copy(alpha = 0.3f)
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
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

@Composable
fun SectionHeader(title: String) {
    Text(title, fontWeight = FontWeight.Bold,
        fontSize = 13.sp, color = IMSGray,
        letterSpacing = 0.5.sp)
}
