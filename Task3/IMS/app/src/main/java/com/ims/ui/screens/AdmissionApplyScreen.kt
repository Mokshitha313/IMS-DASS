package com.ims.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ims.data.AppState
import com.ims.data.models.AdmissionApplication
import com.ims.ui.theme.IMSGreen
import com.ims.ui.theme.IMSGray
import com.ims.ui.theme.IMSLightGray
import com.ims.ui.theme.IMSNavy
import com.ims.ui.theme.IMSRed
import com.ims.ui.theme.IMSTextPrimary
import com.ims.ui.theme.IMSTextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionApplyScreen(navController: NavController) {
    val user = AppState.currentUser
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var submitted by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf(user?.name ?: "") }
    var dob by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var academicBackground by remember { mutableStateOf("") }

    var docs by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val pickDocsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        docs = uris
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Admission Form", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        }
    ) { padding ->
        if (submitted) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Done, contentDescription = null, tint = IMSGreen, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(12.dp))
                Text("Application submitted successfully", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IMSTextPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Your application has been sent to Admin for review.",
                    color = IMSTextSecondary,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(containerColor = IMSNavy),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Back", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Personal Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IMSTextPrimary)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Date of Birth *") },
                placeholder = { Text("e.g. 12 Feb 2006", color = IMSGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                minLines = 2
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Contact Phone *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            HorizontalDivider(color = IMSLightGray)

            Text("Academic Background", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IMSTextPrimary)
            OutlinedTextField(
                value = academicBackground,
                onValueChange = { academicBackground = it },
                label = { Text("Academic Info *") },
                placeholder = { Text("Previous school, board, scores, etc.", color = IMSGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                minLines = 3
            )

            HorizontalDivider(color = IMSLightGray)

            Text("Document Uploads", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IMSTextPrimary)
            Text(
                "Upload certificates, ID proof, and photo (PDF or images).",
                color = IMSTextSecondary,
                fontSize = 12.sp
            )
            Button(
                onClick = { pickDocsLauncher.launch(arrayOf("application/pdf", "image/*")) },
                colors = ButtonDefaults.buttonColors(containerColor = IMSNavy),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.AttachFile, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (docs.isEmpty()) "Select Documents" else "Replace Documents", color = Color.White)
            }
            if (docs.isNotEmpty()) {
                Text("${docs.size} document(s) selected", color = IMSTextSecondary, fontSize = 12.sp)
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (name.trim().isBlank() || dob.trim().isBlank() || address.trim().isBlank() ||
                        phone.trim().isBlank() || email.trim().isBlank() || academicBackground.trim().isBlank()
                    ) {
                        scope.launch { snackbarHostState.showSnackbar("Please fill all required fields (*)") }
                        return@Button
                    }
                    val app = AdmissionApplication(
                        applicationId = "APP-${System.currentTimeMillis()}",
                        applicantName = name.trim(),
                        dob = dob.trim(),
                        address = address.trim(),
                        contactPhone = phone.trim(),
                        applicantEmail = email.trim(),
                        academicBackground = academicBackground.trim(),
                        submittedAtMillis = System.currentTimeMillis(),
                        documentUris = docs.map { it.toString() }
                    )
                    AppState.admissionApplications.add(app)
                    AppState.postMessageToEmail(
                        email,
                        "Admission application submitted. Status: SUBMITTED."
                    )
                    submitted = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = IMSGreen),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Submit Application", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Text(
                "After submission, Admin will review and approve/reject your application.",
                color = IMSGray,
                fontSize = 11.sp
            )
        }
    }
}

