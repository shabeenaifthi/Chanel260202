package com.example.anew

data class ChanelSection(
    val category: String,
    val title: String,
    val imageRes: Int,
    val buttonText: String = "SEE MORE"
)

data class ProductItem(
    val name: String,
    val imageRes: Int = 0, // Fallback drawable
    val price: Double = 100.0,
    val gender: String? = null,
    val imageUrl: String? = null // Added to support web images
)

data class CheckoutData(
    val deliveryMethod: Pair<String, Double>,
    val wrappingOption: String,
    val giftOption: String,
    val giftMessage: String,
    val samplesOption: String,
    val selectedSamples: List<ProductItem> = emptyList()
)

data class ProductInfo(val name: String, val description: String, val price: String, val imageRes: Int)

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

val womenFragrances = listOf(
    ProductItem("N°5 EAU DE PARFUM", R.drawable.n_zero_five, 165.0, "WOMEN"),
    ProductItem("COCO MADEMOISELLE", R.drawable.coco_manem, 135.0, "WOMEN"),
    ProductItem("CHANCE EAU TENDRE", R.drawable.chance_eau_tendre, 115.0, "WOMEN"),
    ProductItem("GABRIELLE CHANEL", R.drawable.gabrielle_chanel, 140.0, "WOMEN"),
    ProductItem("CHANCE EAU FRAÎCHE", R.drawable.cefh, 115.0, "WOMEN"),
    ProductItem("COCO NOIR", R.drawable.coco_noir, 165.0, "WOMEN"),
    ProductItem("CRISTALLE EAU VERTE", R.drawable.cevh, 120.0, "WOMEN"),
    ProductItem("N°19 POUDRÉ", R.drawable.pre, 145.0, "WOMEN"),
    ProductItem("GARDÉNIA LES EXCLUSIFS", R.drawable.gardenia, 250.0, "WOMEN"),
    ProductItem("PARIS-BIARRITZ", R.drawable.pbh, 98.0, "WOMEN")
)

val menFragrances = listOf(
    ProductItem("BLEU DE CHANEL", R.drawable.blue_de, 125.0, "MEN"),
    ProductItem("ALLURE HOMME SPORT", R.drawable.homme, 110.0, "MEN"),
    ProductItem("PLATINUM ÉGOÏSTE", R.drawable.peh, 105.0, "MEN"),
    ProductItem("ÉGOÏSTE", R.drawable.peeh, 105.0, "MEN"),
    ProductItem("POUR MONSIEUR", R.drawable.pour, 115.0, "MEN"),
    ProductItem("ANTAEUS", R.drawable.pre, 120.0, "MEN")
)

val skincareProducts = listOf(
    ProductItem("SUBLIMAGE LA CRÈME", R.drawable.sig, 400.0),
    ProductItem("HYDRA BEAUTY MICRO CRÈME", R.drawable.c_eight, 98.0),
    ProductItem("LE LIFT CRÈME", R.drawable.sig, 165.0),
    ProductItem("BLUE SERUM", R.drawable.le, 110.0),
    ProductItem("LA CRÈME MAIN", R.drawable.c_eight, 55.0),
    ProductItem("UV ESSENTIEL", R.drawable.sig, 60.0)
)

val sampleProducts = listOf(
    ProductItem("N°5 EAU DE PARFUM", R.drawable.pre),
    ProductItem("DE CHANEL MASSAGE ACCESSORY", R.drawable.ss4),
    ProductItem("DE CHANEL SERUM-IN-MIST", R.drawable.ss2),
    ProductItem("N°1 DE CHANEL EXPERT REVITALIZING SERUM DUO", R.drawable.ss3),
    ProductItem("N°1 DE CHANEL SMOOTHING SERUM", R.drawable.ss1)
)
