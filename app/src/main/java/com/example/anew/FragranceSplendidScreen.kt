package com.example.anew

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import kotlin.math.absoluteValue

// Helper to avoid issues with internal lerp functions in Compose libraries
private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return (1 - fraction) * start + fraction * stop
}

@Composable
fun FragranceSplendidScreen(
    onClose: () -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    viewModel: ChanelViewModel = viewModel()
) {
    val lazyListState = rememberLazyListState()
    val infiniteTransition = rememberInfiniteTransition(label = "ribbon")
    val ribbonOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ribbonOffset"
    )

    // API Products from ViewModel
    val externalProducts = viewModel.externalProducts
    val isLoading = viewModel.isLoadingProducts

    // Parallax logic for Hero Section
    val heroScrollOffset by remember {
        derivedStateOf {
            if (lazyListState.firstVisibleItemIndex == 0) {
                lazyListState.firstVisibleItemScrollOffset
            } else {
                1000
            }
        }
    }
    val scrollProgress = (heroScrollOffset / 800f).coerceIn(0f, 1f)
    
    val bottleAnimationProgress by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            val bottleItem = visibleItems.find { it.key == "THE_BOTTLE_SECTION" }
            
            if (bottleItem != null) {
                val itemCenter = bottleItem.offset + (bottleItem.size / 2)
                val viewportCenter = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 2
                val distanceFromCenter = (itemCenter - viewportCenter).toFloat()
                (1f - (distanceFromCenter.absoluteValue / 400f)).coerceIn(0f, 1f)
            } else {
                0f
            }
        }
    }
    
    val designSectionAnimationProgress by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val designItem = layoutInfo.visibleItemsInfo.find { it.key == "OBJECT_OF_DESIGN_SECTION" }

            if (designItem == null) {
                if (lazyListState.firstVisibleItemIndex > 4) 1f else 0f
            } else {
                val itemTop = designItem.offset.toFloat()
                val itemHeight = designItem.size.toFloat()
                val viewportHeight = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).toFloat()

                if (itemHeight <= viewportHeight) {
                    0f 
                } else {
                    val scrolledDistance = -itemTop
                    val totalScrollableDistance = itemHeight - viewportHeight
                    (scrolledDistance / totalScrollableDistance).coerceIn(0f, 1f)
                }
            }
        }
    }

    val bgStartColor = Color.White
    val bgEndColor = Color(0xFF1A1A1A)
    val currentBgColor = androidx.compose.ui.graphics.lerp(bgStartColor, bgEndColor, scrollProgress)
    
    val contentColor = if (scrollProgress > 0.5f) Color.White else Color.Black
    val appBarColor = if (scrollProgress > 0.5f) Color.Black.copy(alpha = 0.9f) else Color.White.copy(alpha = (heroScrollOffset / 300f).coerceIn(0f, 1f))

    Box(modifier = Modifier.fillMaxSize().background(currentBgColor)) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(650.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier.fillMaxWidth().height(200.dp).align(Alignment.Center)
                            .graphicsLayer(alpha = (1f - scrollProgress).coerceIn(0.2f, 1f))
                    ) { 
                        val width = size.width; val height = size.height
                        val path = Path().apply {
                            moveTo(-200f, height / 2)
                            cubicTo(width * 0.3f, -80f, width * 0.7f, height + 80f, width + 200f, height / 2)
                        }
                        drawPath(path, Color(0xFF151515), style = Stroke(width = 140f))
                        drawIntoCanvas { canvas ->
                            val paint = android.graphics.Paint().apply {
                                this.color = android.graphics.Color.WHITE; this.textSize = 38f; this.isAntiAlias = true
                                this.typeface = android.graphics.Typeface.create("serif", android.graphics.Typeface.NORMAL)
                                this.letterSpacing = 0.6f; this.alpha = (180 * (1f - scrollProgress)).toInt().coerceIn(0, 180)
                            }
                            canvas.nativeCanvas.drawTextOnPath("CHANEL    ".repeat(20), path.asAndroidPath(), ribbonOffset, 24f, paint)
                        }
                    }
                    Image(
                        painter = painterResource(id = R.drawable.chance_eau_tendre),
                        contentDescription = "Chance Eau Tendre",
                        modifier = Modifier
                            .size(450.dp)
                            .graphicsLayer(
                                scaleX = 1f + (scrollProgress * 0.3f),
                                scaleY = 1f + (scrollProgress * 0.3f),
                                translationY = heroScrollOffset * 0.15f
                            ),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "FRAGRANCE", fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Light, color = contentColor)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "CHANCE EAU TENDRE", 
                        fontSize = 32.sp, 
                        fontFamily = FontFamily.Serif, 
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = contentColor
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "A Floral-Fruity Fragrance", fontSize = 14.sp, color = if (scrollProgress > 0.5f) Color.LightGray else Color.Gray)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(text = "$135", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = contentColor)
                    Spacer(modifier = Modifier.height(40.dp))
                    Button(
                        onClick = { 
                            onAddToCart(ProductItem("CHANCE EAU TENDRE", R.drawable.chance_eau_tendre, 135.0))
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = if (scrollProgress > 0.5f) Color.White else Color.Black, contentColor = if (scrollProgress > 0.5f) Color.Black else Color.White)
                    ) {
                        Text("ADD TO BAG", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                }
            }
            item(key = "THE_BOTTLE_SECTION") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 100.dp, horizontal = 40.dp)
                        .graphicsLayer {
                            alpha = bottleAnimationProgress
                            translationY = 50f * (1f - bottleAnimationProgress)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { 
                    Text(
                        text = "THE BOTTLE",
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp,
                        color = contentColor
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "A round bottle, a symbol of the wheel of fortune. A constellation of stars that seem to dance around it.",
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
                        color = if (scrollProgress > 0.5f) Color.LightGray else Color.Gray,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
            
            item(key = "OBJECT_OF_DESIGN_SECTION") {
                ObjectOfDesignSection(progress = designSectionAnimationProgress)
            }
            
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                    Text(
                        text = "THE CHANCE FAMILY",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = contentColor
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    val chanceFamily = listOf(
                        ProductInfo("CHANCE EAU FRAÎCHE", "Sparkling Floral", "$135", R.drawable.fcc1),
                        ProductInfo("CHANCE EAU VIVE", "Zesty Floral", "$135", R.drawable.fcc2),
                        ProductInfo("CHANCE EAU DE PARFUM", "Classic Floral", "$160", R.drawable.fcc3),
                        ProductInfo("CHANCE EAU TENDRE HAIR MIST", "Scented Mist", "$65", R.drawable.fcc4)
                    )
                    chanceFamily.chunked(2).forEach { rowProducts ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            rowProducts.forEach { product ->
                                DiscoveryCard(
                                    product = product,
                                    contentColor = contentColor,
                                    onAddToCart = {
                                        onAddToCart(ProductItem(product.name, product.imageRes, product.price.replace("$", "").toDoubleOrNull() ?: 100.0))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 60.dp)) {
                    Text(
                        text = "LES EXCLUSIFS DE CHANEL",
                        modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        textAlign = TextAlign.Center,
                        color = contentColor
                    )
                    
                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = contentColor)
                        }
                    } else if (externalProducts.isEmpty()) {
                        Text(
                            text = "Collection arriving soon.",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = contentColor.copy(alpha = 0.5f)
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            externalProducts.chunked(3).forEach { rowProducts ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowProducts.forEach { product ->
                                        ExternalPerfumeGridItem(
                                            product = product,
                                            contentColor = contentColor,
                                            onAddClick = {
                                                onAddToCart(ProductItem(product.name, R.drawable.chance_eau_tendre, product.price))
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowProducts.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { FragranceNewsletter() }
            item { FragranceFooter() }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }

        Surface(color = appBarColor, modifier = Modifier.fillMaxWidth()) { 
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .height(90.dp)
                    .padding(horizontal = 8.dp)
            ) {
                IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopStart).padding(top = 8.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Exit", tint = contentColor)
                }

                Row(
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { }) { Icon(painterResource(id = R.drawable.ic_search), null, tint = contentColor, modifier = Modifier.size(20.dp)) }
                    IconButton(onClick = { }) { Icon(painterResource(id = R.drawable.ic_person), null, tint = contentColor, modifier = Modifier.size(20.dp)) }
                    IconButton(onClick = { }) { Icon(Icons.Default.FavoriteBorder, null, tint = contentColor, modifier = Modifier.size(20.dp)) }
                    IconButton(onClick = { }) { Icon(painterResource(id = R.drawable.ic_bag), null, tint = contentColor, modifier = Modifier.size(20.dp)) }
                }

                Text(
                    text = "CHANEL",
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    color = contentColor,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
fun ExternalPerfumeGridItem(
    product: ExternalProduct,
    contentColor: Color,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.aspectRatio(0.8f).fillMaxWidth()) {
            IconButton(
                onClick = onAddClick,
                modifier = Modifier.align(Alignment.TopEnd).size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = contentColor.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }
            
            // Using AsyncImage for remote images from Railway API
            AsyncImage(
                model = product.imagePath,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentScale = ContentScale.Fit,
                placeholder = painterResource(id = R.drawable.chance_eau_tendre),
                error = painterResource(id = R.drawable.chance_eau_tendre)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = product.name.uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            letterSpacing = 1.sp,
            color = contentColor,
            maxLines = 2,
            lineHeight = 13.sp,
            modifier = Modifier.height(26.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "SHOP NOW",
            fontSize = 8.sp,
            fontWeight = FontWeight.Light,
            textDecoration = TextDecoration.Underline,
            color = contentColor.copy(alpha = 0.6f),
            modifier = Modifier.clickable { onAddClick() }
        )
    }
}

@Composable
fun ObjectOfDesignSection(progress: Float) {
    val sectionHeight = 1100.dp
    val density = LocalDensity.current
    val sectionHeightPx = with(density) { sectionHeight.toPx() }

    val capZoomStart = 0.1f
    val capZoomEnd = 0.4f
    val labelZoomStart = 0.55f
    val labelZoomEnd = 0.9f

    val scale = when {
        progress < 0.5f -> {
            val p = ((progress - capZoomStart) / (capZoomEnd - capZoomStart)).coerceIn(0f, 1f)
            lerp(1.0f, 3.0f, FastOutSlowInEasing.transform(p))
        }
        else -> {
            val p = ((progress - labelZoomStart) / (labelZoomEnd - labelZoomStart)).coerceIn(0f, 1f)
            lerp(3.0f, 3.8f, FastOutSlowInEasing.transform(p))
        }
    }

    val capY = 0.22f
    val labelY = 0.58f
    val centerY = 0.5f

    val targetY = when {
        progress < 0.5f -> {
            val p = ((progress - capZoomStart) / (capZoomEnd - capZoomStart)).coerceIn(0f, 1f)
            lerp(centerY, capY, FastOutSlowInEasing.transform(p))
        }
        else -> {
            val p = ((progress - labelZoomStart) / (labelZoomEnd - labelZoomStart)).coerceIn(0f, 1f)
            lerp(capY, labelY, FastOutSlowInEasing.transform(p))
        }
    }

    val viewportHeightPx = with(density) { 600.dp.toPx() } 
    val totalScrollablePx = (sectionHeightPx - viewportHeightPx).coerceAtLeast(0f)
    val counterScrollY = progress * totalScrollablePx
    val focusTranslationY = (centerY - targetY) * sectionHeightPx * scale

    val textAlpha = when (progress) {
        in 0.25f..0.4f -> (progress - 0.25f) / 0.15f
        in 0.4f..0.55f -> 1f - (progress - 0.4f) / 0.15f
        in 0.65f..0.8f -> (progress - 0.65f) / 0.15f
        in 0.8f..0.95f -> 1f - (progress - 0.8f) / 0.15f
        else -> 0f
    }.coerceIn(0f, 1f)

    val (title, subtitle) = if (progress < 0.5f) {
        "THE CAP" to "Precision Engineering"
    } else {
        "THE LABEL" to "CHANEL PARIS"
    }

    Box(
        modifier = Modifier
            .height(sectionHeight)
            .fillMaxWidth()
            .background(Color.White)
            .graphicsLayer { clip = true },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.purlpe),
            contentDescription = "Object of Design",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationY = counterScrollY + focusTranslationY
                },
            contentScale = ContentScale.Fit
        )

        if (textAlpha > 0f) {
            Surface(
                modifier = Modifier
                    .graphicsLayer { 
                        alpha = textAlpha
                        translationY = 10f * (1f - textAlpha)
                    }
                    .padding(horizontal = 40.dp),
                color = Color.White.copy(alpha = 0.98f),
                shape = RoundedCornerShape(2.dp),
                shadowElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "OBJECT OF DESIGN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 4.sp,
                            fontWeight = FontWeight.ExtraLight,
                            color = Color.Gray
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
        }
        
        Box(modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(Color.White, Color.Transparent, Color.Transparent, Color.White),
                startY = 0f,
                endY = sectionHeightPx
            )
        ))
    }
}

@Composable
fun DiscoveryCard(
    product: ProductInfo,
    contentColor: Color,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) { 
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = product.imageRes),
            contentDescription = null,
            modifier = Modifier.size(160.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = product.name, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, letterSpacing = 1.sp, color = contentColor)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = product.price, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = contentColor)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "SHOP NOW", 
            fontWeight = FontWeight.Bold, 
            fontSize = 11.sp, 
            textDecoration = TextDecoration.Underline,
            color = contentColor,
            modifier = Modifier.clickable { onAddToCart() }
        )
    }
}

@Composable
fun PerfumeGridItem(
    product: ProductInfo,
    contentColor: Color,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.aspectRatio(0.8f).fillMaxWidth()) {
            IconButton(
                onClick = onAddClick,
                modifier = Modifier.align(Alignment.TopEnd).size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = contentColor.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = product.name,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            letterSpacing = 1.sp,
            color = contentColor,
            maxLines = 2,
            lineHeight = 13.sp,
            modifier = Modifier.height(26.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "SHOP NOW",
            fontSize = 8.sp,
            fontWeight = FontWeight.Light,
            textDecoration = TextDecoration.Underline,
            color = contentColor.copy(alpha = 0.6f),
            modifier = Modifier.clickable { onAddClick() }
        )
    }
}

@Composable
fun FragranceNewsletter() {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp)) {
        Text("NEWSLETTER", fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 2.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Subscribe to receive news from CHANEL", color = Color.Gray, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Enter your email address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape
        )
    }
}

@Composable
fun FragranceFooter() {
    Column(modifier = Modifier.fillMaxWidth().background(Color.Black).padding(24.dp)) {
        Text(text = "EXPLORE CHANEL.COM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 2.sp)
        Spacer(modifier = Modifier.height(32.dp))
        val links = listOf("Haute Couture", "Fashion", "High Jewelry", "Fine Jewelry", "Watches", "Eyewear", "Fragrance", "Makeup", "Skincare")
        links.forEach { link ->
            Text(text = link, color = Color.LightGray, modifier = Modifier.padding(vertical = 12.dp), fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(60.dp))
        Text(
            text = "© CHANEL 2024",
            color = Color.DarkGray, 
            fontSize = 11.sp, 
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
