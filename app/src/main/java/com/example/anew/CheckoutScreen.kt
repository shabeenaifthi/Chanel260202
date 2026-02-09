package com.example.anew

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    cartItems: Map<ProductItem, Int>,
    deliveryMethod: Pair<String, Double>,
    wrappingOption: String,
    giftOption: String,
    giftMessage: String,
    samplesOption: String,
    selectedSamples: List<ProductItem> = emptyList(),
    onBack: () -> Unit,
    onCheckout: () -> Unit
) {
    val subtotal = cartItems.entries.sumOf { it.key.price * it.value }
    val tax = subtotal * 0.20
    val total = subtotal + tax + deliveryMethod.second

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("CHECKOUT", fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 2.sp) },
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
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Text(
                        text = "ORDER SUMMARY",
                        modifier = Modifier.padding(vertical = 16.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                items(cartItems.toList()) { (product, quantity) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = product.imageRes),
                            contentDescription = null,
                            modifier = Modifier.size(60.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = product.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Qty: $quantity", fontSize = 11.sp, color = Color.Gray)
                        }
                        Text(text = "$${"%.2f".format(product.price * quantity)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                    
                    Text(text = "DELIVERY", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Text(text = deliveryMethod.first, fontSize = 12.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(text = "SAMPLES", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    if (selectedSamples.isNotEmpty()) {
                        selectedSamples.forEach { sample ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = sample.imageRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = sample.name, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    } else {
                        Text(text = samplesOption, fontSize = 12.sp, color = Color.Gray)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = "WRAPPING", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val wrappingImg = if (wrappingOption == "THE ESSENTIAL") R.drawable.es else R.drawable.cl
                        Image(
                            painter = painterResource(id = wrappingImg),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = wrappingOption, fontSize = 12.sp, color = Color.Gray)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = "GIFT OPTION", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Text(text = giftOption, fontSize = 12.sp, color = Color.Gray)
                    if (giftOption == "Write a message" && giftMessage.isNotEmpty()) {
                        Text(
                            text = "Message: $giftMessage",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp, start = 8.dp)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    PriceRow("SUBTOTAL", subtotal)
                    PriceRow("TAXES (20%)", tax)
                    PriceRow("DELIVERY FEE", deliveryMethod.second)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("TOTAL", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("$${"%.2f".format(total)}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // Bottom checkout button
            Surface(
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onCheckout,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                ) {
                    Text("PLACE ORDER", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
