package com.example.anew

import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.sin

enum class FinderScreen {
    WELCOME, QUIZ, RESULTS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftFinderScreen(onBack: () -> Unit) {
    var currentScreen by remember { mutableStateOf(FinderScreen.WELCOME) }
    var selectedStep by remember { mutableIntStateOf(0) }
    var finalSelection by remember { mutableStateOf("") }
    
    val steps = listOf(
        "WHO IS THIS GIFT FOR?",
        "WHAT DO YOU WANT\nTHIS GIFT TO INSPIRE?",
        "IF YOU HAD TO SUM UP\nYOUR FEELINGS FOR THIS\nPERSON IN A SINGLE\nWORD, WHAT WOULD IT BE?"
    )
    
    val infiniteTransition = rememberInfiniteTransition(label = "global")
    val ribbonOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ribbonOffset"
    )
    val swingAngle by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "swing"
    )

    Scaffold(
        containerColor = Color.White
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Persistent UI ribbons (Hide on Results for focus)
            if (currentScreen != FinderScreen.RESULTS) {
                TopRibbon(ribbonOffset)
                Box(modifier = Modifier.fillMaxWidth().height(180.dp).align(Alignment.BottomCenter)) {
                    BottomRibbon(ribbonOffset)
                }
            }

            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(700)) togetherWith fadeOut(animationSpec = tween(700))
                },
                label = "screenTransition"
            ) { screen ->
                when (screen) {
                    FinderScreen.WELCOME -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Pendant(swingAngle)
                            WelcomeContent(onStart = { 
                                selectedStep = 0
                                currentScreen = FinderScreen.QUIZ 
                            })
                        }
                    }
                    FinderScreen.QUIZ -> QuizContent(
                        steps = steps,
                        selectedStep = selectedStep,
                        onStepSelected = { nextStep, selection -> 
                            if (nextStep < steps.size) {
                                selectedStep = nextStep
                            } else {
                                finalSelection = selection
                                currentScreen = FinderScreen.RESULTS
                            }
                        },
                        onBack = {
                            if (selectedStep > 0) {
                                selectedStep--
                            } else {
                                currentScreen = FinderScreen.WELCOME
                            }
                        },
                        onClose = onBack
                    )
                    FinderScreen.RESULTS -> ResultsScreen(
                        selection = finalSelection,
                        onClose = onBack
                    )
                }
            }
        }
    }
}

@Composable
fun TopRibbon(ribbonOffset: Float) {
    Canvas(modifier = Modifier.fillMaxWidth().height(480.dp)) {
        val width = size.width; val height = size.height
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE; textSize = 36f; isAntiAlias = true
            typeface = android.graphics.Typeface.create("serif", android.graphics.Typeface.NORMAL)
            letterSpacing = 0.6f; alpha = 190
        }
        val path1 = Path().apply {
            moveTo(-150f, height * 0.25f)
            cubicTo(width * 0.35f, height * 0.12f, width * 0.65f, height * 0.42f, width + 150f, height * 0.22f)
        }
        val path2 = Path().apply {
            moveTo(-150f, height * 0.18f)
            cubicTo(width * 0.3f, height * 0.40f, width * 0.7f, height * 0.15f, width + 150f, height * 0.32f)
        }
        drawPath(path1, Color(0xFF151515), style = Stroke(width = 125f))
        drawIntoCanvas { it.nativeCanvas.drawTextOnPath("CHANEL    ".repeat(45), path1.asAndroidPath(), ribbonOffset, 24f, paint) }
        drawPath(path2, Color(0xFF151515), style = Stroke(width = 125f))
        drawIntoCanvas { it.nativeCanvas.drawTextOnPath("CHANEL    ".repeat(45), path2.asAndroidPath(), ribbonOffset * 0.95f + 600f, 24f, paint) }
    }
}

