package com.ims.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Sms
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
import com.ims.data.models.AdmissionStatus
import com.ims.ui.theme.IMSGreen
import com.ims.ui.theme.IMSGray
import com.ims.ui.theme.IMSLightGray
import com.ims.ui.theme.IMSNavy
import com.ims.ui.theme.IMSRed
import com.ims.ui.theme.IMSTextPrimary
import com.ims.ui.theme.IMSTextSecondary
import com.ims.utils.SmsNotifier
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionsManagementScreen(navController: NavController) {
    var appsState by remember { mutableStateOf(AppState.admissionApplications.toList()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    var rejectDialogFor by remember { mutableStateOf<AdmissionApplication?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    var pendingSms: Pair<String, String>? by remember { mutableStateOf(null) } // (phone, message)
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val p = pendingSms
        pendingSms = null
        if (!granted || p == null) return@rememberLauncherForActivityResult
        val (phone, message) = p
        // reuse notifier but simplest: temporary student object is awkward; send directly:
        try {
            val smsManager = context.getSystemService(android.telephony.SmsManager::class.java)
            smsManager?.sendTextMessage(phone, null, message, null, null)
            scope.launch { snackbarHostState.showSnackbar("SMS sent") }
        } catch (e: Exception) {
            scope.launch { snackbarHostState.showSnackbar("Failed to send SMS: ${e.message}") }
        }
    }

    fun refresh() {
        appsState = AppState.admissionApplications.toList()
    }

    fun generateUsername(name: String): String {
        val base = name.trim().lowercase()
            .replace(Regex("[^a-z0-9]+"), ".")
            .trim('.')
            .ifBlank { "student" }
        return "${base}.${System.currentTimeMillis().toString().takeLast(4)}"
    }

    fun generatePassword(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"
        return (1..10).map { alphabet.random() }.joinToString("")
    }

    if (rejectDialogFor != null) {
        AlertDialog(
            onDismissRequest = { rejectDialogFor = null; rejectReason = "" },
            title = { Text("Reject Application", fontWeight = FontWeight.Bold, color = IMSNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Provide a reason for rejection (will be sent to the applicant).", color = IMSTextSecondary, fontSize = 12.sp)
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("Rejection reason *") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val app = rejectDialogFor ?: return@Button
                        if (rejectReason.trim().isBlank()) return@Button
                        val idx = AppState.admissionApplications.indexOfFirst { it.applicationId == app.applicationId }
                        if (idx >= 0) {
                            AppState.admissionApplications[idx] = app.copy(
                                status = AdmissionStatus.REJECTED,
                                reviewNote = rejectReason.trim()
                            )
                            AppState.postMessageToEmail(
                                app.applicantEmail,
                                "Admission rejected: ${rejectReason.trim()}"
                            )
                            if (app.contactPhone.isNotBlank()) {
                                val msg = "Admission rejected: ${rejectReason.trim()}"
                                if (SmsNotifier.canSendSms(context)) {
                                    try {
                                        val smsManager = context.getSystemService(android.telephony.SmsManager::class.java)
                                        smsManager?.sendTextMessage(app.contactPhone, null, msg, null, null)
                                    } catch (_: Exception) { }
                                } else {
                                    pendingSms = app.contactPhone to msg
                                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                                }
                            }
                            scope.launch { snackbarHostState.showSnackbar("Rejected: ${app.applicantName}") }
                            refresh()
                        }
                        rejectDialogFor = null
                        rejectReason = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IMSRed)
                ) { Text("Reject", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { rejectDialogFor = null; rejectReason = "" }) {
                    Text("Cancel", color = IMSGray)
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Admissions", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IMSNavy)
            )
        }
    ) { padding ->
        val list = appsState.sortedByDescending { it.submittedAtMillis }
        if (list.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No admission applications yet", color = IMSGray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list) { app ->
                    val statusColor = when (app.status) {
                        AdmissionStatus.SUBMITTED -> Color(0xFF1565C0)
                        AdmissionStatus.APPROVED -> IMSGreen
                        AdmissionStatus.REJECTED -> IMSRed
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.applicantName, fontWeight = FontWeight.Bold, color = IMSTextPrimary)
                                    Text(app.applicantEmail, color = IMSTextSecondary, fontSize = 12.sp)
                                    Text(app.contactPhone, color = IMSGray, fontSize = 12.sp)
                                }
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = statusColor.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        app.status.name,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text("DOB: ${app.dob}", color = IMSTextSecondary, fontSize = 12.sp)
                            Text("Address: ${app.address}", color = IMSTextSecondary, fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("Academic: ${app.academicBackground}", color = IMSTextSecondary, fontSize = 12.sp)
                            Text("Documents: ${app.documentUris.size}", color = IMSGray, fontSize = 12.sp)

                            if (app.reviewNote.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text("Note: ${app.reviewNote}", color = IMSGray, fontSize = 12.sp)
                            }

                            if (app.generatedUsername.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text("Username: ${app.generatedUsername}", color = IMSTextSecondary, fontSize = 12.sp)
                                Text("Password: ${app.generatedPassword}", color = IMSTextSecondary, fontSize = 12.sp)
                            }

                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = IMSLightGray)
                            Spacer(Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (app.status == AdmissionStatus.SUBMITTED) {
                                    TextButton(
                                        onClick = {
                                            val idx = AppState.admissionApplications.indexOfFirst { it.applicationId == app.applicationId }
                                            if (idx >= 0) {
                                                val username = generateUsername(app.applicantName)
                                                val password = generatePassword()
                                                AppState.admissionApplications[idx] = app.copy(
                                                    status = AdmissionStatus.APPROVED,
                                                    reviewNote = "Approved",
                                                    generatedUsername = username,
                                                    generatedPassword = password
                                                )
                                                val msg = "Admission approved. Username: $username Password: $password"
                                                AppState.postMessageToEmail(app.applicantEmail, msg)
                                                if (app.contactPhone.isNotBlank()) {
                                                    if (SmsNotifier.canSendSms(context)) {
                                                        try {
                                                            val smsManager = context.getSystemService(android.telephony.SmsManager::class.java)
                                                            smsManager?.sendTextMessage(app.contactPhone, null, msg, null, null)
                                                        } catch (_: Exception) { }
                                                    } else {
                                                        pendingSms = app.contactPhone to msg
                                                        smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                                                    }
                                                }
                                                scope.launch { snackbarHostState.showSnackbar("Approved: ${app.applicantName}") }
                                                refresh()
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = IMSGreen, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Approve", color = IMSGreen, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(
                                        onClick = { rejectDialogFor = app }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = IMSRed, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Reject", color = IMSRed, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    // Allow admin to resend credentials/decision via SMS quickly
                                    if (app.contactPhone.isNotBlank()) {
                                        TextButton(
                                            onClick = {
                                                val msg = when (app.status) {
                                                    AdmissionStatus.APPROVED ->
                                                        "Admission approved. Username: ${app.generatedUsername} Password: ${app.generatedPassword}"
                                                    AdmissionStatus.REJECTED ->
                                                        "Admission rejected: ${app.reviewNote}"
                                                    else -> "Admission status: ${app.status}"
                                                }
                                                if (SmsNotifier.canSendSms(context)) {
                                                    try {
                                                        val smsManager = context.getSystemService(android.telephony.SmsManager::class.java)
                                                        smsManager?.sendTextMessage(app.contactPhone, null, msg, null, null)
                                                        scope.launch { snackbarHostState.showSnackbar("SMS sent") }
                                                    } catch (e: Exception) {
                                                        scope.launch { snackbarHostState.showSnackbar("Failed to send SMS: ${e.message}") }
                                                    }
                                                } else {
                                                    pendingSms = app.contactPhone to msg
                                                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Sms, contentDescription = null, tint = IMSNavy, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Send SMS", color = IMSNavy, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

