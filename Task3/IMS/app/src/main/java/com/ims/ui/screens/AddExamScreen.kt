package com.ims.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ims.data.AppState
import com.ims.data.MockData
import com.ims.data.models.Exam
import com.ims.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExamScreen(navController: NavController) {
    var subjectName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var maxMarks by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }
    var selectedBatchId by remember { mutableStateOf("CSE") }
    var selectedType by remember { mutableStateOf("Mid Semester") }
    var customType by remember { mutableStateOf("") }

    var batchDropdownExpanded by remember { mutableStateOf(false) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    // Conflict detection
    var conflictWarning by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Check conflicts whenever date/time/batch changes
    fun checkConflicts() {
        if (date.isNotBlank() && startTime.isNotBlank() && endTime.isNotBlank()) {
            val conflicts = AppState.checkTimeConflict(
                selectedBatchId, date, startTime, endTime
            )
            conflictWarning = if (conflicts.isNotEmpty()) {
                "⚠ Time conflict with: ${conflicts.joinToString(", ")}"
            } else ""
        } else {
            conflictWarning = ""
        }
    }

    @Composable
    fun DropdownField(
        label: String,
        value: String,
        expanded: Boolean,
        onExpandChange: (Boolean) -> Unit,
        options: List<String>,
        onSelect: (String) -> Unit
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = onExpandChange
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                label = { Text(label, color = IMSGray) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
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
                expanded = expanded,
                onDismissRequest = { onExpandChange(false) }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = IMSTextPrimary) },
                        onClick = {
                            onSelect(option)
                            onExpandChange(false)
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun IMSTextField(
        label: String,
        value: String,
        onChange: (String) -> Unit,
        placeholder: String = "",
        keyboardType: KeyboardType = KeyboardType.Text
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text(label, color = IMSGray) },
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, color = IMSGray.copy(alpha = 0.6f), fontSize = 13.sp) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = IMSTextPrimary,
                unfocusedTextColor = IMSTextPrimary,
                focusedBorderColor = IMSNavy,
                unfocusedBorderColor = IMSGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = IMSNavy,
                focusedLabelColor = IMSNavy,
                unfocusedLabelColor = IMSGray
            )
        )
    }

    Scaffold(
        containerColor = IMSBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text("Add New Exam", color = Color.White,
                        fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            IMSTextField("Subject Name *", subjectName, { subjectName = it })
            IMSTextField(
                "Date *", date,
                { date = it; checkConflicts() },
                placeholder = "e.g. 25 May 2025"
            )
            IMSTextField("Max Marks *", maxMarks, { maxMarks = it },
                keyboardType = KeyboardType.Number)

            // Batch dropdown
            DropdownField(
                label = "Batch *",
                value = selectedBatchId,
                expanded = batchDropdownExpanded,
                onExpandChange = {
                    batchDropdownExpanded = it
                    checkConflicts()
                },
                options = MockData.batches.map { it.id },
                onSelect = {
                    selectedBatchId = it
                    checkConflicts()
                }
            )

            // Exam Type dropdown
            DropdownField(
                label = "Exam Type *",
                value = selectedType,
                expanded = typeDropdownExpanded,
                onExpandChange = { typeDropdownExpanded = it },
                options = MockData.examTypes,
                onSelect = { selectedType = it }
            )

            if (selectedType == "Other (Custom)") {
                OutlinedTextField(
                    value = customType,
                    onValueChange = { customType = it },
                    label = { Text("Custom Exam Type", color = IMSGray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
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
            }

            // Duration hint card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8EAF6)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Typical durations:", fontSize = 12.sp,
                        color = IMSNavy, fontWeight = FontWeight.SemiBold)
                    Text("Quiz 1 / Quiz 2: 30 mins  |  " +
                        "Mid Sem: 90 mins  |  End Sem: 3 hrs",
                        fontSize = 12.sp, color = IMSTextSecondary)
                }
            }

            // Start time field
            IMSTextField(
                "Start Time *",
                startTime,
                {
                    startTime = it
                    checkConflicts()
                },
                placeholder = "e.g. 09:00 AM"
            )

            // End time field
            IMSTextField(
                "End Time *",
                endTime,
                {
                    endTime = it
                    checkConflicts()
                },
                placeholder = "e.g. 10:30 AM"
            )

            // Conflict warning
            if (conflictWarning.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = IMSRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            conflictWarning,
                            color = IMSRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val marks = maxMarks.toIntOrNull()
                    if (subjectName.isBlank() || date.isBlank() ||
                        marks == null || startTime.isBlank() || endTime.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Please fill all required fields")
                        }
                        return@Button
                    }
                    // Check conflict one more time before saving
                    val conflicts = AppState.checkTimeConflict(
                        selectedBatchId, date, startTime, endTime)
                    if (conflicts.isNotEmpty()) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Cannot add exam: time conflict with " +
                                conflicts.first())
                        }
                        return@Button
                    }
                    val finalType = if (selectedType == "Other (Custom)")
                        customType.ifBlank { "Custom" }
                    else selectedType

                    val examId = "e_${System.currentTimeMillis()}"
                    val fullName = "$finalType - $subjectName"
                    val newExam = Exam(
                        id = examId,
                        name = fullName,
                        subjectId = "s_${System.currentTimeMillis()}",
                        subjectName = subjectName.trim(),
                        batchId = selectedBatchId,
                        batchName = selectedBatchId,
                        date = date.trim(),
                        maxMarks = marks,
                        type = finalType,
                        startTime = startTime.trim(),
                        endTime = endTime.trim()
                    )
                    AppState.addExam(newExam)
                    scope.launch {
                        snackbarHostState.showSnackbar("Exam added: $fullName")
                    }
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
            ) {
                Text("Add Exam", color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
