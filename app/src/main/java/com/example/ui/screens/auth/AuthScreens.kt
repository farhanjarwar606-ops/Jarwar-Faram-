package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanBorder
import com.example.ui.theme.CleanBorderStrong
import com.example.ui.theme.CleanChipBg
import com.example.ui.theme.CleanDebitRed
import com.example.ui.theme.CleanPrimary
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.CleanTextMuted
import com.example.ui.theme.CleanTextSub
import com.example.ui.theme.CleanTextTitle
import com.example.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgot: () -> Unit
) {
    var email by remember { mutableStateOf("zamindar@khata.farm") }
    var password by remember { mutableStateOf("zamindar123") }
    var passwordVisible by remember { mutableStateOf(false) }

    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CleanBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header Badge
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CleanChipBg)
                    .border(1.dp, CleanBorderStrong, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🌾", fontSize = 36.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ZAMINDAR KHATA",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CleanTextTitle,
                letterSpacing = 1.2.sp
            )
            Text(
                text = "Professional Farm Accounting & 50/50 Ledgers",
                fontSize = 12.sp,
                color = CleanTextMuted
            )

            Spacer(modifier = Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = BorderStroke(1.dp, CleanBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Sign In to Account",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextTitle
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        placeholder = { Text("zamindar@khata.farm") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = CleanTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CleanTextMuted) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = CleanTextMuted
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = errorMessage ?: "",
                            color = CleanDebitRed,
                            fontSize = 12.sp,
                            modifier = Modifier.testTag("login_error_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onNavigateToForgot) {
                            Text("Forgot Password?", fontSize = 12.sp, color = CleanPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            viewModel.login(email.trim(), password.trim())
                        },
                        enabled = email.isNotBlank() && password.isNotBlank() && !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_submit_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Don't have a Khata account?", fontSize = 13.sp, color = CleanTextMuted)
                TextButton(onClick = onNavigateToSignUp, modifier = Modifier.testTag("navigate_signup_button")) {
                    Text("Register Farm", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CleanPrimary)
                }
            }
        }
    }
}

@Composable
fun SignUpScreen(
    viewModel: AuthViewModel,
    onNavigateBackToLogin: () -> Unit
) {
    var farmName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var securityQuestion by remember { mutableStateOf("What is your village / chak name?") }
    var securityAnswer by remember { mutableStateOf("") }

    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CleanBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "REGISTER NEW FARM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = CleanTextSub
            )
            Text(
                text = "Create Zamindar Account",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = CleanTextTitle
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = BorderStroke(1.dp, CleanBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = farmName,
                        onValueChange = { farmName = it },
                        label = { Text("Farm / Estate Name *") },
                        placeholder = { Text("e.g. Dera Malik Farm Chak 45") },
                        leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, tint = CleanTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("signup_farm_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text("Zamindar / Owner Name *") },
                        placeholder = { Text("e.g. Malik Tariq") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = CleanTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("signup_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address *") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = CleanTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("signup_email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (Min 6 chars) *") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CleanTextMuted) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("signup_password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = securityAnswer,
                        onValueChange = { securityAnswer = it },
                        label = { Text("Security Recovery Answer *") },
                        placeholder = { Text("e.g. Chak 45/12-L") },
                        leadingIcon = { Icon(Icons.Default.QuestionAnswer, contentDescription = null, tint = CleanTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("signup_security_answer_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = errorMessage ?: "",
                            color = CleanDebitRed,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.signUp(
                                email = email.trim(),
                                pass = password.trim(),
                                name = ownerName.trim(),
                                farmName = farmName.trim(),
                                securityQ = securityQuestion,
                                securityA = securityAnswer.trim()
                            )
                        },
                        enabled = farmName.isNotBlank() && ownerName.isNotBlank() && email.isNotBlank() && password.length >= 6 && securityAnswer.isNotBlank() && !isLoading,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("signup_submit_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
                    ) {
                        Text("Create Farm Khata Account", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onNavigateBackToLogin) {
                Text("Already have an account? Sign In", fontSize = 13.sp, color = CleanPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var securityAnswer by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CleanBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = CleanTextTitle)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Password Recovery",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextTitle
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = BorderStroke(1.dp, CleanBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Reset Your Password",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextTitle
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Account Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("forgot_email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = securityAnswer,
                        onValueChange = { securityAnswer = it },
                        label = { Text("Security Answer (Village / Chak)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("forgot_security_answer_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password (Min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("forgot_new_password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = errorMessage ?: "", color = CleanDebitRed, fontSize = 12.sp)
                    }

                    if (!successMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(successMessage ?: "", color = CleanPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.recoverPassword(
                                email = email.trim(),
                                answer = securityAnswer.trim(),
                                newPass = newPassword.trim(),
                                onDone = {
                                    onNavigateBack()
                                }
                            )
                        },
                        enabled = email.isNotBlank() && securityAnswer.isNotBlank() && newPassword.length >= 6 && !isLoading,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("forgot_submit_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
                    ) {
                        Text("Reset & Set New Password", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AppLockPinScreen(
    viewModel: AuthViewModel,
    onUnlocked: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CleanBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CleanChipBg)
                    .border(1.dp, CleanBorderStrong, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = CleanPrimary, modifier = Modifier.size(36.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "ZAMINDAR KHATA LOCKED",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = CleanTextSub
            )
            Text(
                text = "Enter 4-Digit Security PIN",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = CleanTextTitle
            )

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = pin,
                onValueChange = {
                    if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                        pin = it
                        if (it.length == 4) {
                            viewModel.unlockApp(it) { success ->
                                if (success) {
                                    onUnlocked()
                                } else {
                                    error = "Incorrect PIN code. Try again."
                                }
                            }
                        }
                    }
                },
                label = { Text("4-Digit PIN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .width(220.dp)
                    .testTag("app_lock_pin_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )

            if (error.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(error, color = CleanDebitRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
