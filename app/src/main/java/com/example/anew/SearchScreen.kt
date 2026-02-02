package com.example.anew

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onProductClick: (ProductItem) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    
    // Combine all products from trending, fragrance, and skincare for searching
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

    val filteredProducts = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            allSearchableProducts.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("SEARCH", letterSpacing = 2.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (searchQuery.isNotEmpty() && filteredProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No products found for \"$searchQuery\"", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredProducts) { product ->
                        SearchProductItem(product = product, onClick = { onProductClick(product) })
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    }
                }
            }
        }
    }
}

@Composable
fun SearchProductItem(product: ProductItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = product.imageRes),
            contentDescription = null,
            modifier = Modifier.size(60.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = product.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "$${"%.2f".format(product.price)}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
