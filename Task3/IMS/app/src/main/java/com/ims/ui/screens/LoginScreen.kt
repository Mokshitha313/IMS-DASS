package com.ims.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.ims.data.AppState
import com.ims.data.models.User
import com.ims.data.models.UserRole
import com.ims.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Role login dialog state
    var showRoleDialog by remember { mutableStateOf(false) }
    var selectedRoleForDialog by remember { mutableStateOf(UserRole.TEACHER) }
    var roleDialogPassword by remember { mutableStateOf("") }
    var roleDialogPasswordVisible by remember { mutableStateOf(false) }
    var roleDialogError by remember { mutableStateOf("") }

    fun doLogin(user: User) {
        AppState.currentUser = user
        navController.navigate("dashboard") {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun attemptLogin() {
        if (email.isBlank() || password.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Please enter email and password") }
            return
        }
        val result = AppState.login(email.trim(), password.trim())
        if (result != null) {
            doLogin(result)
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Invalid credentials. Check email and password.")
            }
        }
    }

    // Role login dialog
    if (showRoleDialog) {
        Dialog(onDismissRequest = {
            showRoleDialog = false
            roleDialogPassword = ""
            roleDialogError = ""
        }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Login as ${selectedRoleForDialog.name.lowercase().replaceFirstChar { it.uppercase() }}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = IMSNavy
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Enter the password for this role:",
                        fontSize = 14.sp,
                        color = IMSTextSecondary
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = roleDialogPassword,
                        onValueChange = {
                            roleDialogPassword = it
                            roleDialogError = ""
                        },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        isError = roleDialogError.isNotEmpty(),
                        supportingText = if (roleDialogError.isNotEmpty()) {
                            { Text(roleDialogError, color = MaterialTheme.colorScheme.error) }
                        } else null,
                        visualTransformation = if (roleDialogPasswordVisible)
                            VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { roleDialogPasswordVisible = !roleDialogPasswordVisible }) {
                                Icon(
                                    imageVector = if (roleDialogPasswordVisible)
                                        Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = IMSGray
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = IMSTextPrimary,
                            unfocusedTextColor = IMSTextPrimary,
                            focusedBorderColor = IMSNavy,
                            unfocusedBorderColor = IMSGray,
                            cursorColor = IMSNavy
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showRoleDialog = false
                                roleDialogPassword = ""
                                roleDialogError = ""
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Cancel", color = IMSNavy)
                        }
                        Button(
                            onClick = {
                                val roleEmail = when (selectedRoleForDialog) {
                                    UserRole.ADMIN -> "admin@ims.edu"
                                    UserRole.TEACHER -> "teacher@ims.edu"
                                    UserRole.STUDENT -> "rahul@ims.edu"
                                }
                                val user = AppState.login(roleEmail, roleDialogPassword.trim())
                                if (user != null) {
                                    showRoleDialog = false
                                    roleDialogPassword = ""
                                    doLogin(user)
                                } else {
                                    roleDialogError = "Wrong password for this role"
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
                        ) {
                            Text("Login", color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    // Hint text
                    Text(
                        when (selectedRoleForDialog) {
                            UserRole.ADMIN -> "Hint: admin123"
                            UserRole.TEACHER -> "Hint: teacher123"
                            UserRole.STUDENT -> "Hint: student123"
                        },
                        fontSize = 11.sp,
                        color = IMSGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Top navy section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
                    .background(IMSNavy),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("IMS", color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Institute Management System",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 15.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(Modifier.height(32.dp))
                Text("Welcome Back", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = IMSNavy)
                Spacer(Modifier.height(8.dp))
                Text("Sign in to continue", fontSize = 14.sp, color = IMSTextSecondary)
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email", color = IMSGray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = IMSTextPrimary,
                        unfocusedTextColor = IMSTextPrimary,
                        focusedBorderColor = IMSNavy,
                        unfocusedBorderColor = IMSGray,
                        cursorColor = IMSNavy,
                        focusedLabelColor = IMSNavy,
                        unfocusedLabelColor = IMSGray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password", color = IMSGray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible)
                                    Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = IMSGray
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = IMSTextPrimary,
                        unfocusedTextColor = IMSTextPrimary,
                        focusedBorderColor = IMSNavy,
                        unfocusedBorderColor = IMSGray,
                        cursorColor = IMSNavy,
                        focusedLabelColor = IMSNavy,
                        unfocusedLabelColor = IMSGray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { attemptLogin() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IMSNavy)
                ) {
                    Text("Login", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = IMSLightGray)
                    Text("  OR login as  ", color = IMSGray, fontSize = 13.sp)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = IMSLightGray)
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(
                        "Admin" to UserRole.ADMIN,
                        "Teacher" to UserRole.TEACHER,
                        "Student" to UserRole.STUDENT
                    ).forEach { (label, role) ->
                        OutlinedButton(
                            onClick = {
                                selectedRoleForDialog = role
                                roleDialogPassword = ""
                                roleDialogError = ""
                                showRoleDialog = true
                            },
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, IMSNavy),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = IMSNavy)
                        ) {
                            Text(label, fontWeight = FontWeight.Medium, color = IMSNavy)
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
