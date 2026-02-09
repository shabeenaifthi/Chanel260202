package com.example.anew

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun HomeScreen(
    externalProducts: List<ExternalProduct>,
    isLoading: Boolean,
    onProductClick: (ProductItem) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onAddToWishlist: (ProductItem) -> Unit,
    onSystemInfoClick: () -> Unit,
    onSeeMoreClick: (ChanelSection) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(100.dp))
        }

        // --- API Data Section ---
        item {
            Text(
                text = "New Arrivals (API)",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.Black)
                }
            }
        } else if (externalProducts.isEmpty()) {
            item {
                Text("Connecting to store...", modifier = Modifier.padding(16.dp), color = Color.Gray)
            }
        } else {
            item {
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(1),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.height(320.dp)
                ) {
                    items(externalProducts) { product ->
                        val item = ProductItem(
                            name = product.name,
                            price = product.price,
                            imageUrl = product.imagePath
                        )
                        TrendingProductItem(
                            product = item,
                            onProductClick = { onProductClick(item) },
                            onAddToCart = { onAddToCart(item) }
                        )
                    }
                }
            }
        }

        // --- Static Trending Section ---
        item {
            Text(
                text = "Discover Trending",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        item {
            LazyHorizontalGrid(
                rows = GridCells.Fixed(1),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.height(320.dp)
            ) {
                items(trendingProducts) { product ->
                    TrendingProductItem(
                        product = product,
                        onProductClick = { onProductClick(product) },
                        onAddToCart = { onAddToCart(product) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = "Explore Our Collections",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        items(sections) { section ->
            SectionItem(section = section, onClick = { onSeeMoreClick(section) })
        }
        
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onSystemInfoClick, modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Text("System & Device Info")
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun TrendingProductItem(
    product: ProductItem,
    onProductClick: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable { onProductClick() }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (product.imageUrl != null) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.height(200.dp).fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(id = R.drawable.pre),
                    error = painterResource(id = R.drawable.pre)
                )
            } else {
                Image(
                    painter = painterResource(id = if (product.imageRes != 0) product.imageRes else R.drawable.pre),
                    contentDescription = product.name,
                    modifier = Modifier.height(200.dp).fillMaxWidth(),
                    contentScale = ContentScale.Crop
                )
            }
            Text(
                text = product.name,
                modifier = Modifier.padding(8.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "$${product.price}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Button(onClick = onAddToCart, modifier = Modifier.padding(8.dp)) {
                Text("Add to Bag")
            }
        }
    }
}

@Composable
fun SectionItem(section: ChanelSection, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = section.imageRes),
                contentDescription = section.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
            ) {
                Text(text = section.category, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(text = section.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onClick) {
                    Text(section.buttonText)
                }
            }
        }
    }
}
