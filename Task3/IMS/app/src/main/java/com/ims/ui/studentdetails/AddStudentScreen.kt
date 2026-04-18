package com.ims.ui.studentdetails

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.data.model.Student
import com.ims.ui.theme.PrimaryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(
    studentId: String?,
    viewModel: StudentViewModel,
    onNavigateBack: () -> Unit
) {
    val isEdit = studentId != null
    val existingStudent by if (isEdit) viewModel.getStudentById(studentId!!).collectAsState(initial = null) else remember { mutableStateOf(null) }

    var name by remember(existingStudent) { mutableStateOf(existingStudent?.name ?: "") }
    var email by remember(existingStudent) { mutableStateOf(existingStudent?.email ?: "") }
    var phone by remember(existingStudent) { mutableStateOf(existingStudent?.phone ?: "") }
    var batch by remember(existingStudent) { mutableStateOf(existingStudent?.batch ?: "Batch A") }
    var category by remember(existingStudent) { mutableStateOf(existingStudent?.category ?: "General") }
    var guardianName by remember(existingStudent) { mutableStateOf(existingStudent?.guardianName ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Student" else "Add Student", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Personal Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryColor)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Academic Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryColor)
            OutlinedTextField(value = batch, onValueChange = { batch = it }, label = { Text("Batch") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Guardian Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryColor)
            OutlinedTextField(value = guardianName, onValueChange = { guardianName = it }, label = { Text("Guardian Name") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val id = existingStudent?.id ?: "IMS-2025-${System.currentTimeMillis().toString().takeLast(3)}"
                    val newStudent = Student(
                        id = id,
                        name = name,
                        email = email,
                        batch = batch,
                        category = category,
                        guardianName = guardianName,
                        phone = phone,
                        isActive = existingStudent?.isActive ?: true
                    )
                    viewModel.saveStudent(newStudent)
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
            ) {
                Text(if (isEdit) "Save Changes" else "Save Student")
            }
        }
    }
}
