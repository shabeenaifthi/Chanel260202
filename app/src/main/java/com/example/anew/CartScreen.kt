package com.example.anew

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartItems: Map<ProductItem, Int>,
    onBack: () -> Unit,
    onUpdateQuantity: (ProductItem, Int) -> Unit,
    onCheckout: (Pair<String, Double>, String, String, String, String, List<ProductItem>) -> Unit,
    onWishlistClick: () -> Unit,
    onAddToWishlist: (ProductItem) -> Unit
) {
    val deliveryMethods = listOf(
        "FedEx Standard" to 10.0,
        "FedEx Overnight" to 25.0
    )
    var expanded by remember { mutableStateOf(false) }
    var selectedMethod by remember { mutableStateOf(deliveryMethods[0]) }
    var selectedWrapping by remember { mutableStateOf("THE CLASSIC") }
    var selectedGiftOption by remember { mutableStateOf("Do not include a card") }
    var giftMessage by remember { mutableStateOf("") }
    var selectedSamplesOption by remember { mutableStateOf("Do not include sample") }
    val selectedSamples = remember { mutableStateListOf<ProductItem>() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SHOPPING BAG", fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onWishlistClick) {
                        Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Wishlist")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Your bag is empty", color = Color.Gray)
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(cartItems.toList()) { (product, quantity) ->
                        CartItemRow(product, quantity, onUpdateQuantity, onAddToWishlist)
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    }

                    item {
                        SamplesSection(
                            selectedOption = selectedSamplesOption,
                            selectedSamples = selectedSamples,
                            onOptionSelected = { selectedSamplesOption = it }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    }

                    item {
                        WrappingOptionsSection(selectedWrapping) { selectedWrapping = it }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    }

                    item {
                        GiftMessageSection(
                            selectedOption = selectedGiftOption,
                            message = giftMessage,
                            onOptionSelected = { selectedGiftOption = it },
                            onMessageChanged = { giftMessage = it }
                        )
                    }

                    item {
                        PaymentMethodsSection()
                    }
                }

                val subtotal = cartItems.entries.sumOf { it.key.price * it.value }
                val tax = subtotal * 0.20
                val deliveryFee = selectedMethod.second
                val total = subtotal + tax + deliveryFee

                Column(modifier = Modifier.padding(16.dp)) {
                    Text("DELIVERY METHOD", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = "${selectedMethod.first} - $${"%.2f".format(selectedMethod.second)}",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RectangleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Black,
                                unfocusedBorderColor = Color.LightGray
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            deliveryMethods.forEach { method ->
                                DropdownMenuItem(
                                    text = { Text("${method.first} - $${"%.2f".format(method.second)}") },
                                    onClick = {
                                        selectedMethod = method
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    PriceRow("SUBTOTAL", subtotal)
                    PriceRow("TAXES (20%)", tax)
                    PriceRow("DELIVERY", deliveryFee)
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = Color.Black)
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("$${"%.2f".format(total)}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = {
                            val samplesText = if (selectedSamplesOption == "Do not include sample") {
                                "Do not include sample"
                            } else {
                                "Selected: ${selectedSamples.joinToString { it.name }}"
                            }
                            onCheckout(selectedMethod, selectedWrapping, selectedGiftOption, giftMessage, samplesText, selectedSamples.toList())
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("CHECKOUT", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SamplesSection(
    selectedOption: String,
    selectedSamples: MutableList<ProductItem>,
    onOptionSelected: (String) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "EXCLUSIVE SAMPLES", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        HorizontalDivider(thickness = 0.5.dp, color = Color.Black)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Choose up to 2 complimentary samples with every order. For Click & Collect, product samples are subject to availability at the boutique.",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOptionSelected("Do not include sample") }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selectedOption == "Do not include sample",
                onClick = { onOptionSelected("Do not include sample") },
                colors = RadioButtonDefaults.colors(selectedColor = Color.Black)
            )
            Text(text = "Do not include sample", fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOptionSelected("Select your samples") }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selectedOption == "Select your samples",
                onClick = { onOptionSelected("Select your samples") },
                colors = RadioButtonDefaults.colors(selectedColor = Color.Black)
            )
            Text(text = "Select your samples (${selectedSamples.size}/2)", fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
        }

        if (selectedOption == "Select your samples") {
            Spacer(modifier = Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sampleProducts.forEach { sample ->
                    val isChosen = selectedSamples.contains(sample)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isChosen) Color.Black else Color.LightGray)
                            .clickable {
                                if (isChosen) {
                                    selectedSamples.remove(sample)
                                } else if (selectedSamples.size < 2) {
                                    selectedSamples.add(sample)
                                }
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = sample.imageRes),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = sample.name, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Checkbox(
                            checked = isChosen,
                            onCheckedChange = null, // Handled by row click
                            colors = CheckboxDefaults.colors(checkedColor = Color.Black)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentMethodsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "PAYMENT METHODS", fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icons = listOf("VISA", "AMEX", "MC", "DISC", "DC", "JCB", "CHANEL", "PP", "AP")
            icons.forEach { icon ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(36.dp, 24.dp)
                        .background(Color.White, RectangleShape)
                        .border(0.5.dp, Color.LightGray, RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(text = "SECURE PAYMENT", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your credit card details are safe with us.\nAll the information is protected using Secure Sockets Layer (SSL) technology.",
            fontSize = 12.sp,
            color = Color.DarkGray,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Privacy Policy",
            fontSize = 14.sp,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable { }
        )
    }
}

@Composable
fun GiftMessageSection(selectedOption: String, message: String, onOptionSelected: (String) -> Unit, onMessageChanged: (String) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "GIFT MESSAGE", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        HorizontalDivider(thickness = 0.5.dp, color = Color.Black)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Add a personal touch with a complimentary gift message. Choose to receive a blank card with your purchase, or write your message here and receive it printed.",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val options = listOf("Do not include a card", "Include a blank card", "Write a message")
        options.forEach { option ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOptionSelected(option) }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedOption == option,
                    onClick = { onOptionSelected(option) },
                    colors = RadioButtonDefaults.colors(selectedColor = Color.Black)
                )
                Text(text = option, fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
            }
        }

        if (selectedOption == "Write a message") {
            OutlinedTextField(
                value = message,
                onValueChange = onMessageChanged,
                placeholder = { Text("Enter your message") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 48.dp),
                shape = RectangleShape,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Black, unfocusedBorderColor = Color.LightGray),
                minLines = 3
            )
        }
    }
}

@Composable
fun WrappingOptionsSection(selected: String, onSelect: (String) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "WRAPPING OPTION", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

        WrappingOptionItem(
            title = "THE ESSENTIAL",
            description = "An organic cotton pouch placed directly in a shipping box. This option is not available for Click & Collect.",
            imageRes = R.drawable.es,
            isSelected = selected == "THE ESSENTIAL",
            onClick = { onSelect("THE ESSENTIAL") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        WrappingOptionItem(
            title = "THE CLASSIC",
            description = "Presented in a signature black-and-white box or bag.",
            imageRes = R.drawable.cl,
            isSelected = selected == "THE CLASSIC",
            onClick = { onSelect("THE CLASSIC") }
        )
    }
}

@Composable
fun WrappingOptionItem(title: String, description: String, imageRes: Int, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().border(1.dp, if (isSelected) Color.Black else Color.LightGray).clickable { onClick() }.padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Image(painter = painterResource(id = imageRes), contentDescription = null, modifier = Modifier.size(80.dp), contentScale = ContentScale.Crop)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(text = description, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Complimentary", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Learn more", fontSize = 12.sp, textDecoration = TextDecoration.Underline, modifier = Modifier.clickable { })
            }
        }
        RadioButton(selected = isSelected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = Color.Black))
    }
}

@Composable
fun PriceRow(label: String, amount: Double) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, fontSize = 14.sp, color = Color.Gray)
        Text(text = "$${"%.2f".format(amount)}", fontSize = 14.sp)
    }
}

@Composable
fun CartItemRow(
    product: ProductItem,
    quantity: Int,
    onUpdateQuantity: (ProductItem, Int) -> Unit,
    onAddToWishlist: (ProductItem) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painter = painterResource(id = product.imageRes), contentDescription = null, modifier = Modifier.size(80.dp), contentScale = ContentScale.Crop)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = product.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "$${product.price}", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onUpdateQuantity(product, -1) }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                }
                Text(text = quantity.toString(), modifier = Modifier.padding(horizontal = 12.dp), fontSize = 14.sp)
                IconButton(onClick = { onUpdateQuantity(product, 1) }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "MOVE TO WISHLIST",
                fontSize = 11.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onAddToWishlist(product) }
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = "$${"%.2f".format(product.price * quantity)}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            IconButton(onClick = { onUpdateQuantity(product, -quantity) }) {
                Icon(Icons.Default.Delete, contentDescription = "Remove")
            }
        }
    }
}
