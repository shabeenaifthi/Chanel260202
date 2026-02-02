package com.example.anew

data class ChanelSection(
    val category: String,
    val title: String,
    val imageRes: Int,
    val buttonText: String = "SEE MORE"
)

data class ProductItem(
    val name: String,
    val imageRes: Int,
    val price: Double = 100.0,
    val gender: String? = null // Added gender property for tags
)

data class CheckoutData(
    val deliveryMethod: Pair<String, Double>,
    val wrappingOption: String,
    val giftOption: String,
    val giftMessage: String,
    val samplesOption: String
)

val sections = listOf(
    ChanelSection("MAKEUP", "LIMITED-EDITION ROUGE\nNOIR COLLECTION", R.drawable.c_eight),
    ChanelSection("FINE JEWELRY", "COCO CRUSH", R.drawable.c_two),
    ChanelSection("FRAGRANCE", "CHANCE EAU SPLENDIDE", R.drawable.le),
    ChanelSection("FASHION", "CRUISE 2025/26\nCOLLECTION", R.drawable.sig)
)

val trendingProducts = listOf(
    ProductItem("ALLURE HOMME EDITION BLANCHE", R.drawable.allure, 115.0, "MEN"),
    ProductItem("POUR MONSIEUR", R.drawable.pour, 98.0, "MEN"),
    ProductItem("ALLURE HOMME SPORT", R.drawable.homme, 110.0, "MEN"),
    ProductItem("N05", R.drawable.pre, 165.0, "WOMEN")
)

val sampleProducts = listOf(
    ProductItem("N°5 EAU DE PARFUM", R.drawable.pre),
    ProductItem("BLEU DE CHANEL", R.drawable.homme),
    ProductItem("COCO MADEMOISELLE", R.drawable.le),
    ProductItem("CHANCE EAU TENDRE", R.drawable.c_eight),
    ProductItem("SUBLIMAGE LA CRÈME", R.drawable.sig)
)
