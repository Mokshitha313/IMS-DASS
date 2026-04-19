package com.ims.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ims.data.AppState
import com.ims.data.MockData
import com.ims.data.models.Student
import com.ims.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var guardianName by remember { mutableStateOf("") }
    var guardianPhone by remember { mutableStateOf("") }
    var previousEducation by remember { mutableStateOf("") }
    var selectedBatchId by remember { mutableStateOf("CSE") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    @Composable
    fun Field(
        label: String,
        value: String,
        onValueChange: (String) -> Unit,
        keyboardType: KeyboardType = KeyboardType.Text
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, color = IMSGray) },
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
                    Text("Add New Student", color = Color.White,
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

            // Info card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    "Roll number will be auto-generated based on branch.",
                    modifier = Modifier.padding(12.dp),
                    fontSize = 13.sp,
                    color = IMSNavy
                )
            }

            Field("Full Name *", name, { name = it })
            Field("Phone Number", phone, { phone = it }, KeyboardType.Phone)
            Field("Address", address, { address = it })
            Field("Guardian Name", guardianName, { guardianName = it })
            Field("Guardian Phone", guardianPhone, { guardianPhone = it }, KeyboardType.Phone)
            Field("Previous Education", previousEducation, { previousEducation = it })

            // Batch selection — use exposed dropdown
            Text("Batch *", fontWeight = FontWeight.SemiBold,
                color = IMSNavy, fontSize = 14.sp)

            var batchDropdownExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = batchDropdownExpanded,
                onExpandedChange = { batchDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedBatchId,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Batch", color = IMSGray) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = batchDropdownExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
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
                    expanded = batchDropdownExpanded,
                    onDismissRequest = { batchDropdownExpanded = false }
                ) {
                    MockData.batches.forEach { batch ->
                        DropdownMenuItem(
                            text = {
                                Text(batch.name, color = IMSTextPrimary)
                            },
                            onClick = {
                                selectedBatchId = batch.id
                                batchDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (name.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Name is required")
                        }
                        return@Button
                    }
                    val rollNumber = AppState.generateStudentId(selectedBatchId)
                    // auto-generate IIIT email from name
                    val autoEmail = name.trim().lowercase()
                        .replace(" ", ".") + "@students.iiit.ac.in"
                    val newStudent = Student(
                        id = rollNumber,
                        name = name.trim(),
                        batchId = selectedBatchId,
                        status = "Active",
                        email = if (email.isNotBlank()) email.trim() else autoEmail,
                        phone = phone.trim(),
                        guardianName = guardianName.trim(),
                        guardianPhone = guardianPhone.trim(),
                        address = address.trim(),
                        previousEducation = previousEducation.trim()
                    )
                    AppState.addStudent(newStudent)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Student added! Roll No: $rollNumber")
                    }
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
            ) {
                Text("Add Student", color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