@Composable
fun BottomRibbon(ribbonOffset: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width; val height = size.height
        val ribbonPath = Path().apply {
            moveTo(-150f, height * 0.75f)
            cubicTo(width * 0.35f, height * 0.55f, width * 0.65f, height * 0.55f, width + 150f, height * 0.85f)
        }
        drawPath(path = ribbonPath, color = Color(0xFF151515), style = Stroke(width = 115f))
        drawIntoCanvas { canvas ->
            val paint = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE; textSize = 34f; isAntiAlias = true
                typeface = android.graphics.Typeface.create("serif", android.graphics.Typeface.NORMAL)
                letterSpacing = 0.5f; alpha = 190
            }
            canvas.nativeCanvas.drawTextOnPath("CHANEL    ".repeat(45), ribbonPath.asAndroidPath(), ribbonOffset * 1.05f + 300f, 22f, paint)
        }
    }
}

@Composable
fun ChanelHeartIcon() {
    Canvas(modifier = Modifier.size(50.dp)) {
        val width = size.width; val height = size.height
        val centerX = width / 2; val centerY = height / 2
        val heartPath = Path().apply {
            moveTo(centerX, centerY + 15f)
            cubicTo(centerX - 40f, centerY - 40f, centerX - 60f, centerY + 10f, centerX, centerY + 40f)
            cubicTo(centerX + 60f, centerY + 10f, centerX + 40f, centerY - 40f, centerX, centerY + 15f)
        }
        drawPath(heartPath, Color(0xFFD90000))
        val ccSize = 8f; val ccY = centerY + 12f
        fun drawC(offsetX: Float) {
            val cPath = Path().apply {
                val rect = Rect(centerX + offsetX - ccSize, ccY - ccSize, centerX + offsetX + ccSize, ccY + ccSize)
                addArc(rect, 45f, 270f)
            }
            drawPath(cPath, Color.White, style = Stroke(width = 3f, cap = StrokeCap.Round))
        }
        rotate(180f, Offset(centerX + 3f, ccY)) { drawC(3f) }; drawC(-3f)
    }
}

@Composable
fun Pendant(swingAngle: Float) {
    val goldColor = Color(0xFFE5C17C); val vibrantRed = Color(0xFFD90000)
    Canvas(modifier = Modifier.fillMaxWidth().height(480.dp)) {
        val width = size.width; val height = size.height
        val centerX = width / 2; val centerY = height * 0.33f
        rotate(degrees = swingAngle, pivot = Offset(centerX, centerY)) {
            drawCircle(goldColor, radius = 20f, center = Offset(centerX, centerY + 28f), style = Stroke(width = 5f))
            drawCircle(goldColor, radius = 48f, center = Offset(centerX, centerY + 90f), style = Stroke(width = 7f))
            val rectSize = 380f; val pendantCenterY = centerY + 300f
            val cushionPath = Path().apply {
                val left = centerX - rectSize / 2; val right = centerX + rectSize / 2
                val top = pendantCenterY - rectSize / 2; val bottom = pendantCenterY + rectSize / 2
                val curve = 35f
                moveTo(left + 70f, top); quadraticTo(centerX, top - curve, right - 70f, top)
                quadraticTo(right, top, right, top + 70f); quadraticTo(right + curve, pendantCenterY, right, bottom - 70f)
                quadraticTo(right, bottom, right - 70f, bottom); quadraticTo(centerX, bottom + curve, left + 70f, bottom)
                quadraticTo(left, bottom, left, bottom - 70f); quadraticTo(left - curve, pendantCenterY, left, top + 70f)
                quadraticTo(left, top, left + 70f, top)
            }
            drawPath(cushionPath, vibrantRed); drawPath(cushionPath, goldColor, style = Stroke(width = 10f))
            val whiteHeartPath = Path().apply {
                val x = centerX - 50f; val y = pendantCenterY + 15f; val w = 150f; val h = 150f
                moveTo(x, y); cubicTo(x - w / 2, y - h / 2, x - w, y + h / 4, x, y + h)
                cubicTo(x + w, y + h / 4, x + w / 2, y - h / 2, x, y)
            }
            drawPath(whiteHeartPath, Color.White); drawPath(whiteHeartPath, goldColor, style = Stroke(width = 4f))
            val redHeartPath = Path().apply {
                val x = centerX + 65f; val y = pendantCenterY + 40f; val w = 130f; val h = 130f
                moveTo(x, y); cubicTo(x - w / 2, y - h / 2, x - w, y + h / 4, x, y + h)
                cubicTo(x + w, y + h / 4, x + w / 2, y - h / 2, x, y)
            }
            drawPath(redHeartPath, vibrantRed); drawPath(redHeartPath, goldColor, style = Stroke(width = 5f))
            val ccX = centerX + 65f; val ccY = pendantCenterY + 90f; val ccSize = 25f
            fun drawC(offsetX: Float) {
                val cPath = Path().apply {
                    val rect = Rect(ccX + offsetX - ccSize, ccY - ccSize, ccX + offsetX + ccSize, ccY + ccSize)
                    addArc(rect, 45f, 270f)
                }
                drawPath(cPath, goldColor, style = Stroke(width = 7f, cap = StrokeCap.Round))
            }
            rotate(180f, Offset(ccX + 10f, ccY)) { drawC(10f) }; drawC(-10f)
        }
    }
}

