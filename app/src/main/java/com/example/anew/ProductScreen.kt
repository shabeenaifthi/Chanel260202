package com.example.anew

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productName: String?,
    onBack: () -> Unit,
    onAddToCart: (ProductItem) -> Unit
) {
    // We try to find the product in local static lists first
    val allSearchableProducts = remember {
        val menFragrances = listOf(
            ProductItem("Bleu de Chanel (Parfum)", R.drawable.blue_de, 125.0, "MEN"),
            ProductItem("Égoïste (Original)", R.drawable.peeh, 210.0, "MEN"),
            ProductItem("Platinum Égoïste", R.drawable.peh, 160.0, "MEN"),
            ProductItem("Bleu de Chanel (Eau de Parfum)", R.drawable.blue_de, 110.0, "MEN"),
            ProductItem("Bleu de Chanel (Eau de Toilette)", R.drawable.blue_de, 115.0, "MEN"),
            ProductItem("Allure Homme Sport Cologne", R.drawable.homme, 125.0, "MEN")
        )

        val womenFragrances = listOf(
            ProductItem("Chance Eau Fraîche", R.drawable.cefh, 145.0, "WOMEN"),
            ProductItem("Cristalle Eau Verte", R.drawable.cevh, 110.0, "WOMEN"),
            ProductItem("Paris–Biarritz (Les Eaux)", R.drawable.pbh, 135.0, "WOMEN"),
            ProductItem("Coco Mademoiselle (Eau de Parfum)", R.drawable.coco_manem, 105.0, "WOMEN"),
            ProductItem("Chance Eau Tendre", R.drawable.chance_eau_tendre, 150.0, "WOMEN"),
            ProductItem("Gabrielle Chanel Essence", R.drawable.gabrielle_chanel, 140.0, "WOMEN"),
            ProductItem("Coco Noir", R.drawable.coco_noir, 125.0, "WOMEN"),
            ProductItem("Chanel N°5 (Eau de Parfum)", R.drawable.n_zero_five, 145.0, "WOMEN"),
            ProductItem("Coromandel (Les Exclusifs)", R.drawable.ch, 105.0, "WOMEN"),
            ProductItem("Chance Eau Vive", R.drawable.cevh, 125.0, "WOMEN")
        )

        val skincareProducts = listOf(
            ProductItem("SUBLIMAGE LA CRÈME", R.drawable.sig, 400.0),
            ProductItem("HYDRA BEAUTY MICRO CRÈME", R.drawable.c_eight, 98.0),
            ProductItem("LE LIFT CRÈME", R.drawable.sig, 165.0),
            ProductItem("BLUE SERUM", R.drawable.le, 110.0),
            ProductItem("LA CRÈME MAIN", R.drawable.c_eight, 55.0),
            ProductItem("UV ESSENTIEL", R.drawable.sig, 60.0)
        )
        
        trendingProducts + menFragrances + womenFragrances + skincareProducts
    }

    // Since we don't have the external products here easily, 
    // we should ideally pass the whole ProductItem or use a shared state.
    // For now, let's fix the display if it's found.
    val product = allSearchableProducts.find { it.name == productName }
    
    var roll by remember { mutableStateOf(0f) }
    var pitch by remember { mutableStateOf(0f) }
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                pitch += event.values[0] * 2f
                roll += event.values[1] * 2f
                pitch = pitch.coerceIn(-20f, 20f)
                roll = roll.coerceIn(-20f, 20f)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, gyroSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "CHANEL", letterSpacing = 4.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            product?.let {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(280.dp)
                            .offset { IntOffset((roll * -1.5f).roundToInt(), (pitch * -1.5f).roundToInt()) }
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RectangleShape)
                    )

                    // Support for both drawable and web images
                    if (it.imageUrl != null) {
                        AsyncImage(
                            model = it.imageUrl,
                            contentDescription = it.name,
                            modifier = Modifier
                                .fillMaxSize()
                                .offset { IntOffset((roll * 2f).roundToInt(), (pitch * 2f).roundToInt()) }
                                .graphicsLayer {
                                    rotationY = roll * 0.5f
                                    rotationX = pitch * -0.5f
                                },
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Image(
                            painter = painterResource(id = it.imageRes),
                            contentDescription = it.name,
                            modifier = Modifier
                                .fillMaxSize()
                                .offset { IntOffset((roll * 2f).roundToInt(), (pitch * 2f).roundToInt()) }
                                .graphicsLayer {
                                    rotationY = roll * 0.5f
                                    rotationX = pitch * -0.5f
                                },
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = it.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$${it.price}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Experience the timeless essence of CHANEL. A masterfully crafted composition that moves with you.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { onAddToCart(it) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onBackground)
                ) {
                    Text("ADD TO BAG", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
