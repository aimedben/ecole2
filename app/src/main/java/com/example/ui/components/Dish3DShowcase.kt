package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.entity.MealPlanEntity
import com.example.ui.i18n.HorizonStrings
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.CyanFrame
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SidebarNavyBottom
import com.example.ui.theme.SidebarNavyTop
import com.example.ui.theme.WarningOrangeMid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@DrawableRes
fun dishDrawableRes(styleKey: String): Int = when (styleKey) {
    MealPlanEntity.STYLE_TLITLI -> R.drawable.dish_tlitli_3d_1796395433896
    MealPlanEntity.STYLE_RIZ -> R.drawable.dish_riz_3d_1796395434230
    MealPlanEntity.STYLE_LOUBIA_LENTILLES -> R.drawable.dish_loubia_3d_1796395434735
    MealPlanEntity.STYLE_PUREE -> R.drawable.dish_puree_3d_1796395435399
    else -> R.drawable.dish_couscous_3d_1796395432974
}

fun dishStyleLabel(styleKey: String, strings: HorizonStrings): String = when (styleKey) {
    MealPlanEntity.STYLE_TLITLI -> strings.dishStyleTlitli
    MealPlanEntity.STYLE_RIZ -> strings.dishStyleRiz
    MealPlanEntity.STYLE_LOUBIA_LENTILLES -> strings.dishStyleLoubia
    MealPlanEntity.STYLE_PUREE -> strings.dishStylePuree
    else -> strings.dishStyleCouscous
}

fun dayFullLabel(dayIndex: Int, strings: HorizonStrings): String = when (dayIndex) {
    0 -> strings.mealsDaySunday
    1 -> strings.mealsDayMonday
    2 -> strings.mealsDayTuesday
    3 -> strings.mealsDayWednesday
    else -> strings.mealsDayThursday
}

fun dayShortLabel(dayIndex: Int, strings: HorizonStrings): String = when (dayIndex) {
    0 -> strings.mealsDaySunShort
    1 -> strings.mealsDayMonShort
    2 -> strings.mealsDayTueShort
    3 -> strings.mealsDayWedShort
    else -> strings.mealsDayThuShort
}

@DrawableRes
fun dessertDrawableRes(dessertKeyOrName: String): Int? {
    val key = if (dessertKeyOrName in MealPlanEntity.ALL_DESSERT_KEYS) {
        dessertKeyOrName
    } else {
        MealPlanEntity.inferDessertKey(dessertKeyOrName)
    }
    return when (key) {
        MealPlanEntity.DESSERT_YAOURT -> R.drawable.img_dessert_yaourt_1796397486999
        MealPlanEntity.DESSERT_BANANE -> R.drawable.img_dessert_banane_1796397488429
        MealPlanEntity.DESSERT_POMME -> R.drawable.img_dessert_pomme_1796397488310
        MealPlanEntity.DESSERT_PECHE -> R.drawable.img_dessert_peche_1796397488717
        MealPlanEntity.DESSERT_FROMAGE -> R.drawable.img_dessert_fromage_1796397489263
        MealPlanEntity.DESSERT_JUS -> R.drawable.img_dessert_jus_1796397489316
        else -> null
    }
}

fun dessertPresetLabel(dessertKey: String, strings: HorizonStrings): String = when (dessertKey) {
    MealPlanEntity.DESSERT_YAOURT -> strings.dessertYaourt
    MealPlanEntity.DESSERT_BANANE -> strings.dessertBanane
    MealPlanEntity.DESSERT_POMME -> strings.dessertPomme
    MealPlanEntity.DESSERT_PECHE -> strings.dessertPeche
    MealPlanEntity.DESSERT_FROMAGE -> strings.dessertFromage
    MealPlanEntity.DESSERT_JUS -> strings.dessertJus
    else -> strings.mealsDessertLabel
}

@DrawableRes
fun sideDrawableRes(sideKeyOrName: String): Int? {
    val key = if (sideKeyOrName in MealPlanEntity.ALL_SIDE_KEYS) {
        sideKeyOrName
    } else {
        MealPlanEntity.inferSideKey(sideKeyOrName)
    }
    return when (key) {
        MealPlanEntity.SIDE_SALADE -> R.drawable.img_side_salade_1796398070862
        else -> null
    }
}

