package com.ims.ui.screens

import androidx.compose.foundation.background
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
    var previousEducation by remember { mutableStateOf("") }
    var selectedBatchId by remember { mutableStateOf("batchA") }
    var selectedCategory by remember { mutableStateOf("General") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val batches = listOf("batchA" to "Batch A", "batchB" to "Batch B")
    val categories = listOf("General", "OBC", "SC", "ST")

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Add New Student", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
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
                .verticalScroll(rememberScrollState())
                .background(Color.White),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // helper to make text fields consistent
            @Composable
            fun Field(label: String, value: String, onValueChange: (String) -> Unit, keyboardType: KeyboardType = KeyboardType.Text) {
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
                        cursorColor = IMSNavy
                    )
                )
            }

            Field("Full Name *", name, { name = it })
            Field("Email *", email, { email = it }, KeyboardType.Email)
            Field("Phone", phone, { phone = it }, KeyboardType.Phone)
            Field("Address", address, { address = it })
            Field("Guardian Name", guardianName, { guardianName = it })
            Field("Previous Education", previousEducation, { previousEducation = it })

            // Batch selection
            Text("Batch *", fontWeight = FontWeight.SemiBold, color = IMSNavy)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                batches.forEach { (id, label) ->
                    FilterChip(
                        selected = selectedBatchId == id,
                        onClick = { selectedBatchId = id },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IMSNavy,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = IMSNavy
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = IMSNavy,
                            enabled = true,
                            selected = selectedBatchId == id
                        )
                    )
                }
            }

            // Category selection
            Text("Category *", fontWeight = FontWeight.SemiBold, color = IMSNavy)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IMSNavy,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = IMSNavy
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = IMSNavy,
                            enabled = true,
                            selected = selectedCategory == cat
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (name.isBlank() || email.isBlank()) {
                        scope.launch { snackbarHostState.showSnackbar("Name and Email are required") }
                        return@Button
                    }
                    val batchName = batches.first { it.first == selectedBatchId }.second
                    val newStudent = Student(
                        id = AppState.generateStudentId(),
                        name = name.trim(),
                        batchId = selectedBatchId,
                        category = selectedCategory,
                        status = "Active",
                        email = email.trim(),
                        phone = phone.trim(),
                        guardianName = guardianName.trim(),
                        address = address.trim(),
                        previousEducation = previousEducation.trim()
                    )
                    AppState.addStudent(newStudent)
                    scope.launch {
                        snackbarHostState.showSnackbar("Student added: ${newStudent.id}")
                    }
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
            ) {
                Text("Add Student", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
