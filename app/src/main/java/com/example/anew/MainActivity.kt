package com.example.anew

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.anew.ui.theme.NewTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // INITIALIZE TOKEN MANAGER: Ensures user stays logged in
        TokenManager.init(this)
        
        setContent {
            NewTheme {
                val viewModel: ChanelViewModel = viewModel()
                val cartItems by viewModel.cartItems.collectAsState()
                val wishlistItems by viewModel.wishlistItems.collectAsState()
                val checkoutData by viewModel.checkoutData.collectAsState()
                
                val navController = rememberNavController()
                val context = LocalContext.current

                DisposableEffect(Unit) {
                    val batteryReceiver = object : BroadcastReceiver() {
                        override fun onReceive(context: Context, intent: Intent) {
                            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                            val batteryPct = level * 100 / scale.toFloat()
                            if (batteryPct <= 20 && batteryPct > 0) {
                                Toast.makeText(context, "Enough shopping your battery is low (${batteryPct.toInt()}%)", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                    context.registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                    onDispose { context.unregisterReceiver(batteryReceiver) }
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            val items = listOf(
                                Triple("home", "HOME", Icons.Default.Home),
                                Triple("collection", "SHOP", Icons.Default.Menu),
                                Triple("wishlist", "WISHLIST", Icons.Default.Favorite),
                                Triple("cart", "BAG", Icons.Default.ShoppingCart)
                            )
                            items.forEach { (route, label, icon) ->
                                val isSelected = currentDestination?.hierarchy?.any { it.route == route } == true
                                val activeColor = Color(0xFF8B7500)
                                
                                NavigationBarItem(
                                    icon = { 
                                        Icon(
                                            imageVector = icon, 
                                            contentDescription = label,
                                            tint = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        ) 
                                    },
                                    label = { 
                                        Text(
                                            text = label, 
                                            fontSize = 10.sp, 
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        ) 
                                    },
                                    selected = isSelected,
                                    onClick = {
                                        navController.navigate(route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController, 
                        startDestination = "home",
                        modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        composable("home") {
                            Box(modifier = Modifier.fillMaxSize()) {
                                ChanelFullPage(
                                    onProductClick = { product -> navController.navigate("product/${product.name}") },
                                    onAddToCart = { viewModel.addToCart(it) },
                                    onAddToWishlist = { product ->
                                        viewModel.addToWishlist(product)
                                        navController.navigate("wishlist")
                                    },
                                    onSystemInfoClick = { navController.navigate("system_info") },
                                    onSeeMoreClick = { navController.navigate("collection") }
                                )
                                ChanelTopBar(
                                    onSearchClick = { navController.navigate("search") },
                                    onProfileClick = { navController.navigate("profile") },
                                    onLoginClick = { navController.navigate("login") }
                                )
                            }
                        }
                        composable("collection") {
                            CollectionScreen(
                                onBack = { navController.popBackStack() },
                                onProductClick = { product -> navController.navigate("product/${product.name}") }
                            )
                        }
                        composable("system_info") {
                            SystemInfoScreen(onBack = { navController.popBackStack() })
                        }
                        composable("search") {
                            SearchScreen(
                                onProductClick = { product -> navController.navigate("product/${product.name}") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("login") { LoginScreen(onBack = { navController.popBackStack() }) }
                        composable("profile") { ProfileScreen(onBack = { navController.popBackStack() }) }
                        composable(
                            route = "product/{productName}",
                            arguments = listOf(navArgument("productName") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val productName = backStackEntry.arguments?.getString("productName")
                            ProductDetailScreen(
                                productName = productName,
                                onBack = { navController.popBackStack() },
                                onAddToCart = { product ->
                                    viewModel.addToCart(product)
                                    navController.navigate("cart")
                                }
                            )
                        }
                        composable("cart") {
                            CartScreen(
                                cartItems = cartItems,
                                onBack = { navController.popBackStack() },
                                onUpdateQuantity = { product, delta -> viewModel.updateQuantity(product, delta) },
                                onCheckout = { d, w, g, m, s ->
                                    viewModel.setCheckoutInfo(CheckoutData(d, w, g, m, s))
                                    navController.navigate("checkout")
                                },
                                onWishlistClick = { navController.navigate("wishlist") },
                                onAddToWishlist = { product -> viewModel.moveToWishlist(product) }
                            )
                        }
                        composable("wishlist") {
                            WishlistScreen(
                                wishlistItems = wishlistItems,
                                onBack = { navController.popBackStack() },
                                onRemoveFromWishlist = { product -> viewModel.removeFromWishlist(product) },
                                onAddToCart = { product ->
                                    viewModel.addToCart(product)
                                    viewModel.removeFromWishlist(product)
                                    navController.navigate("cart")
                                }
                            )
                        }
                        composable("checkout") {
                            checkoutData?.let { data ->
                                CheckoutScreen(
                                    cartItems = cartItems,
                                    deliveryMethod = data.deliveryMethod,
                                    wrappingOption = data.wrappingOption,
                                    giftOption = data.giftOption,
                                    giftMessage = data.giftMessage,
                                    samplesOption = data.samplesOption,
                                    onBack = { navController.popBackStack() },
                                    onCheckout = {
                                        viewModel.clearCart()
                                        navController.navigate("home") { popUpTo("home") { inclusive = true } }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChanelTopBar(
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "CHANEL",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.Center)
                )

                Row(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onSearchClick, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onProfileClick, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.Settings, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onLoginClick, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.Person, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ChanelFullPage(
    onProductClick: (ProductItem) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onAddToWishlist: (ProductItem) -> Unit,
    onSystemInfoClick: () -> Unit,
    onSeeMoreClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        items(sections) { section -> HeroSection(section, onSeeMoreClick) }
        item {
            Text(
                text = "TRENDING NOW",
                modifier = Modifier.padding(start = 16.dp, top = 32.dp, bottom = 16.dp),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            HorizontalProductList(trendingProducts, onProductClick, onAddToCart, onAddToWishlist)
        }
        
        // INTERACTIVE PARALLAX SECTION
        item {
            InteractiveParallaxSection()
        }

        item { MenuAccordion("CONTACT AN ADVISOR", onClick = {}) }
        item { MenuAccordion("FIND A STORE", onClick = {}) }
        item { MenuAccordion("DEVICE STATUS", onClick = onSystemInfoClick) }
        item { NewsletterSection() }
        item { BlackFooterSection() }
    }
}

@Composable
fun InteractiveParallaxSection() {
    val context = LocalContext.current
    var roll by remember { mutableStateOf(0f) }
    var pitch by remember { mutableStateOf(0f) }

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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "DISCOVER THE 3D ESSENCE",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            contentAlignment = Alignment.Center
        ) {
            // Background Layer (Moves opposite)
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .offset { IntOffset((roll * -1.5f).roundToInt(), (pitch * -1.5f).roundToInt()) }
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), CircleShape)
            )

            // 3D Liquid Perfume Bottle
            Image(
                painter = painterResource(id = R.drawable.pre), // Using N°5 as the signature bottle
                contentDescription = "Parallax Bottle",
                modifier = Modifier
                    .size(280.dp)
                    .offset { IntOffset((roll * 2.5f).roundToInt(), (pitch * 2.5f).roundToInt()) }
                    .graphicsLayer {
                        rotationY = roll * 0.6f
                        rotationX = pitch * -0.6f
                    },
                contentScale = ContentScale.Fit
            )
        }
        
        Text(
            text = "CHANEL N°5",
            fontSize = 18.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 4.sp,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = "Move your device to experience the flow",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun HorizontalProductList(
    products: List<ProductItem>,
    onProductClick: (ProductItem) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onAddToWishlist: (ProductItem) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
    ) {
        items(products) { product ->
            val scope = rememberCoroutineScope()
            val scale = remember { Animatable(1f) }
            Column(
                modifier = Modifier.width(160.dp).clickable { onProductClick(product) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(160.dp, 200.dp)) {
                    Image(painter = painterResource(id = product.imageRes), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    IconButton(
                        onClick = {
                            scope.launch {
                                scale.animateTo(1.5f, tween(100, easing = LinearEasing))
                                scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
                                onAddToWishlist(product)
                            }
                        },
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Outlined.FavoriteBorder, contentDescription = "Wishlist", modifier = Modifier.size(18.dp).scale(scale.value), tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(
                        onClick = { onAddToCart(product) },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).size(36.dp).background(MaterialTheme.colorScheme.primary, RectangleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add to Cart", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = product.name, fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            }
        }
    }
}

@Composable
fun HeroSection(section: ChanelSection, onSeeMoreClick: () -> Unit) {
    val context = LocalContext.current
    var roll by remember { mutableStateOf(0f) }
    var pitch by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                pitch += event.values[0] * 1.5f
                roll += event.values[1] * 1.5f
                pitch = pitch.coerceIn(-15f, 15f)
                roll = roll.coerceIn(-15f, 15f)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, gyroSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Box(modifier = Modifier.fillMaxWidth().height(750.dp)) {
        Image(
            painter = painterResource(id = section.imageRes), 
            contentDescription = null, 
            contentScale = ContentScale.Crop, 
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = roll * 0.3f
                    rotationX = pitch * -0.3f
                    scaleX = 1.1f
                    scaleY = 1.1f
                }
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(bottom = 80.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = section.category, color = Color.White, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Text(text = section.title, color = Color.White, fontSize = 24.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp), lineHeight = 32.sp)
            Button(onClick = onSeeMoreClick, shape = RectangleShape, colors = ButtonDefaults.buttonColors(containerColor = Color.White), modifier = Modifier.width(180.dp)) {
                Text(text = section.buttonText, color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MenuAccordion(title: String, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onBackground)
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
fun NewsletterSection() {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("NEWSLETTER", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "Subscribe to receive news from CHANEL", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Enter your email address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
        )
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun BlackFooterSection() {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).padding(24.dp)) {
        Text(text = "EXPLORE CHANEL.COM", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(24.dp))
        val links = listOf("Haute Couture", "Fashion", "High Jewelry", "Fine Jewelry", "Watches", "Eyewear", "Fragrance", "Makeup", "Skincare")
        links.forEach { link ->
            Text(text = link, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(vertical = 10.dp), fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}