fun sidePresetLabel(sideKey: String, strings: HorizonStrings): String = when (sideKey) {
    MealPlanEntity.SIDE_SALADE -> strings.sideSalade
    else -> strings.mealsSideDishLabel
}

@Composable
fun MealThumbImage(
    photoUri: String?,
    styleKey: String,
    contentDescription: String,
    size: Dp,
    modifier: Modifier = Modifier,
    isDessert: Boolean = false,
    dessertKeyOrName: String = contentDescription,
    isSide: Boolean = false,
    sideKeyOrName: String = contentDescription
) {
    val context = LocalContext.current
    val bundledSideRes = if (isSide) sideDrawableRes(sideKeyOrName) else null
    val bundledDessertRes = if (isDessert) dessertDrawableRes(dessertKeyOrName) else null
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                when {
                    isSide -> AcceptedGreenMid.copy(alpha = 0.16f)
                    isDessert -> WarningOrangeMid.copy(alpha = 0.16f)
                    else -> PrimaryViolet.copy(alpha = 0.14f)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(photoUri)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else if (bundledSideRes != null) {
            Image(
                painter = painterResource(id = bundledSideRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else if (bundledDessertRes != null) {
            Image(
                painter = painterResource(id = bundledDessertRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else if (isSide) {
            Icon(
                imageVector = Icons.Rounded.RiceBowl,
                contentDescription = contentDescription,
                tint = AcceptedGreenMid,
                modifier = Modifier.size(size * 0.55f)
            )
        } else if (isDessert) {
            Icon(
                imageVector = Icons.Rounded.Icecream,
                contentDescription = contentDescription,
                tint = WarningOrangeMid,
                modifier = Modifier.size(size * 0.55f)
            )
        } else {
            Image(
                painter = painterResource(id = dishDrawableRes(styleKey)),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun Dish3DStagePlate(
    styleKey: String,
    contentDescription: String,
    plateSize: Dp,
    modifier: Modifier = Modifier,
    customPhotoUri: String? = null,
    selectionKey: Any = styleKey,
    onSwipeDayDelta: ((Int) -> Unit)? = null
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val infiniteTransition = rememberInfiniteTransition(label = "dish3dInfinite")

    val orbitPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitPhase"
    )

    val steamPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "steamPhase"
    )

    val haloPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloPulse"
    )

    var spinTrigger by remember { mutableIntStateOf(0) }
    var dragYaw by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(selectionKey) {
        spinTrigger += 1
    }

    val spinRotation by animateFloatAsState(
        targetValue = spinTrigger * 360f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 190f),
        label = "dishSpin"
    )

    val animatedDragYaw by animateFloatAsState(
        targetValue = dragYaw,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
        label = "dragYaw"
    )

    val floatOffsetDp = (sin(orbitPhase) * 5.5f)
    val tiltX = 9f + (cos(orbitPhase) * 4.5f)
    val tiltY = (sin(orbitPhase) * 11f) + animatedDragYaw + (spinRotation % 360f)
    val shadowScale = 1f - (floatOffsetDp / 55f)

    Box(
        modifier = modifier
            .size(plateSize + 24.dp)
            .pointerInput(onSwipeDayDelta) {
                var accumulatedDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { accumulatedDrag = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        accumulatedDrag += dragAmount
                        dragYaw = (accumulatedDrag * 0.28f).coerceIn(-38f, 38f)
                    },
                    onDragEnd = {
                        if (onSwipeDayDelta != null) {
                            when {
                                accumulatedDrag > 52f -> onSwipeDayDelta(-1)
                                accumulatedDrag < -52f -> onSwipeDayDelta(1)
                            }
                        }
                        dragYaw = 0f
                    },
                    onDragCancel = { dragYaw = 0f }
                )
            }
            .clickable {
                spinTrigger += 1
            },
        contentAlignment = Alignment.Center
    ) {
        // Ambient golden-cyan aura behind floating plate
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = (size.minDimension * 0.48f) * haloPulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldAccent.copy(alpha = 0.28f),
                        PrimaryViolet.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Dynamic 3D ground shadow scaling inversely with levitation height
            val shadowW = size.width * 0.66f * shadowScale
            val shadowH = size.height * 0.12f * shadowScale
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.48f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.90f),
                    radius = shadowW * 0.55f
                ),
                topLeft = Offset((size.width - shadowW) / 2f, size.height * 0.84f),
                size = Size(shadowW, shadowH)
            )
        }

        // Floating 3D-transformed dish medallion
        Box(
            modifier = Modifier
                .size(plateSize)
                .offset(y = floatOffsetDp.dp)
                .graphicsLayer {
                    cameraDistance = 12f * density
                    rotationX = tiltX
                    rotationY = tiltY
                },
            contentAlignment = Alignment.Center
        ) {
            // Outer 3D metallic-gold & sapphire rim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                GoldAccent.copy(alpha = 0.85f),
                                CyanFrame.copy(alpha = 0.65f),
                                PrimaryViolet.copy(alpha = 0.9f)
                            )
                        )
                    )
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(SidebarNavyTop),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = styleKey to customPhotoUri,
                    transitionSpec = {
                        (fadeIn(tween(260)) + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.72f)))
                            .togetherWith(fadeOut(tween(180)))
                    },
                    label = "dishArtTransition"
                ) { (targetStyle, targetPhotoUri) ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = dishDrawableRes(targetStyle)),
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                        if (!targetPhotoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(targetPhotoUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = contentDescription,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                // Subtle 3D glass rim specular arc
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.42f),
                                Color.Transparent
                            )
                        ),
                        startAngle = 205f,
                        sweepAngle = 110f,
                        useCenter = false,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        // Animated rising warm steam wisps above the bowl
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(plateSize * 0.42f)
                .align(Alignment.TopCenter)
        ) {
            val w = size.width
            val h = size.height
            listOf(0.36f, 0.50f, 0.64f).forEachIndexed { idx, xFraction ->
                val phase = (steamPhase + idx * 0.33f) % 1f
                val alpha = sin(phase * PI).toFloat().coerceIn(0f, 1f) * 0.36f
                val startX = w * xFraction
                val startY = h * (0.95f - phase * 0.78f)
                val wave = sin(phase * 2f * PI).toFloat() * 7.dp.toPx()
                val path = Path().apply {
                    moveTo(startX, startY)
                    quadraticTo(
                        startX + wave,
                        startY - h * 0.16f,
                        startX - wave * 0.6f,
                        startY - h * 0.34f
                    )
                }
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = alpha),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeMeals3DShowcaseCard(
    meals: List<MealPlanEntity>,
    todayDayIndex: Int,
    compact: Boolean,
    onOpenMealsManager: () -> Unit,
    onQuickEditDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    var selectedDayIndex by remember(todayDayIndex) { mutableIntStateOf(todayDayIndex.coerceIn(0, 4)) }
    val mealMap = remember(meals) {
        meals.associateBy { it.dayIndex }
    }
    val fallbackMeals = remember { MealPlanEntity.defaultWeekMeals().associateBy { it.dayIndex } }
    val activeMeal = mealMap[selectedDayIndex] ?: fallbackMeals[selectedDayIndex] ?: MealPlanEntity.defaultWeekMeals().first()

    val cycleDay: (Int) -> Unit = { delta ->
        selectedDayIndex = (selectedDayIndex + delta + 5) % 5
    }

    Surface(
        modifier = modifier.testTag("home_meals_3d_card"),
        shape = RoundedCornerShape(if (compact) 22.dp else 24.dp),
        color = SidebarNavyTop,
        shadowElevation = 10.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            SidebarNavyTop,
                            Color(0xFFD24A10),
                            SidebarNavyBottom
                        )
                    )
                )
                .padding(horizontal = if (compact) 12.dp else 14.dp, vertical = if (compact) 10.dp else 12.dp)
        ) {
            val isVeryNarrow = maxWidth < 330.dp
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
            ) {
                // Top Header + Quick Action Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (compact) 28.dp else 32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(GoldAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.homeMenuHeader,
                                color = Color.White,
                                style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${dayFullLabel(selectedDayIndex, strings)} • ${dishStyleLabel(activeMeal.dishStyleKey, strings)}",
                                color = CyanFrame.copy(alpha = 0.92f),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = WarningOrangeMid.copy(alpha = 0.22f),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .testTag("home_meal_quick_edit_button")
                                .clickable { onQuickEditDay(selectedDayIndex) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FlashOn,
                                    contentDescription = strings.mealsQuickEditButton,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                if (!compact) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = strings.mealsQuickEditShort,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(50))
                                .testTag("home_meal_manage_button")
                                .clickable { onOpenMealsManager() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestaurantMenu,
                                    contentDescription = strings.homeMenuManageAction,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (compact) strings.navMeals else strings.homeMenuManageAction,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 3D Floating Algerian Dish + Main / Side / Dessert details
                val detailsContent: @Composable (Modifier) -> Unit = { colMod ->
                    Column(
                        modifier = colMod,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (selectedDayIndex == todayDayIndex) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = AcceptedGreenMid.copy(alpha = 0.24f),
                                    modifier = Modifier.border(
                                        1.dp,
                                        AcceptedGreenMid.copy(alpha = 0.6f),
                                        RoundedCornerShape(50)
                                    )
                                ) {
                                    Text(
                                        text = strings.mealsTodayBadge,
                                        color = Color(0xFFBBF7D0),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (activeMeal.isLastMinuteModified) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = WarningOrangeMid.copy(alpha = 0.28f),
                                    modifier = Modifier.border(
                                        1.dp,
                                        GoldAccent.copy(alpha = 0.65f),
                                        RoundedCornerShape(50)
                                    )
                                ) {
                                    Text(
                                        text = strings.mealsModifiedBadge,
                                        color = Color(0xFFFDE68A),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = activeMeal.mainDish,
                            color = Color.White,
                            style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (!activeMeal.sidePhotoUri.isNullOrBlank() || sideDrawableRes(activeMeal.sideDish) != null) {
                                MealThumbImage(
                                    photoUri = activeMeal.sidePhotoUri,
                                    styleKey = activeMeal.dishStyleKey,
                                    contentDescription = activeMeal.sideDish,
                                    size = 20.dp,
                                    isSide = true
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.RiceBowl,
                                    contentDescription = null,
                                    tint = CyanFrame,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = activeMeal.sideDish,
                                color = Color.White.copy(alpha = 0.88f),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (!activeMeal.dessertPhotoUri.isNullOrBlank() || dessertDrawableRes(activeMeal.dessert) != null) {
                                MealThumbImage(
                                    photoUri = activeMeal.dessertPhotoUri,
                                    styleKey = activeMeal.dishStyleKey,
                                    contentDescription = activeMeal.dessert,
                                    size = 20.dp,
                                    isDessert = true
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Icecream,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = activeMeal.dessert,
                                color = Color(0xFFFDE68A),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (isVeryNarrow) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Dish3DStagePlate(
                            styleKey = activeMeal.dishStyleKey,
                            customPhotoUri = activeMeal.mainPhotoUri,
                            contentDescription = activeMeal.mainDish,
                            plateSize = 84.dp,
                            selectionKey = "${activeMeal.dayIndex}_${activeMeal.dishStyleKey}_${activeMeal.mainPhotoUri}_${activeMeal.updatedAtMillis}",
                            onSwipeDayDelta = cycleDay
                        )
                        detailsContent(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)
                    ) {
                        Dish3DStagePlate(
                            styleKey = activeMeal.dishStyleKey,
                            customPhotoUri = activeMeal.mainPhotoUri,
                            contentDescription = activeMeal.mainDish,
                            plateSize = if (compact) 84.dp else 104.dp,
                            selectionKey = "${activeMeal.dayIndex}_${activeMeal.dishStyleKey}_${activeMeal.mainPhotoUri}_${activeMeal.updatedAtMillis}",
                            onSwipeDayDelta = cycleDay
                        )
                        detailsContent(Modifier.weight(1f))
                    }
                }

                // 5-Day Interactive Pill Selector (Dim -> Jeu)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealPlanEntity.SCHOOL_DAY_INDICES.forEach { dayIdx ->
                        val selected = selectedDayIndex == dayIdx
                        val isToday = dayIdx == todayDayIndex
                        val pillBg = when {
                            selected -> Brush.horizontalGradient(listOf(PrimaryViolet, com.example.ui.theme.PrimaryBlue))
                            isToday -> Brush.horizontalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.16f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            )
                            else -> Brush.horizontalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.08f)
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(pillBg)
                                .then(
                                    if (isToday && !selected) {
                                        Modifier.border(
                                            1.dp,
                                            AcceptedGreenMid.copy(alpha = 0.6f),
                                            RoundedCornerShape(10.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("home_meal_day_tab_$dayIdx")
                                .clickable { selectedDayIndex = dayIdx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayShortLabel(dayIdx, strings),
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
