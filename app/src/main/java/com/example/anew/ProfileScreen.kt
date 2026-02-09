package com.example.anew

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// Custom Luxury Colors - Light Brown Theme
val LightBrownBg = Color(0xFFD7CCC8)
val SoftBeige = Color(0xFFF5F5DC)
val DeepBrownText = Color(0xFF3E2723)
val PrimaryGold = Color(0xFFC5A059)
val AccentRed = Color(0xFFD32F2F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Connect to backend for profile using AuthService
    val authService = remember { AuthService(ApiClient.apiService) }
    val currentUser = authService.getCurrentUser()

    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var tempUri by remember { mutableStateOf<Uri?>(null) }
    var isEditing by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    
    // Logout State
    var isLoggingOut by remember { mutableStateOf(false) }

    // State for user info
    var name by remember { mutableStateOf(currentUser?.displayName ?: "Guest") }
    var email by remember { mutableStateOf(currentUser?.email ?: "") }
    var location by remember { mutableStateOf("Not specified") }

    // Launcher for Gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> if (uri != null) profileImageUri = uri }

    // Launcher for Camera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success -> if (success) profileImageUri = tempUri }

    // Camera Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            tempUri = createImageUri(context)
            tempUri?.let { cameraLauncher.launch(it) }
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(LightBrownBg)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Profile Settings", color = DeepBrownText, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = DeepBrownText)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))

                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(SoftBeige)
                                .border(2.dp, DeepBrownText.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileImageUri != null) {
                                Image(
                                    painter = rememberAsyncImagePainter(profileImageUri),
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.Person, null, modifier = Modifier.size(60.dp), tint = DeepBrownText.copy(alpha = 0.4f))
                            }
                        }
                        
                        if (isEditing) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGold)
                                    .border(2.dp, LightBrownBg, CircleShape)
                                    .clickable { showDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp), tint = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isEditing) {
                        Text(text = name, color = DeepBrownText, fontSize = 22.sp, fontWeight = FontWeight.Light, letterSpacing = 2.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    if (isEditing) {
                        Row(modifier = Modifier.clickable { showDialog = true }, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp), tint = PrimaryGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Change Photo", color = PrimaryGold, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }

                        if (profileImageUri != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.clickable { profileImageUri = null }, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp), tint = AccentRed)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Remove Photo", color = AccentRed, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    LuxuryInputField(label = "Display Name", value = name, onValueChange = { name = it }, readOnly = !isEditing)
                    Spacer(modifier = Modifier.height(20.dp))
                    LuxuryInputField(label = "Email", value = email, onValueChange = { email = it }, readOnly = !isEditing)
                    Spacer(modifier = Modifier.height(20.dp))
                    LuxuryInputField(label = "Location", value = location, onValueChange = { location = it }, readOnly = !isEditing)

                    Spacer(modifier = Modifier.height(40.dp))

                    Button(
                        onClick = { 
                            if (isEditing) {
                                // Persist changes to local state in AuthService
                                authService.updateLocalProfile(name, email)
                                isEditing = false
                                Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                            } else {
                                isEditing = true
                            }
                        },
                        enabled = !isLoggingOut,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBrownText)
                    ) {
                        Text(text = if (isEditing) "SAVE CHANGES" else "EDIT PROFILE", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    }

                    if (isEditing) {
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { showChangePasswordDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("CHANGE PASSWORD", color = DeepBrownText, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { 
                            scope.launch {
                                isLoggingOut = true
                                Log.i("ProfileScreen", "👋 Initiating backend logout...")
                                val result = authService.signOut()
                                isLoggingOut = false
                                if (result.isSuccess) {
                                    Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
                                    onBack()
                                } else {
                                    Toast.makeText(context, "Logout failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        enabled = !isLoggingOut,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AccentRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentRed)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isLoggingOut) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AccentRed, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isLoggingOut) "Logging out..." else "Log Out", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }

        // Image Picker Dialog
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Change Profile Picture", color = DeepBrownText, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        PhotoOptionItem(icon = Icons.Default.Add, label = "Take Photo", onClick = {
                            showDialog = false
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                tempUri = createImageUri(context)
                                tempUri?.let { cameraLauncher.launch(it) }
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        })
                        PhotoOptionItem(icon = Icons.Default.Face, label = "Choose from Gallery", onClick = {
                            showDialog = false; galleryLauncher.launch("image/*")
                        })
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) { Text("Cancel", color = DeepBrownText) }
                },
                containerColor = SoftBeige,
                shape = RoundedCornerShape(24.dp)
            )
        }

        // Change Password Dialog
        if (showChangePasswordDialog) {
            var newPassword by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showChangePasswordDialog = false },
                title = { Text("Change Password", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Enter your new password below.")
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("New Password") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RectangleShape
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newPassword.length >= 6) {
                                scope.launch {
                                    val result = authService.changePassword(newPassword)
                                    if (result.isSuccess) {
                                        Toast.makeText(context, "Password updated successfully", Toast.LENGTH_SHORT).show()
                                        showChangePasswordDialog = false
                                    } else {
                                        Toast.makeText(context, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            } else {
                                Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBrownText),
                        shape = RectangleShape
                    ) { Text("CONFIRM") }
                },
                dismissButton = {
                    TextButton(onClick = { showChangePasswordDialog = false }) { Text("CANCEL", color = Color.Black) }
                }
            )
        }
    }
}

@Composable
fun LuxuryInputField(label: String, value: String, onValueChange: (String) -> Unit, readOnly: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (readOnly) Color.Transparent else Color.White.copy(alpha = 0.3f))
            .border(1.dp, if (readOnly) Color.Transparent else DeepBrownText.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(text = label, color = DeepBrownText.copy(alpha = 0.5f), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(8.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            textStyle = TextStyle(color = if (readOnly) DeepBrownText.copy(alpha = 0.7f) else DeepBrownText, fontSize = 16.sp),
            modifier = Modifier.fillMaxWidth(),
            cursorBrush = SolidColor(PrimaryGold)
        )
    }
}

@Composable
fun PhotoOptionItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = PrimaryGold, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, color = DeepBrownText, fontSize = 16.sp)
    }
}

fun createImageUri(context: Context): Uri? {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val imageFileName = "JPEG_" + timeStamp + "_"
    val storageDir = context.cacheDir
    val imageFolder = File(storageDir, "images")
    if (!imageFolder.exists()) imageFolder.mkdirs()
    return try {
        val file = File.createTempFile(imageFileName, ".jpg", imageFolder)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (_: Exception) { null }
}
