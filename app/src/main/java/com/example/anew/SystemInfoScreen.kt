package com.example.anew

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemInfoScreen(
    onBack: () -> Unit,
    onProductClick: (ProductItem) -> Unit = {}
) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    
    // State for System Info
    var networkInfo by remember { mutableStateOf("Checking...") }
    var batteryStatus by remember { mutableStateOf("Checking...") }
    var ambientLight by remember { mutableStateOf("N/A") }
    var cameraInfo by remember { mutableStateOf("Checking...") }
    var ambientTemp by remember { mutableStateOf("N/A") }
    
    // Heart Rate States
    var heartRateValue by remember { mutableFloatStateOf(0f) }
    var heartRateStr by remember { mutableStateOf("Permission Required") }
    var heartRateStatus by remember { mutableStateOf("") }
    var isMockData by remember { mutableStateOf(false) }
    
    var tempMessage by remember { mutableStateOf("") }
    var recommendedProducts by remember { mutableStateOf<List<ProductItem>>(emptyList()) }
    var recommendationsTitle by remember { mutableStateOf("") }

    // Pulse animation synchronized with heart rate
    val infiniteTransition = rememberInfiniteTransition(label = "heartPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (heartRateValue > 0) (30000 / heartRateValue.coerceAtLeast(1f)).toInt() else 500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Wellness recommendations for heart rate > 100 BPM
    val wellnessRecommendations = listOf(
        ProductItem("SUBLIMAGE L'ESSENCE DE TEINT", R.drawable.slctu, 450.0),
        ProductItem("N°5 L'EAU", R.drawable.n_zero_five, 145.0),
        ProductItem("CHANCE EAU TENDRE", R.drawable.cefh, 135.0),
        ProductItem("HYDRA BEAUTY CAMELLIA WATER CREAM", R.drawable.hbms, 110.0)
    )

    // Heart Rate Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        heartRateStr = if (isGranted) "Waiting for data..." else "Permission Denied"
    }

    // Check permission on start
    LaunchedEffect(Unit) {
        val permission = Manifest.permission.BODY_SENSORS
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            heartRateStr = "Waiting for data..."
        } else {
            permissionLauncher.launch(permission)
        }
    }

    // Heart Rate Sensor Logic (with Mock Fallback for A54/A55)
    DisposableEffect(heartRateStr) {
        if (heartRateStr != "Permission Required" && heartRateStr != "Permission Denied") {
            val hrSensor = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)
            
            if (hrSensor != null) {
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        if (event.sensor.type == Sensor.TYPE_HEART_RATE) {
                            heartRateValue = event.values[0]
                            heartRateStr = "${heartRateValue.toInt()} BPM"
                            heartRateStatus = "Accuracy: ${event.accuracy}"
                        }
                    }
                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                }
                sensorManager.registerListener(listener, hrSensor, SensorManager.SENSOR_DELAY_NORMAL)
                onDispose { sensorManager.unregisterListener(listener) }
            } else {
                isMockData = true
                onDispose {}
            }
        } else {
            onDispose {}
        }
    }

    // UPDATED Mock Data Generator to show numbers going up and down through all colors
    if (isMockData) {
        LaunchedEffect(Unit) {
            heartRateStatus = "Demo Mode (Hardware Missing)"
            var currentBpm = 50f
            var increasing = true
            
            while (true) {
                heartRateValue = currentBpm
                heartRateStr = "${currentBpm.toInt()} BPM"
                
                // Logic to go up to 130 and down to 50
                if (increasing) {
                    currentBpm += 2f
                    if (currentBpm >= 130f) increasing = false
                } else {
                    currentBpm -= 2f
                    if (currentBpm <= 50f) increasing = true
                }
                
                delay(200) // Fast update for visual "live" effect
            }
        }
    }

    // Health Status Logic
    val (healthMessage, healthColor) = when {
        heartRateValue == 0f -> "" to Color.Gray
        heartRateValue < 60 -> "Resting heart rate" to Color(0xFF2196F3) // Blue
        heartRateValue <= 100 -> "Normal heart rate" to Color(0xFF4CAF50) // Green
        heartRateValue <= 120 -> "Slightly elevated" to Color(0xFFFF9800) // Orange
        else -> "Elevated - Consider relaxing" to Color(0xFFF44336) // Red
    }

    // Temperature recommendations
    val coldRecommendations = listOf(
        ProductItem("Sublimage La Crème (Texture Suprême)", R.drawable.slctu, 400.0),
        ProductItem("Huile de Jasmin", R.drawable.hdj, 120.0),
        ProductItem("Coco Noir", R.drawable.coco_noir, 160.0),
        ProductItem("Chanel N°5 (Eau de Parfum)", R.drawable.n_zero_five, 145.0),
        ProductItem("Coromandel (Les Exclusifs)", R.drawable.ch, 250.0),
        ProductItem("Égoïste (Original)", R.drawable.peeh, 110.0),
        ProductItem("Bleu de Chanel (Parfum)", R.drawable.blue_de, 125.0)
    )

    val hotRecommendations = listOf(
        ProductItem("Hydra Beauty Micro Sérum", R.drawable.hbms, 150.0),
        ProductItem("UV Essentiel (SPF 50)", R.drawable.ue, 60.0),
        ProductItem("Chance Eau Fraîche", R.drawable.cefh, 135.0),
        ProductItem("Cristalle Eau Verte", R.drawable.cevh, 115.0),
        ProductItem("Paris–Biarritz (Les Eaux)", R.drawable.pbh, 142.0),
        ProductItem("Allure Homme Sport Cologne", R.drawable.homme, 110.0),
        ProductItem("Bleu de Chanel (Eau de Toilette)", R.drawable.blue_de, 105.0)
    )

    // Real-time Network Connectivity
    DisposableEffect(Unit) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { updateNetworkStatus() }
            override fun onLost(network: Network) { updateNetworkStatus() }
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) { updateNetworkStatus() }
            private fun updateNetworkStatus() {
                val activeNetwork = connectivityManager.activeNetwork
                val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
                networkInfo = when {
                    capabilities == null -> "No Connection"
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WIFI Connected"
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular Connected"
                    else -> "Connected"
                }
            }
        }
        val request = NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
        connectivityManager.registerNetworkCallback(request, networkCallback)
        connectivityManager.activeNetwork?.let { networkCallback.onAvailable(it) }
        onDispose { connectivityManager.unregisterNetworkCallback(networkCallback) }
    }

    // Real-time Battery Status
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val pct = level * 100 / scale.toFloat()
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                batteryStatus = "${pct.toInt()}% ${if (isCharging) "(Charging)" else "(Discharging)"}"
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose { context.unregisterReceiver(receiver) }
    }

    // Real-time Ambient Light Sensor
    DisposableEffect(Unit) {
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) { ambientLight = "${event.values[0]} lx" }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (lightSensor != null) sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    // Real-time Ambient Temperature Sensor
    DisposableEffect(Unit) {
        val tempSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val celsius = event.values[0]
                val fahrenheit = (celsius * 9 / 5) + 32
                ambientTemp = "${String.format(Locale.US, "%.1f", fahrenheit)}°F"
                
                when {
                    fahrenheit < 64 -> {
                        tempMessage = " - It's too cold"
                        recommendedProducts = coldRecommendations
                        recommendationsTitle = "RECOMMENDED FOR COLD WEATHER"
                    }
                    fahrenheit > 77 -> {
                        tempMessage = " - It's too hot"
                        recommendedProducts = hotRecommendations
                        recommendationsTitle = "RECOMMENDED FOR HOT WEATHER"
                    }
                    else -> {
                        tempMessage = " - Room temperature"
                        recommendedProducts = if (heartRateValue > 100) wellnessRecommendations else emptyList()
                        recommendationsTitle = if (heartRateValue > 100) "RELAXATION & WELLNESS" else ""
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (tempSensor != null) sensorManager.registerListener(listener, tempSensor, SensorManager.SENSOR_DELAY_UI)
        else ambientTemp = "Sensor not available"
        onDispose { sensorManager.unregisterListener(listener) }
    }

    // Camera Sensor Info
    LaunchedEffect(Unit) {
        try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            cameraInfo = "${cameraManager.cameraIdList.size} Cameras Available"
        } catch (_: Exception) {}
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("DEVICE STATUS", letterSpacing = 2.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            item { StatusItem("NETWORK CONNECTIVITY", networkInfo) }
            item { StatusItem("REAL-TIME BATTERY STATUS", batteryStatus) }
            item { StatusItem("AMBIENT LIGHT SENSOR", ambientLight) }
            
            // DYNAMIC HEART RATE SECTION (CYCLES THROUGH 4 COLORS + LIVE UPDATING NUMBERS)
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Heart Rate",
                            tint = if (heartRateValue > 0) healthColor else Color.Gray,
                            modifier = Modifier
                                .size(24.dp)
                                .scale(if (heartRateValue > 0) pulseScale else 1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "HEART RATE SENSOR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = heartRateStr, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    if (healthMessage.isNotEmpty()) {
                        Text(text = healthMessage, fontSize = 12.sp, color = healthColor, fontWeight = FontWeight.Bold)
                    }
                    if (heartRateStatus.isNotEmpty()) {
                        Text(text = heartRateStatus, fontSize = 11.sp, color = Color.Gray)
                    }
                    
                    // Show wellness recommendations if HR is high (> 100)
                    if (heartRateValue > 100) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "WELLNESS & RELAXATION RECOMMENDATIONS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = healthColor
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            items(wellnessRecommendations) { product ->
                                RecommendedProductItem(product, onProductClick)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }
            
            item {
                Column {
                    StatusItem("AMBIENT TEMPERATURE", "$ambientTemp$tempMessage")
                    
                    val displayProducts = if (heartRateValue > 100) emptyList() else recommendedProducts
                    val displayTitle = if (heartRateValue > 100) "" else recommendationsTitle

                    if (displayProducts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = displayTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            items(displayProducts) { product ->
                                RecommendedProductItem(product, onProductClick)
                            }
                        }
                    }
                }
            }

            item { StatusItem("CAMERA SENSORS", cameraInfo) }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun RecommendedProductItem(product: ProductItem, onClick: (ProductItem) -> Unit) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick(product) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = product.imageRes),
            contentDescription = product.name,
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = product.name,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2
        )
    }
}

@Composable
fun StatusItem(label: String, value: String) {
    Column {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = 0.5.dp)
    }
}
