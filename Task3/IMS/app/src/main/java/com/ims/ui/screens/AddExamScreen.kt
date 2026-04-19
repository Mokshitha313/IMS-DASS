package com.ims.ui.screens

import androidx.compose.foundation.background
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
import com.ims.data.models.Exam
import com.ims.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun Field(label: String, value: String, onChange: (String) -> Unit, keyboardType: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExamScreen(navController: NavController) {
    var examName by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var maxMarks by remember { mutableStateOf("") }
    var selectedBatchId by remember { mutableStateOf("batchA") }
    var selectedType by remember { mutableStateOf("Mid Semester") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val batches = listOf("batchA" to "Batch A", "batchB" to "Batch B")
    val types = listOf("Mid Semester", "Unit Test", "Final Exam")

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Add New Exam", color = Color.White) },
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

            Field("Exam Name *", examName, { examName = it })
            Field("Subject Name *", subjectName, { subjectName = it })
            Field("Date (e.g. 25 May 2025) *", date, { date = it })
            Field("Max Marks *", maxMarks, { maxMarks = it }, KeyboardType.Number)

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

            Text("Exam Type *", fontWeight = FontWeight.SemiBold, color = IMSNavy)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                types.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IMSNavy,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = IMSNavy
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = IMSNavy,
                            enabled = true,
                            selected = selectedType == type
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val marks = maxMarks.toIntOrNull()
                    if (examName.isBlank() || subjectName.isBlank() || date.isBlank() || marks == null) {
                        scope.launch { snackbarHostState.showSnackbar("Please fill all required fields correctly") }
                        return@Button
                    }
                    val batchName = batches.first { it.first == selectedBatchId }.second
                    val subjectId = "s_${System.currentTimeMillis()}"
                    val examId = "e_${System.currentTimeMillis()}"
                    val fullName = "$selectedType - $subjectName"
                    val newExam = Exam(
                        id = examId,
                        name = fullName,
                        subjectId = subjectId,
                        subjectName = subjectName.trim(),
                        batchId = selectedBatchId,
                        batchName = batchName,
                        date = date.trim(),
                        maxMarks = marks,
                        type = selectedType
                    )
                    AppState.addExam(newExam)
                    scope.launch { snackbarHostState.showSnackbar("Exam added: $fullName") }
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
            ) {
                Text("Add Exam", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
