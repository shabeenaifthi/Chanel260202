package com.example.anew

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import coil.compose.AsyncImage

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

    // Static Local Data
    val localWomenFragrances = listOf(
        ProductItem("N°5 EAU DE PARFUM", R.drawable.n_zero_five, 165.0, "WOMEN"),
        ProductItem("COCO MADEMOISELLE", R.drawable.coco_manem, 135.0, "WOMEN"),
        ProductItem("CHANCE EAU TENDRE", R.drawable.chance_eau_tendre, 115.0, "WOMEN"),
        ProductItem("GABRIELLE CHANEL ESSENCE", R.drawable.gabrielle_chanel, 140.0, "WOMEN"),
        ProductItem("CHANCE EAU FRAÎCHE", R.drawable.cefh, 115.0, "WOMEN"),
        ProductItem("COCO NOIR", R.drawable.coco_noir, 165.0, "WOMEN"),
        ProductItem("CRISTALLE EAU VERTE", R.drawable.cevh, 120.0, "WOMEN"),
        ProductItem("N°19 POUDRÉ", R.drawable.pre, 145.0, "WOMEN"),
        ProductItem("GARDÉNIA LES EXCLUSIFS", R.drawable.gardenia, 250.0, "WOMEN"),
        ProductItem("PARIS-BIARRITZ (Les Eaux )", R.drawable.pbh, 98.0, "WOMEN")
    )

    val localMenFragrances = listOf(
        ProductItem("BLEU DE CHANEL", R.drawable.blue_de, 125.0, "MEN"),
        ProductItem("ALLURE HOMME SPORT", R.drawable.homme, 110.0, "MEN"),
        ProductItem("PLATINUM ÉGOÏSTE", R.drawable.peh, 105.0, "MEN"),
        ProductItem("ÉGOÏSTE", R.drawable.peeh, 105.0, "MEN"),
        ProductItem("POUR MONSIEUR", R.drawable.pour, 115.0, "MEN"),
        ProductItem("ANTAEUS", R.drawable.pre, 120.0, "MEN")
    )

    val localSkincareProducts = listOf(
        ProductItem("SUBLIMAGE LA CREME", R.drawable.llc, 400.0),
        ProductItem("HYDRA BEAUTY MICRO CREME", R.drawable.p_two, 98.0),
        ProductItem("LE LIFT CREME", R.drawable.sub, 165.0),
        ProductItem("BLUE SERUE", R.drawable.slctu, 110.0),
        ProductItem("LA CREME MAIN", R.drawable.ss3, 55.0),
        ProductItem("UV ESSENTIEL", R.drawable.ue, 60.0)
    )

    // Fetch live data from ViewModel
    val externalProducts = viewModel.externalProducts
    val isLoading = viewModel.isLoadingProducts

    // Convert ExternalProduct to ProductItem for unified handling
    val convertedExternal = externalProducts.map { 
        ProductItem(
            name = it.name,
            price = it.price,
            imageUrl = it.imagePath,
            gender = if (it.description?.contains("WOMEN", true) == true) "WOMEN" else if (it.description?.contains("MEN", true) == true) "MEN" else null
        )
    }

    // Filtering logic combining local and external data
    val currentProducts = remember(selectedTabIndex, selectedFragranceTabIndex, convertedExternal) {
        when (selectedTabIndex) {
            0 -> convertedExternal + localWomenFragrances + localMenFragrances + localSkincareProducts
            1 -> {
                val isWomen = selectedFragranceTabIndex == 0
                val local = if (isWomen) localWomenFragrances else localMenFragrances
                val external = convertedExternal.filter { 
                    it.gender == (if (isWomen) "WOMEN" else "MEN")
                }
                external + local
            }
            else -> {
                val external = convertedExternal.filter { it.name.contains("CREME", true) || it.name.contains("SERUM", true) }
                external + localSkincareProducts
            }
        }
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
                containerColor = Color.White,
                contentColor = Color.Black,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = Color.Black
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
                    containerColor = Color.White.copy(alpha = 0.9f),
                    contentColor = Color.Black,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedFragranceTabIndex]),
                            color = Color.Black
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

            if (isLoading && convertedExternal.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.Black)
                }
            } else {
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
                            CollectionUnifiedProductItem(product = product, onClick = { onProductClick(product) })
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
}

@Composable
fun CollectionUnifiedProductItem(product: ProductItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopStart) {
            if (product.imageUrl != null) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .aspectRatio(0.8f)
                        .fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(id = R.drawable.chance_eau_tendre),
                    error = painterResource(id = R.drawable.chance_eau_tendre)
                )
            } else {
                Image(
                    painter = painterResource(id = if (product.imageRes != 0) product.imageRes else R.drawable.chance_eau_tendre),
                    contentDescription = product.name,
                    modifier = Modifier
                        .aspectRatio(0.8f)
                        .fillMaxWidth(),
                    contentScale = ContentScale.Crop
                )
            }
            
            product.gender?.let { gender ->
                Surface(
                    color = Color.Black.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = gender,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = product.name.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            letterSpacing = 1.sp,
            lineHeight = 16.sp,
            modifier = Modifier.height(32.dp),
            color = Color.Black
        )
        Text(
            text = "$${"%.2f".format(product.price)}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Light,
            color = Color.Gray
        )
    }
}

@Composable
fun BlackFooterSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CHANEL",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "EXPLORE CHANEL.COM",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(40.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FooterLinkItem("Fashion")
            FooterLinkItem("Fragrance")
            FooterLinkItem("Makeup")
        }
        Spacer(modifier = Modifier.height(60.dp))
        Text(
            text = "© CHANEL 2024",
            color = Color.DarkGray,
            fontSize = 10.sp
        )
    }
}

@Composable
fun FooterLinkItem(text: String) {
    Text(
        text = text.uppercase(),
        color = Color.LightGray,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    )
}
