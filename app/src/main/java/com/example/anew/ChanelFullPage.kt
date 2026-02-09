package com.example.anew

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun ChanelFullPage(
    externalProducts: List<ExternalProduct>,
    isLoading: Boolean,
    onProductClick: (ProductItem) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onAddToWishlist: (ProductItem) -> Unit,
    onSystemInfoClick: () -> Unit,
    onSeeMoreClick: (ChanelSection) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.White),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Hero Section
        item {
            Box(modifier = Modifier.fillMaxWidth().height(650.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.sig),
                    contentDescription = "Hero Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
                                startY = 300f
                            )
                        )
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 60.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CHANEL",
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "CRUISE 2025/26 COLLECTION",
                        color = Color.White,
                        fontSize = 14.sp,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { onSeeMoreClick(sections.last()) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RectangleShape,
                        modifier = Modifier.width(200.dp)
                    ) {
                        Text("EXPLORE", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Horizontal Scrollable List for API Products
        item {
            Column(modifier = Modifier.padding(top = 32.dp)) {
                Text(
                    text = "NEW ARRIVALS",
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
                
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.Black)
                    }
                } else if (externalProducts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        externalProducts.forEach { ext ->
                            val item = ProductItem(
                                name = ext.name,
                                price = 122.0, // Setting price to $122 as requested
                                imageUrl = ext.imagePath
                            )
                            HomeProductItem(item, onProductClick, onAddToCart, onAddToWishlist)
                        }
                    }
                } else {
                    Text(
                        "Collection update in progress...",
                        modifier = Modifier.padding(24.dp),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Static Trending Section
        item {
            Column(modifier = Modifier.padding(vertical = 32.dp)) {
                Text(
                    text = "TRENDING NOW",
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    trendingProducts.forEach { product ->
                        HomeProductItem(product, onProductClick, onAddToCart, onAddToWishlist)
                    }
                }
            }
        }

        // Category Sections
        items(sections) { section ->
            HomeCategorySection(section, onSeeMoreClick)
        }

        // System Info Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .background(Color(0xFFF5F5F5))
                    .clickable { onSystemInfoClick() }
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("DEVICE COMPATIBILITY", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("View system and hardware information", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
        
        // Footer Section
        item {
            ChanelFooter()
        }
    }
}

@Composable
fun HomeProductItem(
    product: ProductItem, 
    onProductClick: (ProductItem) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onAddToWishlist: (ProductItem) -> Unit
) {
    Column(
        modifier = Modifier
            .width(180.dp)
            .clickable { onProductClick(product) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.aspectRatio(0.8f).fillMaxWidth()) {
            if (product.imageUrl != null) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(id = R.drawable.pre),
                    error = painterResource(id = R.drawable.pre)
                )
            } else {
                Image(
                    painter = painterResource(id = if (product.imageRes != 0) product.imageRes else R.drawable.pre),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
            
            // Wishlist Heart Icon
            IconButton(
                onClick = { onAddToWishlist(product) },
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "Add to Wishlist",
                    tint = Color.Black
                )
            }
        }
        
        // --- ADDED PRICE UNDER PRODUCT IMAGE ---
        Text(
            text = "$%.2f".format(product.price),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(top = 8.dp)
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = product.name.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.height(30.dp),
            lineHeight = 14.sp,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        // Add to Bag Button
        Button(
            onClick = { onAddToCart(product) },
            modifier = Modifier.fillMaxWidth().height(36.dp),
            shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("ADD TO BAG", fontSize = 10.sp, color = Color.White)
        }
    }
}

@Composable
fun HomeCategorySection(section: ChanelSection, onClick: (ChanelSection) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = section.imageRes),
            contentDescription = section.title,
            modifier = Modifier.fillMaxWidth().height(450.dp).padding(horizontal = 16.dp).clickable { onClick(section) },
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = section.category, fontSize = 10.sp, color = Color.Gray, letterSpacing = 2.sp)
        Text(
            text = section.title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        TextButton(onClick = { onClick(section) }) {
            Text(section.buttonText, color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
        }
    }
}
