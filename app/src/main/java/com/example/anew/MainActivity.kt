package com.example.anew

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenManager.init(this)
        enableEdgeToEdge()
        setContent {
            NewTheme {
                val navController = rememberNavController()
                val viewModel: ChanelViewModel = viewModel()
                val cartItems by viewModel.cartItems.collectAsState()
                val wishlistItems by viewModel.wishlistItems.collectAsState()
                val checkoutData by viewModel.checkoutData.collectAsState()

                val context = androidx.compose.ui.platform.LocalContext.current
                DisposableEffect(Unit) {
                    val batteryReceiver = object : BroadcastReceiver() {
                        override fun onReceive(context: Context?, intent: Intent?) {
                            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                            val batteryPct = level * 100 / scale.toFloat()
                            if (batteryPct < 15) {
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
                                    externalProducts = viewModel.externalProducts,
                                    isLoading = viewModel.isLoadingProducts,
                                    onProductClick = { product -> navController.navigate("product/${product.name}") },
                                    onAddToCart = { viewModel.addToCart(it) },
                                    onAddToWishlist = { product ->
                                        viewModel.addToWishlist(product)
                                        navController.navigate("wishlist")
                                    },
                                    onSystemInfoClick = { navController.navigate("system_info") },
                                    onSeeMoreClick = { section ->
                                        when (section.title) {
                                            "COCO CRUSH" -> navController.navigate("gift_finder")
                                            "CHANCE EAU SPLENDIDE" -> navController.navigate("fragrance_splendid")
                                            else -> navController.navigate("collection")
                                        }
                                    }
                                )
                                ChanelTopBar(
                                    onSearchClick = { navController.navigate("search") },
                                    onProfileClick = { navController.navigate("profile") },
                                    onLoginClick = { navController.navigate("login") }
                                )
                            }
                        }
                        composable("gift_finder") {
                            GiftFinderScreen(onBack = { navController.popBackStack() })
                        }
                        composable("fragrance_splendid") {
                            FragranceSplendidScreen(
                                onClose = { navController.popBackStack() },
                                onAddToCart = { viewModel.addToCart(it) }
                            )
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
                                onCheckout = { d, w, g, m, s, samples ->
                                    viewModel.setCheckoutInfo(CheckoutData(d, w, g, m, s, samples))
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
                                    selectedSamples = data.selectedSamples,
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
                    IconButton(onClick = onSearchClick) { 
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onLoginClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Login",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