@Composable
fun WelcomeContent(onStart: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(480.dp))
        Text(text = "HAPPY\nVALENTINE'S DAY", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, letterSpacing = 4.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "FIND A GEM OF A GIFT", style = MaterialTheme.typography.bodyLarge, letterSpacing = 2.sp, fontWeight = FontWeight.Light)
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth(0.85f).height(60.dp), shape = RectangleShape, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD0000))) {
            Text("GET STARTED", fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun QuizContent(
    steps: List<String>,
    selectedStep: Int,
    onStepSelected: (Int, String) -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
        }
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            ChanelHeartIcon()
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = steps[selectedStep], textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = 2.sp, lineHeight = 28.sp)
            Spacer(modifier = Modifier.height(48.dp))
            val options = when(selectedStep) {
                0 -> listOf("HER", "HIM")
                1 -> listOf("SOFTNESS", "SURPRISE", "JOY")
                else -> listOf("PASSION", "TENDERNESS", "ADMIRATION")
            }
            AnimatedContent(
                targetState = selectedStep,
                transitionSpec = {
                    fadeIn().togetherWith(fadeOut())
                },
                label = "quizSteps"
            ) { step ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    options.forEach { option ->
                        var isSelected by remember { mutableStateOf(false) }
                        val scope = rememberCoroutineScope()
                        Text(
                            text = option,
                            modifier = Modifier.clickable {
                                isSelected = true
                                scope.launch { delay(400); onStepSelected(step + 1, option); isSelected = false }
                            }.padding(vertical = 16.dp),
                            color = if (isSelected) Color.Red else Color.Black,
                            fontSize = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = 2.sp
                        )
                    }
                }
            }
        }
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 40.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                Spacer(modifier = Modifier.width(4.dp))
                Text("BACK", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
        IconButton(onClick = { }, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 40.dp)) {
             Icon(painterResource(id = android.R.drawable.stat_notify_chat), contentDescription = "Chat", tint = Color.Black)
        }
    }
}

