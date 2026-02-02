package com.example.anew

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    onBack: () -> Unit,
    onProductClick: (ProductItem) -> Unit,
    viewModel: ChanelViewModel = viewModel()
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("ALL", "FRAGRANCE", "SKINCARE")

    var selectedFragranceTabIndex by remember { mutableIntStateOf(0) }
    val fragranceTabs = listOf("WOMEN", "MEN")

    // Categorized Fragrance Data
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

    val currentProducts = when (selectedTabIndex) {
        0 -> trendingProducts + womenFragrances + menFragrances + skincareProducts
        1 -> if (selectedFragranceTabIndex == 0) womenFragrances else menFragrances
        else -> skincareProducts
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ROUGE NOIR", letterSpacing = 2.sp, fontWeight = FontWeight.Bold) },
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
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                letterSpacing = 1.sp
                            )
                        }
                    )
                }
            }

            if (selectedTabIndex == 1) {
                TabRow(
                    selectedTabIndex = selectedFragranceTabIndex,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedFragranceTabIndex]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    fragranceTabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedFragranceTabIndex == index,
                            onClick = { selectedFragranceTabIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = if (selectedFragranceTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                    letterSpacing = 1.sp
                                )
                            }
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(currentProducts) { index, product ->
                    val horizontalPadding = if (index % 2 == 0) {
                        PaddingValues(start = 16.dp, end = 8.dp)
                    } else {
                        PaddingValues(start = 8.dp, end = 16.dp)
                    }
                    Box(modifier = Modifier.padding(horizontalPadding)) {
                        CollectionProductItem(product = product, onClick = { onProductClick(product) })
                    }
                }
                
                item(span = { GridItemSpan(2) }) {
                    Column {
                        Spacer(modifier = Modifier.height(32.dp))
                        BlackFooterSection()
                    }
                }
            }
        }
    }
}

@Composable
fun CollectionProductItem(product: ProductItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopStart) {
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = null,
                modifier = Modifier
                    .aspectRatio(0.8f)
                    .fillMaxWidth(),
                contentScale = ContentScale.Crop
            )
            
            product.gender?.let { gender ->
                Surface(
                    color = Color.LightGray.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = gender,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = product.name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            modifier = Modifier.height(32.dp),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "$${"%.2f".format(product.price)}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
