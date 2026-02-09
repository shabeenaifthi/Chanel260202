package com.example.anew

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("SIGN IN", "REGISTER")
    var welcomeName by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    
    // Centralized API Client Usage
    val authService = remember { AuthService(ApiClient.apiService) }
    
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("CHANEL", letterSpacing = 4.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (welcomeName != null) {
            WelcomeView(
                name = welcomeName!!, 
                onStartShopping = onBack, 
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color.Black
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.Black)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            if (selectedTab == 0) {
                                SignInSection(
                                    onSignIn = { email, pass ->
                                        scope.launch {
                                            isLoading = true
                                            Log.i("LoginScreen", "🔥 Attempting Firebase Login...")
                                            // 1. Attempt Firebase Login
                                            val result = authService.signInWithFirebase(email, pass)
                                            
                                            result.onSuccess { user ->
                                                Log.i("LoginScreen", "✅ Firebase Login Success: ${user.displayName}")
                                                welcomeName = user.displayName ?: user.email.substringBefore("@")
                                                isLoading = false
                                            }.onFailure { error ->
                                                Log.w("LoginScreen", "⚠️ Firebase Login Failed: ${error.message}. Trying Laravel fallback...")
                                                
                                                // 2. Fallback to Laravel Login
                                                val laravelResult = authService.signIn(email, pass)
                                                laravelResult.onSuccess { user ->
                                                    Log.i("LoginScreen", "✅ Laravel Fallback Success")
                                                    welcomeName = user.displayName
                                                    isLoading = false
                                                }.onFailure { lError ->
                                                    Log.e("LoginScreen", "❌ All Login Methods Failed: ${lError.message}")
                                                    isLoading = false
                                                    Toast.makeText(context, "Login Failed: ${lError.localizedMessage}", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        }
                                    },
                                    onForgotPassword = { showForgotPasswordDialog = true }
                                )
                            } else {
                                RegisterSection(
                                    onRegister = { email, pass, name ->
                                        scope.launch {
                                            isLoading = true
                                            // Registering via Laravel
                                            val result = authService.signUp(email, pass, name)
                                            result.onSuccess { 
                                                welcomeName = name
                                                isLoading = false
                                            }.onFailure { error ->
                                                isLoading = false
                                                Toast.makeText(context, "Registration Failed: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(48.dp))
                            LoginFooterSection()
                        }
                    }
                }
            }
        }
        
        if (showForgotPasswordDialog) {
            ForgotPasswordDialog(
                onDismiss = { showForgotPasswordDialog = false },
                onReset = { email ->
                    scope.launch {
                        Toast.makeText(context, "Reset functionality currently local only", Toast.LENGTH_SHORT).show()
                        showForgotPasswordDialog = false
                    }
                }
            )
        }
    }
}

@Composable
fun ForgotPasswordDialog(onDismiss: () -> Unit, onReset: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset Password", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Enter your email address to receive a password reset link.")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RectangleShape
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onReset(email) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                shape = RectangleShape
            ) {
                Text("SEND RESET LINK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = Color.Black)
            }
        }
    )
}

@Composable
fun WelcomeView(name: String, onStartShopping: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "WELCOME TO CHANEL",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = name.uppercase(),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onStartShopping,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("START SHOPPING", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SignInSection(onSignIn: (String, String) -> Unit, onForgotPassword: () -> Unit) {
    var email by remember { mutableStateOf("shabeenaifthi@gmail.com") }
    var password by remember { mutableStateOf("12345678") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Create a global CHANEL account to manage your personal information, benefit from a more personalized experience internationally and enjoy faster online checkout.",
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { 
                email = it
                if (it.isNotEmpty()) emailError = null
            },
            label = { Text("Email address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            isError = emailError != null,
            supportingText = {
                if (emailError != null) {
                    Text(text = emailError!!, color = MaterialTheme.colorScheme.error)
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { 
                password = it
                if (it.isNotEmpty()) passwordError = null
            },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            isError = passwordError != null,
            supportingText = {
                if (passwordError != null) {
                    Text(text = passwordError!!, color = MaterialTheme.colorScheme.error)
                }
            }
        )
        
        Text(
            text = "Forgotten your password?",
            modifier = Modifier
                .padding(vertical = 16.dp)
                .clickable { onForgotPassword() },
            fontSize = 12.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )

        Button(
            onClick = { 
                var hasError = false
                if (email.isEmpty()) {
                    emailError = "Field can't be empty"
                    hasError = true
                }
                if (password.isEmpty()) {
                    passwordError = "Field can't be empty"
                    hasError = true
                }
                if (!hasError) onSignIn(email, password) 
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("SIGN IN", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterSection(onRegister: (String, String, String) -> Unit) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    var firstNameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = firstName,
            onValueChange = { 
                firstName = it
                if (it.isNotEmpty()) firstNameError = null
            },
            label = { Text("First Name") },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            isError = firstNameError != null,
            supportingText = {
                if (firstNameError != null) {
                    Text(text = firstNameError!!, color = MaterialTheme.colorScheme.error)
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Last Name") },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { 
                email = it
                if (it.isNotEmpty()) emailError = null
            },
            label = { Text("Email address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            isError = emailError != null,
            supportingText = {
                if (emailError != null) {
                    Text(text = emailError!!, color = MaterialTheme.colorScheme.error)
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { 
                password = it
                if (it.isNotEmpty()) passwordError = null
            },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            isError = passwordError != null,
            supportingText = {
                if (passwordError != null) {
                    Text(text = passwordError!!, color = MaterialTheme.colorScheme.error)
                }
            }
        )
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                var hasError = false
                if (firstName.isEmpty()) {
                    firstNameError = "Field can't be empty"
                    hasError = true
                }
                
                if (email.isEmpty()) {
                    emailError = "Field can't be empty"
                    hasError = true
                } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    emailError = "Invalid email format"
                    hasError = true
                }
                
                if (password.isEmpty()) {
                    passwordError = "Field can't be empty"
                    hasError = true
                } else if (password.length < 6) {
                    passwordError = "Password must be at least 6 characters"
                    hasError = true
                }
                
                if (!hasError) {
                    onRegister(email, password, "$firstName $lastName")
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("REGISTER", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LoginFooterSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
        Spacer(modifier = Modifier.height(32.dp))
        Text("CONTACT AN ADVISOR", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(
            text = "CHANEL Client Care is available to answer all your questions.",
            fontSize = 12.sp,
            color = Color.Gray,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text("FIND A STORE", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        TextField(
            value = "",
            onValueChange = {},
            placeholder = { Text("City or zip code", fontSize = 12.sp) },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) }
        )
    }
}