@Composable
fun ResultsScreen(selection: String, onClose: () -> Unit) {
    val lazyListState = rememberLazyListState()
    
    val scrollProgress by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) 0f
            else {
                val totalItems = layoutInfo.totalItemsCount
                val firstItem = visibleItems.first()
                val scrollOffset = -firstItem.offset.toFloat()
                val itemSize = firstItem.size.toFloat()
                ((firstItem.index.toFloat() + (scrollOffset / itemSize)) / (totalItems - 1)).coerceIn(0f, 1f)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // Sticky Header Layer for transformations
        StickyVisualHeader(scrollProgress)

        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize()
        ) {
            item { Spacer(modifier = Modifier.height(750.dp)) }

            item {
                AnimatedChapterHeader(
                    title = "A Symphony of Senses",
                    subtitle = "CHAPTER 1: ALLURE IN MOTION",
                    itemIndex = 1,
                    lazyListState = lazyListState
                )
            }

            item {
                ParallaxDetailVisual(
                    resId = R.drawable.ss2,
                    itemIndex = 2,
                    lazyListState = lazyListState
                )
            }

            item {
                AnimatedChapterHeader(
                    title = "Crafted with Intent",
                    subtitle = "CHAPTER 2: PURE PRECISION",
                    itemIndex = 3,
                    lazyListState = lazyListState
                )
            }

            item {
                AutoPlayLuxuryVideoFrame(
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    itemIndex = 4,
                    lazyListState = lazyListState
                )
            }

            item {
                Text(
                    text = "THE SELECTION",
                    modifier = Modifier.fillMaxWidth().padding(top = 80.dp, bottom = 40.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp, fontWeight = FontWeight.Light)
                )
            }

            val selectionResults = listOf(
                ProductInfo("SUBLIMAGE L'EXTRAIT", "Ultimate Regeneration", "$400", R.drawable.ss3),
                ProductInfo("N°1 DE CHANEL", "Revitalizing Serum", "$120", R.drawable.ss2),
                ProductInfo("LA CRÈME MAIN", "Smooth and Brighten", "$65", R.drawable.ch)
            )

            itemsIndexed(selectionResults) { index, product ->
                ScrollytellingProductRow(
                    product = product,
                    itemIndex = index + 6,
                    lazyListState = lazyListState
                )
            }

            item { Spacer(modifier = Modifier.height(150.dp)) }
        }

        IconButton(onClick = onClose, modifier = Modifier.padding(16.dp).statusBarsPadding().align(Alignment.TopEnd)) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black)
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .size(90.dp)
                .background(Color.White.copy(alpha = 0.95f), CircleShape)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            WatchFaceDialIndicator(rotation = scrollProgress * 360f)
            Text(
                text = "${(scrollProgress * 100).toInt()}%",
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black
                ),
                modifier = Modifier.offset(y = 12.dp)
            )
        }
    }
}

@Composable
fun StickyVisualHeader(progress: Float) {
    val scale = lerp(1f, 2.8f, progress.coerceIn(0f, 0.4f) * 2.5f)
    val translationY = lerp(0f, -250f, progress.coerceIn(0f, 0.4f) * 2.5f)
    
    Box(modifier = Modifier.fillMaxWidth().height(750.dp).background(Color.White), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(id = R.drawable.pre),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale; scaleY = scale
                this.translationY = translationY
            },
            contentScale = ContentScale.Fit
        )
        
        if (progress < 0.05f) {
            Column(
                modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "SCROLL TO DISCOVER", fontSize = 10.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Light)
                Spacer(modifier = Modifier.height(16.dp))
                Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.Black)
            }
        }
    }
}

@Composable
fun AnimatedChapterHeader(title: String, subtitle: String, itemIndex: Int, lazyListState: LazyListState) {
    val progress by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.find { it.index == itemIndex }
            if (itemInfo != null) {
                val center = layoutInfo.viewportEndOffset / 2
                val itemCenter = itemInfo.offset + (itemInfo.size / 2)
                (1f - ((itemCenter - center).absoluteValue.toFloat() / center)).coerceIn(0f, 1f)
            } else 0f
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().height(450.dp).padding(horizontal = 40.dp).graphicsLayer {
            alpha = progress
            scaleX = 0.85f + (progress * 0.15f)
            scaleY = 0.85f + (progress * 0.15f)
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = subtitle, fontSize = 9.sp, letterSpacing = 3.sp, fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = title, fontSize = 28.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 36.sp)
    }
}

@Composable
fun ParallaxDetailVisual(resId: Int, itemIndex: Int, lazyListState: LazyListState) {
    val progress by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.find { it.index == itemIndex }
            if (itemInfo != null) {
                val center = layoutInfo.viewportEndOffset / 2
                val itemCenter = itemInfo.offset + (itemInfo.size / 2)
                (1f - ((itemCenter - center).absoluteValue.toFloat() / center)).coerceIn(0f, 1f)
            } else 0f
        }
    }

    val scale = lerp(0.8f, 1.0f, progress)
    val opacity = lerp(0.5f, 1.0f, progress)

    Box(
        modifier = Modifier.fillMaxWidth().height(600.dp).padding(40.dp).graphicsLayer {
            scaleX = scale; scaleY = scale; alpha = opacity
        },
        contentAlignment = Alignment.Center
    ) {
        Image(painter = painterResource(id = resId), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
    }
}

@OptIn(UnstableApi::class)
@Composable
fun AutoPlayLuxuryVideoFrame(videoUrl: String, itemIndex: Int, lazyListState: LazyListState) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
            volume = 0f
            setMediaItem(MediaItem.fromUri(videoUrl))
            prepare()
        }
    }

    val isVisible by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.find { it.index == itemIndex }
            if (itemInfo != null) {
                val viewportHeight = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
                val itemTop = itemInfo.offset
                val itemBottom = itemInfo.offset + itemInfo.size
                val visibleHeight = minOf(itemBottom, viewportHeight) - maxOf(itemTop, 0)
                visibleHeight > (itemInfo.size / 2)
            } else false
        }
    }

    LaunchedEffect(isVisible) {
        if (isVisible) exoPlayer.play() else exoPlayer.pause()
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(650.dp)
            .padding(horizontal = 40.dp, vertical = 30.dp)
            .aspectRatio(9f / 16f) 
            .clip(RoundedCornerShape(4.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { PlayerView(it).apply { player = exoPlayer; useController = false; resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM } },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun WatchFaceDialIndicator(rotation: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2
        drawCircle(color = Color.Black.copy(alpha = 0.15f), radius = radius, style = Stroke(width = 1.dp.toPx()))
        rotate(rotation) {
            for (i in 0 until 60) {
                val angle = (i * 6f - 90f) * (Math.PI / 180).toFloat()
                val isMajor = i % 5 == 0
                val tickLength = if (isMajor) 8.dp.toPx() else 4.dp.toPx()
                val start = Offset(center.x + (radius - tickLength) * cos(angle), center.y + (radius - tickLength) * sin(angle))
                val end = Offset(center.x + radius * cos(angle), center.y + radius * sin(angle))
                drawLine(color = if (isMajor) Color.Black else Color.LightGray, start = start, end = end, strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx())
            }
        }
        drawLine(color = Color(0xFFC5A059), start = center, end = Offset(center.x, center.y - radius + 4.dp.toPx()), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = Color.Black, radius = 4.dp.toPx())
    }
}

@Composable
fun ScrollytellingProductRow(product: ProductInfo, itemIndex: Int, lazyListState: LazyListState) {
    val progress by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.find { it.index == itemIndex }
            if (itemInfo != null) {
                val viewportHeight = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
                val itemCenter = itemInfo.offset + (itemInfo.size / 2)
                val viewportCenter = viewportHeight / 2
                val distance = (itemCenter - viewportCenter).toFloat()
                (distance / (viewportHeight / 2f)).coerceIn(-1f, 1f)
            } else 1f
        }
    }

    val (scale, alpha) = when {
        progress < 0 -> lerp(1f, 1.5f, progress.absoluteValue) to lerp(1f, 0f, progress.absoluteValue)
        else -> lerp(0.8f, 1f, 1f - progress) to lerp(0f, 1f, 1f - progress)
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 100.dp).graphicsLayer {
            scaleX = scale; scaleY = scale; this.alpha = alpha
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painter = painterResource(id = product.imageRes), contentDescription = null, modifier = Modifier.size(300.dp), contentScale = ContentScale.Fit)
        Spacer(modifier = Modifier.height(40.dp))
        Text(text = product.name.uppercase(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = product.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = product.price, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "ADD TO BAG",
            modifier = Modifier.clickable { }.drawBehind {
                val strokeWidth = 1.dp.toPx()
                val y = size.height - strokeWidth
                drawLine(Color.Black, Offset(0f, y), Offset(size.width, y), strokeWidth)
            }.padding(bottom = 4.dp),
            fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp
        )
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return (1 - fraction) * start + fraction * stop
}
