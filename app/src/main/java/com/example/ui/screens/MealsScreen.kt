package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CustomMealItemEntity
import com.example.data.local.entity.MealPlanEntity
import com.example.ui.components.Dish3DStagePlate
import com.example.ui.components.LightScreenBackdrop
import com.example.ui.components.MealThumbImage
import com.example.ui.components.dayFullLabel
import com.example.ui.components.dayShortLabel
import com.example.ui.components.dishDrawableRes
import com.example.ui.components.dishStyleLabel
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenBgSoft
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.CyanFrame
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SidebarNavyBottom
import com.example.ui.theme.SidebarNavyTop
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.WarningOrangeBgSoft
import com.example.ui.theme.WarningOrangeDark
import com.example.ui.theme.WarningOrangeMid
import kotlinx.coroutines.launch

data class QuickDishPreset(
    val id: String,
    val label: String,
    val mainDish: String,
    val sideDish: String,
    val dessert: String,
    val styleKey: String
)

private val ALGERIAN_QUICK_PRESETS = listOf(
    QuickDishPreset(
        id = "couscous",
        label = "Couscous",
        mainDish = "Couscous algérien aux légumes & poulet",
        sideDish = MealPlanEntity.DEFAULT_SIDE_DISH,
        dessert = "Pomme",
        styleKey = MealPlanEntity.STYLE_COUSCOUS
    ),
    QuickDishPreset(
        id = "tlitli",
        label = "Tlitli",
        mainDish = "Tlitli sauce blanche au poulet",
        sideDish = MealPlanEntity.DEFAULT_SIDE_DISH,
        dessert = "Yaourt",
        styleKey = MealPlanEntity.STYLE_TLITLI
    ),
    QuickDishPreset(
        id = "riz",
        label = "Riz",
        mainDish = "Riz safrané aux petits pois & poulet",
        sideDish = MealPlanEntity.DEFAULT_SIDE_DISH,
        dessert = "Banane",
        styleKey = MealPlanEntity.STYLE_RIZ
    ),
    QuickDishPreset(
        id = "lentilles",
        label = "Lentilles",
        mainDish = "Lentilles mijotées aux épices & légumes",
        sideDish = MealPlanEntity.DEFAULT_SIDE_DISH,
        dessert = "Pêche",
        styleKey = MealPlanEntity.STYLE_LOUBIA_LENTILLES
    ),
    QuickDishPreset(
        id = "loubia",
        label = "Loubia",
        mainDish = "Loubia algérienne sauce tomate & cumin",
        sideDish = MealPlanEntity.DEFAULT_SIDE_DISH,
        dessert = "Fromage",
        styleKey = MealPlanEntity.STYLE_LOUBIA_LENTILLES
    ),
    QuickDishPreset(
        id = "puree",
        label = "Purée",
        mainDish = "Purée maison & escalope dorée",
        sideDish = MealPlanEntity.DEFAULT_SIDE_DISH,
        dessert = "Jus (brique 33cl)",
        styleKey = MealPlanEntity.STYLE_PUREE
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealsScreen(
    meals: List<MealPlanEntity>,
    customItems: List<CustomMealItemEntity>,
    todayDayIndex: Int,
    onSaveMeal: (
        dayIndex: Int,
        mainDish: String,
        sideDish: String,
        dessert: String,
        dishStyleKey: String?,
        mainPhotoUri: String?,
        sidePhotoUri: String?,
        dessertPhotoUri: String?,
        isLastMinute: Boolean
    ) -> Unit,
    onSaveMealPhoto: suspend (Uri) -> String?,
    onAddCustomMealItem: (name: String, category: String, photoUri: String?, dishStyleKey: String) -> Unit,
    onDeleteCustomMealItem: (CustomMealItemEntity) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val orderedMeals = remember(meals) {
        val byDay = meals.associateBy { it.dayIndex }
        MealPlanEntity.defaultWeekMeals().map { fallback ->
            byDay[fallback.dayIndex] ?: fallback
        }
    }

    val customDishes = remember(customItems) {
        customItems.filter { it.category == CustomMealItemEntity.CATEGORY_MAIN }
    }
    val customSides = remember(customItems) {
        customItems.filter { it.category == CustomMealItemEntity.CATEGORY_SIDE }
    }
    val customDesserts = remember(customItems) {
        customItems.filter { it.category == CustomMealItemEntity.CATEGORY_DESSERT }
    }

    var selectedPreviewDay by remember(todayDayIndex) { mutableIntStateOf(todayDayIndex.coerceIn(0, 4)) }
    var expandedEditDay by remember { mutableIntStateOf(-1) }
    var quickEditTargetDay by remember { mutableStateOf<Int?>(null) }
    var activeCatalogTab by remember { mutableStateOf(CustomMealItemEntity.CATEGORY_MAIN) }
    var addDialogCategory by remember { mutableStateOf<String?>(null) }

    val previewMeal = orderedMeals.getOrNull(selectedPreviewDay) ?: orderedMeals.first()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isPhone = HorizonBreakpoints.isPhoneWidth(maxWidth)
        val isNarrowHeader = maxWidth < 500.dp
        val isWide = maxWidth >= 840.dp
        val hPad = if (isPhone) 14.dp else 24.dp

        LightScreenBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isPhone) Modifier else Modifier.statusBarsPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = hPad, vertical = if (isPhone) 12.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Responsive Header: Stacks action buttons cleanly below title on compact widths
            if (isNarrowHeader) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.mealsScreenTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.mealsScreenSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onResetDefaults,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("meals_reset_defaults_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = strings.mealsResetDefaultsButton,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Button(
                            onClick = { quickEditTargetDay = selectedPreviewDay },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WarningOrangeMid),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("meals_quick_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FlashOn,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.mealsQuickEditButton,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.mealsScreenTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.mealsScreenSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onResetDefaults,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("meals_reset_defaults_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = strings.mealsResetDefaultsButton,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.mealsResetDefaultsButton, maxLines = 1)
                        }

                        Button(
                            onClick = { quickEditTargetDay = selectedPreviewDay },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WarningOrangeMid),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("meals_quick_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FlashOn,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.mealsQuickEditButton,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Responsive "Plat du jour" 3D Hero Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SidebarNavyTop,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("meals_3d_preview_banner")
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(SidebarNavyTop, Color(0xFFD24A10), SidebarNavyBottom)
                            )
                        )
                        .padding(if (isPhone) 14.dp else 20.dp)
                ) {
                    val stackHeroVertically = maxWidth < 480.dp

                    val heroInfoColumn: @Composable (Modifier, Boolean) -> Unit = { colMod, centered ->
                        Column(
                            modifier = colMod,
                            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, if (centered) Alignment.CenterHorizontally else Alignment.Start),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = dayFullLabel(previewMeal.dayIndex, strings),
                                    color = CyanFrame,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (previewMeal.dayIndex == todayDayIndex) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AcceptedGreenMid.copy(alpha = 0.25f)
                                    ) {
                                        Text(
                                            text = strings.mealsTodayBadge,
                                            color = Color(0xFFBBF7D0),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                if (previewMeal.isLastMinuteModified) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = WarningOrangeMid.copy(alpha = 0.28f)
                                    ) {
                                        Text(
                                            text = strings.mealsModifiedBadge,
                                            color = Color(0xFFFDE68A),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = previewMeal.mainDish,
                                color = Color.White,
                                style = if (stackHeroVertically) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (!previewMeal.sidePhotoUri.isNullOrBlank() ||
                                            com.example.ui.components.sideDrawableRes(previewMeal.sideDish) != null
                                        ) {
                                            MealThumbImage(
                                                photoUri = previewMeal.sidePhotoUri,
                                                styleKey = previewMeal.dishStyleKey,
                                                contentDescription = previewMeal.sideDish,
                                                size = 26.dp,
                                                isSide = true,
                                                modifier = Modifier.border(1.dp, AcceptedGreenMid, CircleShape)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.RiceBowl,
                                                contentDescription = null,
                                                tint = CyanFrame,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "${strings.mealsSideDishLabel}: ${previewMeal.sideDish}",
                                            color = Color.White.copy(alpha = 0.90f),
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (!previewMeal.dessertPhotoUri.isNullOrBlank() ||
                                            com.example.ui.components.dessertDrawableRes(previewMeal.dessert) != null
                                        ) {
                                            MealThumbImage(
                                                photoUri = previewMeal.dessertPhotoUri,
                                                styleKey = previewMeal.dishStyleKey,
                                                contentDescription = previewMeal.dessert,
                                                size = 26.dp,
                                                isDessert = true,
                                                modifier = Modifier.border(1.dp, GoldAccent, CircleShape)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Icecream,
                                                contentDescription = null,
                                                tint = GoldAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "${strings.mealsDessertLabel}: ${previewMeal.dessert}",
                                            color = Color(0xFFFDE68A),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val heroDayTabs: @Composable () -> Unit = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MealPlanEntity.SCHOOL_DAY_INDICES.forEach { dayIdx ->
                                val isSelected = selectedPreviewDay == dayIdx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) PrimaryViolet else Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedPreviewDay = dayIdx }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayShortLabel(dayIdx, strings),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (stackHeroVertically) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Dish3DStagePlate(
                                styleKey = previewMeal.dishStyleKey,
                                customPhotoUri = previewMeal.mainPhotoUri,
                                contentDescription = previewMeal.mainDish,
                                plateSize = 108.dp,
                                selectionKey = "${previewMeal.dayIndex}_${previewMeal.dishStyleKey}_${previewMeal.mainPhotoUri}_${previewMeal.updatedAtMillis}",
                                onSwipeDayDelta = { delta ->
                                    selectedPreviewDay = (selectedPreviewDay + delta + 5) % 5
                                }
                            )
                            heroInfoColumn(Modifier.fillMaxWidth(), true)
                            heroDayTabs()
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                Dish3DStagePlate(
                                    styleKey = previewMeal.dishStyleKey,
                                    customPhotoUri = previewMeal.mainPhotoUri,
                                    contentDescription = previewMeal.mainDish,
                                    plateSize = 124.dp,
                                    selectionKey = "${previewMeal.dayIndex}_${previewMeal.dishStyleKey}_${previewMeal.mainPhotoUri}_${previewMeal.updatedAtMillis}",
                                    onSwipeDayDelta = { delta ->
                                        selectedPreviewDay = (selectedPreviewDay + delta + 5) % 5
                                    }
                                )
                                heroInfoColumn(Modifier.weight(1f), false)
                            }
                            heroDayTabs()
                        }
                    }
                }
            }

            // Custom Dishes, 2nd Courses & Desserts Catalog with Photos
            CustomMealsCatalogSection(
                activeTab = activeCatalogTab,
                onSelectTab = { activeCatalogTab = it },
                selectedDayIndex = selectedPreviewDay,
                selectedDayMeal = previewMeal,
                customDishes = customDishes,
                customSides = customSides,
                customDesserts = customDesserts,
                onAssignDishToDay = { dish ->
                    onSaveMeal(
                        selectedPreviewDay,
                        dish.name,
                        previewMeal.sideDish.ifBlank { MealPlanEntity.DEFAULT_SIDE_DISH },
                        previewMeal.dessert,
                        dish.dishStyleKey,
                        dish.photoUri,
                        previewMeal.sidePhotoUri,
                        previewMeal.dessertPhotoUri,
                        true
                    )
                },
                onAssignSideToDay = { item ->
                    onSaveMeal(
                        selectedPreviewDay,
                        previewMeal.mainDish,
                        item.name,
                        previewMeal.dessert,
                        previewMeal.dishStyleKey,
                        previewMeal.mainPhotoUri,
                        item.photoUri,
                        previewMeal.dessertPhotoUri,
                        true
                    )
                },
                onAssignDessertToDay = { item ->
                    onSaveMeal(
                        selectedPreviewDay,
                        previewMeal.mainDish,
                        previewMeal.sideDish.ifBlank { MealPlanEntity.DEFAULT_SIDE_DISH },
                        item.name,
                        previewMeal.dishStyleKey,
                        previewMeal.mainPhotoUri,
                        previewMeal.sidePhotoUri,
                        item.photoUri,
                        true
                    )
                },
                onDeleteCustomItem = onDeleteCustomMealItem
            )

            // 5-Day Meal Cards (Dimanche -> Jeudi)
            if (isWide) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    orderedMeals.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            pair.forEach { meal ->
                                MealDayEditorCard(
                                    meal = meal,
                                    customDishes = customDishes,
                                    customSides = customSides,
                                    customDesserts = customDesserts,
                                    isToday = meal.dayIndex == todayDayIndex,
                                    isSelectedPreview = meal.dayIndex == selectedPreviewDay,
                                    isEditing = expandedEditDay == meal.dayIndex,
                                    onSelectPreview = { selectedPreviewDay = meal.dayIndex },
                                    onToggleEdit = {
                                        selectedPreviewDay = meal.dayIndex
                                        expandedEditDay = if (expandedEditDay == meal.dayIndex) -1 else meal.dayIndex
                                    },
                                    onQuickEdit = {
                                        selectedPreviewDay = meal.dayIndex
                                        quickEditTargetDay = meal.dayIndex
                                    },
                                    onSave = { main, side, dessert, styleKey, mainPhotoUri, sidePhotoUri, dessertPhotoUri ->
                                        onSaveMeal(
                                            meal.dayIndex,
                                            main,
                                            side,
                                            dessert,
                                            styleKey,
                                            mainPhotoUri,
                                            sidePhotoUri,
                                            dessertPhotoUri,
                                            false
                                        )
                                        expandedEditDay = -1
                                        selectedPreviewDay = meal.dayIndex
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    orderedMeals.forEach { meal ->
                        MealDayEditorCard(
                            meal = meal,
                            customDishes = customDishes,
                            customSides = customSides,
                            customDesserts = customDesserts,
                            isToday = meal.dayIndex == todayDayIndex,
                            isSelectedPreview = meal.dayIndex == selectedPreviewDay,
                            isEditing = expandedEditDay == meal.dayIndex,
                            onSelectPreview = { selectedPreviewDay = meal.dayIndex },
                            onToggleEdit = {
                                selectedPreviewDay = meal.dayIndex
                                expandedEditDay = if (expandedEditDay == meal.dayIndex) -1 else meal.dayIndex
                            },
                            onQuickEdit = {
                                selectedPreviewDay = meal.dayIndex
                                quickEditTargetDay = meal.dayIndex
                            },
                            onSave = { main, side, dessert, styleKey, mainPhotoUri, sidePhotoUri, dessertPhotoUri ->
                                onSaveMeal(
                                    meal.dayIndex,
                                    main,
                                    side,
                                    dessert,
                                    styleKey,
                                    mainPhotoUri,
                                    sidePhotoUri,
                                    dessertPhotoUri,
                                    false
                                )
                                expandedEditDay = -1
                                selectedPreviewDay = meal.dayIndex
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(84.dp))
        }

        FloatingActionButton(
            onClick = { addDialogCategory = activeCatalogTab },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp)
                .testTag("meals_add_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = when (activeCatalogTab) {
                    CustomMealItemEntity.CATEGORY_DESSERT -> strings.mealsAddDessertButton
                    CustomMealItemEntity.CATEGORY_SIDE -> strings.mealsDialogAddSideTitle
                    else -> strings.mealsAddDishButton
                }
            )
        }
    }

    addDialogCategory?.let { initialCategory ->
        AddCustomMealItemDialog(
            initialCategory = initialCategory,
            onPickAndStorePhoto = onSaveMealPhoto,
            onSaveItem = { name, category, photoUri, styleKey ->
                onAddCustomMealItem(name, category, photoUri, styleKey)
                activeCatalogTab = category
                addDialogCategory = null
            },
            onDismiss = { addDialogCategory = null }
        )
    }

    quickEditTargetDay?.let { targetDay ->
        QuickMealEditSheet(
            meals = orderedMeals,
            customItems = customItems,
            initialDayIndex = targetDay,
            todayDayIndex = todayDayIndex,
            onApplyQuickChange = { dayIdx, main, side, dessert, styleKey, mainPhotoUri, sidePhotoUri, dessertPhotoUri ->
                onSaveMeal(dayIdx, main, side, dessert, styleKey, mainPhotoUri, sidePhotoUri, dessertPhotoUri, true)
                selectedPreviewDay = dayIdx
                quickEditTargetDay = null
            },
            onDismiss = { quickEditTargetDay = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomMealsCatalogSection(
    activeTab: String,
    onSelectTab: (String) -> Unit,
    selectedDayIndex: Int,
    selectedDayMeal: MealPlanEntity,
    customDishes: List<CustomMealItemEntity>,
    customSides: List<CustomMealItemEntity>,
    customDesserts: List<CustomMealItemEntity>,
    onAssignDishToDay: (CustomMealItemEntity) -> Unit,
    onAssignSideToDay: (CustomMealItemEntity) -> Unit,
    onAssignDessertToDay: (CustomMealItemEntity) -> Unit,
    onDeleteCustomItem: (CustomMealItemEntity) -> Unit
) {
    val strings = LocalHorizonStrings.current
    val dayShort = dayShortLabel(selectedDayIndex, strings)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_meals_catalog_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.mealsCatalogTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = strings.mealsCatalogSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Segmented Tabs: Plat principal vs 2ème plat vs Desserts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val dishTabSelected = activeTab == CustomMealItemEntity.CATEGORY_MAIN
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (dishTabSelected) PrimaryViolet else SoftLavender,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("catalog_tab_dishes")
                        .clickable { onSelectTab(CustomMealItemEntity.CATEGORY_MAIN) }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = "${strings.mealsTabDishes} (${customDishes.size})",
                            color = if (dishTabSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val sideTabSelected = activeTab == CustomMealItemEntity.CATEGORY_SIDE
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (sideTabSelected) AcceptedGreenMid else AcceptedGreenBgSoft,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("catalog_tab_sides")
                        .clickable { onSelectTab(CustomMealItemEntity.CATEGORY_SIDE) }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = "${strings.mealsTabSides} (${MealPlanEntity.ALL_SIDE_KEYS.size + customSides.size})",
                            color = if (sideTabSelected) Color.White else AcceptedGreenDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val dessertTabSelected = activeTab == CustomMealItemEntity.CATEGORY_DESSERT
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (dessertTabSelected) WarningOrangeMid else WarningOrangeBgSoft,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("catalog_tab_desserts")
                        .clickable { onSelectTab(CustomMealItemEntity.CATEGORY_DESSERT) }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = "${strings.mealsTabDesserts} (${MealPlanEntity.ALL_DESSERT_KEYS.size + customDesserts.size})",
                            color = if (dessertTabSelected) Color.White else WarningOrangeDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            val isMainTab = activeTab == CustomMealItemEntity.CATEGORY_MAIN
            val isSideTab = activeTab == CustomMealItemEntity.CATEGORY_SIDE
            val isDessertTab = activeTab == CustomMealItemEntity.CATEGORY_DESSERT
            val itemsToShow = when {
                isSideTab -> customSides
                isDessertTab -> customDesserts
                else -> customDishes
            }

            if (isSideTab) {
                Text(
                    text = strings.mealsBuiltInSidesLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AcceptedGreenDark
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealPlanEntity.ALL_SIDE_KEYS.forEach { sKey ->
                        val label = com.example.ui.components.sidePresetLabel(sKey, strings)
                        val isAssigned = selectedDayMeal.sideDish.equals(label, ignoreCase = true) ||
                            (selectedDayMeal.sidePhotoUri.isNullOrBlank() && MealPlanEntity.inferSideKey(selectedDayMeal.sideDish) == sKey)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isAssigned) AcceptedGreenMid else AcceptedGreenBgSoft,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isAssigned) 1.5.dp else 1.dp,
                                    color = if (isAssigned) AcceptedGreenDark else AcceptedGreenMid.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .testTag("builtin_side_chip_$sKey")
                                .clickable {
                                    onAssignSideToDay(
                                        CustomMealItemEntity(
                                            name = label,
                                            category = CustomMealItemEntity.CATEGORY_SIDE,
                                            photoUri = null
                                        )
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MealThumbImage(
                                    photoUri = null,
                                    styleKey = selectedDayMeal.dishStyleKey,
                                    contentDescription = label,
                                    size = 34.dp,
                                    isSide = true,
                                    sideKeyOrName = sKey
                                )
                                Text(
                                    text = label,
                                    color = if (isAssigned) Color.White else AcceptedGreenDark,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (isDessertTab) {
                Text(
                    text = strings.mealsBuiltInDessertsLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = WarningOrangeDark
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealPlanEntity.ALL_DESSERT_KEYS.forEach { dKey ->
                        val label = com.example.ui.components.dessertPresetLabel(dKey, strings)
                        val isAssigned = selectedDayMeal.dessert.equals(label, ignoreCase = true) ||
                            MealPlanEntity.inferDessertKey(selectedDayMeal.dessert) == dKey
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isAssigned) WarningOrangeMid else WarningOrangeBgSoft,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isAssigned) 1.5.dp else 1.dp,
                                    color = if (isAssigned) WarningOrangeDark else WarningOrangeMid.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .testTag("builtin_dessert_chip_$dKey")
                                .clickable {
                                    onAssignDessertToDay(
                                        CustomMealItemEntity(
                                            name = label,
                                            category = CustomMealItemEntity.CATEGORY_DESSERT,
                                            photoUri = null
                                        )
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MealThumbImage(
                                    photoUri = null,
                                    styleKey = selectedDayMeal.dishStyleKey,
                                    contentDescription = label,
                                    size = 34.dp,
                                    isDessert = true,
                                    dessertKeyOrName = dKey
                                )
                                Text(
                                    text = label,
                                    color = if (isAssigned) Color.White else WarningOrangeDark,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (itemsToShow.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            isSideTab -> strings.mealsCatalogEmptySides
                            isDessertTab -> strings.mealsCatalogEmptyDesserts
                            else -> strings.mealsCatalogEmptyDishes
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsToShow.forEach { item ->
                        val isAssigned = when {
                            isSideTab -> selectedDayMeal.sideDish.equals(item.name, ignoreCase = true)
                            isDessertTab -> selectedDayMeal.dessert.equals(item.name, ignoreCase = true)
                            else -> selectedDayMeal.mainDish.equals(item.name, ignoreCase = true)
                        }
                        val accentColor = when {
                            isSideTab -> AcceptedGreenMid
                            isDessertTab -> WarningOrangeMid
                            else -> PrimaryViolet
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isAssigned) SoftLavender else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isAssigned) {
                                        Modifier.border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                                    } else Modifier
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MealThumbImage(
                                    photoUri = item.photoUri,
                                    styleKey = item.dishStyleKey,
                                    contentDescription = item.name,
                                    size = 50.dp,
                                    isDessert = isDessertTab,
                                    isSide = isSideTab,
                                    sideKeyOrName = if (isSideTab) item.name.ifBlank { MealPlanEntity.SIDE_SALADE } else item.name,
                                    modifier = Modifier.border(
                                        1.5.dp,
                                        accentColor.copy(alpha = 0.5f),
                                        CircleShape
                                    )
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isMainTab) {
                                        Text(
                                            text = dishStyleLabel(item.dishStyleKey, strings),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PrimaryViolet
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accentColor,
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            when {
                                                isSideTab -> onAssignSideToDay(item)
                                                isDessertTab -> onAssignDessertToDay(item)
                                                else -> onAssignDishToDay(item)
                                            }
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = String.format(strings.mealsAssignToDayFmt, dayShort),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteCustomItem(item) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.deleteOption,
                                        tint = ErrorRedMid
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCustomMealItemDialog(
    initialCategory: String,
    onPickAndStorePhoto: suspend (Uri) -> String?,
    onSaveItem: (name: String, category: String, photoUri: String?, dishStyleKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val scope = rememberCoroutineScope()

    var category by remember(initialCategory) { mutableStateOf(initialCategory) }
    var nameInput by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var styleKey by remember { mutableStateOf(MealPlanEntity.STYLE_COUSCOUS) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val stored = onPickAndStorePhoto(uri)
                if (!stored.isNullOrBlank()) {
                    photoUri = stored
                }
            }
        }
    }

    val isMain = category == CustomMealItemEntity.CATEGORY_MAIN
    val isSide = category == CustomMealItemEntity.CATEGORY_SIDE
    val isDessert = category == CustomMealItemEntity.CATEGORY_DESSERT

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    isSide -> strings.mealsDialogAddSideTitle
                    isDessert -> strings.mealsDialogAddDessertTitle
                    else -> strings.mealsDialogAddDishTitle
                },
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Category toggle: Plat principal | 2ème plat | Desserts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isMain) PrimaryViolet else SoftLavender,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("dialog_cat_main")
                            .clickable { category = CustomMealItemEntity.CATEGORY_MAIN }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = strings.mealsTabDishes,
                                color = if (isMain) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSide) AcceptedGreenMid else AcceptedGreenBgSoft,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("dialog_cat_side")
                            .clickable { category = CustomMealItemEntity.CATEGORY_SIDE }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = strings.mealsTabSides,
                                color = if (isSide) Color.White else AcceptedGreenDark,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDessert) WarningOrangeMid else WarningOrangeBgSoft,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("dialog_cat_dessert")
                            .clickable { category = CustomMealItemEntity.CATEGORY_DESSERT }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = strings.mealsTabDesserts,
                                color = if (isDessert) Color.White else WarningOrangeDark,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Photo picker preview + action buttons (zero-permission PickVisualMedia)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MealThumbImage(
                            photoUri = photoUri,
                            styleKey = styleKey,
                            contentDescription = nameInput.ifBlank { strings.mealsItemPhotoLabel },
                            size = 86.dp,
                            isDessert = isDessert,
                            isSide = isSide,
                            sideKeyOrName = if (isSide) MealPlanEntity.SIDE_SALADE else nameInput,
                            modifier = Modifier.border(
                                2.dp,
                                when {
                                    isSide -> AcceptedGreenMid
                                    isDessert -> WarningOrangeMid
                                    else -> PrimaryViolet
                                },
                                CircleShape
                            )
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("custom_meal_pick_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (photoUri == null) strings.mealsChoosePhotoButton else strings.mealsChangePhotoButton,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (photoUri != null) {
                                TextButton(onClick = { photoUri = null }) {
                                    Text(strings.mealsRemovePhotoButton, color = ErrorRedMid)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        if (isMain) {
                            styleKey = MealPlanEntity.inferStyleKeyFromDish(it, 0)
                        }
                    },
                    label = { Text(strings.mealsItemNameLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = when {
                                isDessert -> Icons.Rounded.Icecream
                                isSide -> Icons.Rounded.RiceBowl
                                else -> Icons.Rounded.Restaurant
                            },
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_meal_name_input")
                )

                if (isMain) {
                    Text(
                        text = strings.mealsStyleVisualLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MealPlanEntity.ALL_STYLES.forEach { style ->
                            val selected = styleKey == style
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) PrimaryViolet else SoftLavender,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { styleKey = style }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = dishDrawableRes(style)),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                    )
                                    Text(
                                        text = dishStyleLabel(style, strings),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveItem(nameInput, category, photoUri, styleKey) },
                enabled = nameInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isSide -> AcceptedGreenMid
                        isDessert -> WarningOrangeMid
                        else -> PrimaryViolet
                    }
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("custom_meal_save_button")
            ) {
                Text(strings.saveButton, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelButton)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealDayEditorCard(
    meal: MealPlanEntity,
    customDishes: List<CustomMealItemEntity>,
    customSides: List<CustomMealItemEntity>,
    customDesserts: List<CustomMealItemEntity>,
    isToday: Boolean,
    isSelectedPreview: Boolean,
    isEditing: Boolean,
    onSelectPreview: () -> Unit,
    onToggleEdit: () -> Unit,
    onQuickEdit: () -> Unit,
    onSave: (
        mainDish: String,
        sideDish: String,
        dessert: String,
        styleKey: String,
        mainPhotoUri: String?,
        sidePhotoUri: String?,
        dessertPhotoUri: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    var mainInput by remember(meal.dayIndex, meal.mainDish, isEditing) { mutableStateOf(meal.mainDish) }
    var sideInput by remember(meal.dayIndex, meal.sideDish, isEditing) { mutableStateOf(meal.sideDish) }
    var dessertInput by remember(meal.dayIndex, meal.dessert, isEditing) { mutableStateOf(meal.dessert) }
    var styleKeyInput by remember(meal.dayIndex, meal.dishStyleKey, isEditing) { mutableStateOf(meal.dishStyleKey) }
    var mainPhotoInput by remember(meal.dayIndex, meal.mainPhotoUri, isEditing) { mutableStateOf(meal.mainPhotoUri) }
    var sidePhotoInput by remember(meal.dayIndex, meal.sidePhotoUri, isEditing) { mutableStateOf(meal.sidePhotoUri) }
    var dessertPhotoInput by remember(meal.dayIndex, meal.dessertPhotoUri, isEditing) { mutableStateOf(meal.dessertPhotoUri) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isSelectedPreview || isEditing) 8.dp else 4.dp,
        modifier = modifier
            .then(
                if (isSelectedPreview || isEditing) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = PrimaryViolet.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(22.dp)
                    )
                } else {
                    Modifier
                }
            )
            .testTag("meal_day_card_${meal.dayIndex}")
            .clickable { onSelectPreview() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Top Row: Thumbnail + Day Name + Wrapped Badges + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MealThumbImage(
                        photoUri = meal.mainPhotoUri,
                        styleKey = meal.dishStyleKey,
                        contentDescription = meal.mainDish,
                        size = 54.dp,
                        modifier = Modifier.border(2.dp, PrimaryViolet.copy(alpha = 0.35f), CircleShape)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FlowRow(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = dayFullLabel(meal.dayIndex, strings),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isToday) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = AcceptedGreenBgSoft
                                ) {
                                    Text(
                                        text = strings.mealsTodayBadge,
                                        color = AcceptedGreenDark,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (meal.isLastMinuteModified) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = WarningOrangeBgSoft
                                ) {
                                    Text(
                                        text = strings.mealsModifiedBadge,
                                        color = WarningOrangeDark,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = dishStyleLabel(meal.dishStyleKey, strings),
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryViolet,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WarningOrangeBgSoft,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("meal_quick_edit_day_${meal.dayIndex}")
                            .clickable { onQuickEdit() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FlashOn,
                                contentDescription = strings.mealsQuickEditButton,
                                tint = WarningOrangeDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.mealsQuickEditShort,
                                color = WarningOrangeDark,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleEdit,
                        modifier = Modifier.testTag("meal_edit_day_${meal.dayIndex}")
                    ) {
                        Icon(
                            imageVector = if (isEditing) Icons.Rounded.Close else Icons.Rounded.Edit,
                            contentDescription = strings.mealsEditDayButton,
                            tint = PrimaryViolet
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            if (!isEditing) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MealCourseRow(
                        icon = Icons.Rounded.Restaurant,
                        label = strings.mealsMainDishLabel,
                        value = meal.mainDish,
                        accentColor = PrimaryViolet,
                        photoUri = meal.mainPhotoUri
                    )
                    MealCourseRow(
                        icon = Icons.Rounded.RiceBowl,
                        label = strings.mealsSideDishLabel,
                        value = meal.sideDish,
                        accentColor = AcceptedGreenDark,
                        photoUri = meal.sidePhotoUri,
                        isSide = true
                    )
                    MealCourseRow(
                        icon = Icons.Rounded.Icecream,
                        label = strings.mealsDessertLabel,
                        value = meal.dessert,
                        accentColor = WarningOrangeDark,
                        photoUri = meal.dessertPhotoUri,
                        isDessert = true
                    )
                }
            }

            AnimatedVisibility(visible = isEditing) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (customDishes.isNotEmpty()) {
                        Text(
                            text = strings.mealsTabDishes,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryViolet
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            customDishes.forEach { dish ->
                                val selected = mainInput.equals(dish.name, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) PrimaryViolet else SoftLavender,
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            mainInput = dish.name
                                            styleKeyInput = dish.dishStyleKey
                                            mainPhotoInput = dish.photoUri
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MealThumbImage(
                                            photoUri = dish.photoUri,
                                            styleKey = dish.dishStyleKey,
                                            contentDescription = dish.name,
                                            size = 24.dp
                                        )
                                        Text(
                                            text = dish.name,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = mainInput,
                        onValueChange = {
                            mainInput = it
                            styleKeyInput = MealPlanEntity.inferStyleKeyFromDish(it, meal.dayIndex)
                            mainPhotoInput = null
                        },
                        label = { Text(strings.mealsMainDishLabel) },
                        leadingIcon = { Icon(Icons.Rounded.Restaurant, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("meal_main_input")
                    )

                    Text(
                        text = strings.mealsTabSides,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AcceptedGreenDark
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealPlanEntity.ALL_SIDE_KEYS.forEach { sKey ->
                            val label = com.example.ui.components.sidePresetLabel(sKey, strings)
                            val selected = sideInput.equals(label, ignoreCase = true) ||
                                (sidePhotoInput.isNullOrBlank() && MealPlanEntity.inferSideKey(sideInput) == sKey)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) AcceptedGreenMid else AcceptedGreenBgSoft,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        sideInput = label
                                        sidePhotoInput = null
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MealThumbImage(
                                        photoUri = null,
                                        styleKey = styleKeyInput,
                                        contentDescription = label,
                                        size = 24.dp,
                                        isSide = true,
                                        sideKeyOrName = sKey
                                    )
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else AcceptedGreenDark,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        customSides.forEach { sideItem ->
                            val selected = sideInput.equals(sideItem.name, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) AcceptedGreenMid else AcceptedGreenBgSoft,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        sideInput = sideItem.name
                                        sidePhotoInput = sideItem.photoUri
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MealThumbImage(
                                        photoUri = sideItem.photoUri,
                                        styleKey = sideItem.dishStyleKey,
                                        contentDescription = sideItem.name,
                                        size = 24.dp,
                                        isSide = true,
                                        sideKeyOrName = sideItem.name.ifBlank { MealPlanEntity.SIDE_SALADE }
                                    )
                                    Text(
                                        text = sideItem.name,
                                        color = if (selected) Color.White else AcceptedGreenDark,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sideInput,
                        onValueChange = {
                            sideInput = it
                            sidePhotoInput = null
                        },
                        label = { Text(strings.mealsSideDishLabel) },
                        leadingIcon = { Icon(Icons.Rounded.RiceBowl, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("meal_side_input")
                    )

                    Text(
                        text = strings.mealsTabDesserts,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = WarningOrangeDark
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealPlanEntity.ALL_DESSERT_KEYS.forEach { dKey ->
                            val label = com.example.ui.components.dessertPresetLabel(dKey, strings)
                            val selected = dessertInput.equals(label, ignoreCase = true) ||
                                (dessertPhotoInput.isNullOrBlank() && MealPlanEntity.inferDessertKey(dessertInput) == dKey)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) WarningOrangeMid else WarningOrangeBgSoft,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        dessertInput = label
                                        dessertPhotoInput = null
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MealThumbImage(
                                        photoUri = null,
                                        styleKey = styleKeyInput,
                                        contentDescription = label,
                                        size = 24.dp,
                                        isDessert = true,
                                        dessertKeyOrName = dKey
                                    )
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else WarningOrangeDark,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        customDesserts.forEach { item ->
                            val selected = dessertInput.equals(item.name, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) WarningOrangeMid else WarningOrangeBgSoft,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        dessertInput = item.name
                                        dessertPhotoInput = item.photoUri
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MealThumbImage(
                                        photoUri = item.photoUri,
                                        styleKey = item.dishStyleKey,
                                        contentDescription = item.name,
                                        size = 24.dp,
                                        isDessert = true
                                    )
                                    Text(
                                        text = item.name,
                                        color = if (selected) Color.White else WarningOrangeDark,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = dessertInput,
                        onValueChange = {
                            dessertInput = it
                            dessertPhotoInput = null
                        },
                        label = { Text(strings.mealsDessertLabel) },
                        leadingIcon = { Icon(Icons.Rounded.Icecream, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("meal_dessert_input")
                    )

                    Text(
                        text = strings.mealsStyleVisualLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealPlanEntity.ALL_STYLES.forEach { style ->
                            val selected = styleKeyInput == style
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) PrimaryViolet else SoftLavender,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { styleKeyInput = style }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = dishDrawableRes(style)),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                    )
                                    Text(
                                        text = dishStyleLabel(style, strings),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onToggleEdit) {
                            Text(strings.cancelButton)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onSave(
                                    mainInput,
                                    sideInput,
                                    dessertInput,
                                    styleKeyInput,
                                    mainPhotoInput,
                                    sidePhotoInput,
                                    dessertPhotoInput
                                )
                            },
                            enabled = mainInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("meal_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.mealsSaveDayButton, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealCourseRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    photoUri: String? = null,
    isDessert: Boolean = false,
    isSide: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val showPhotoThumb = !photoUri.isNullOrBlank() ||
            (isSide && com.example.ui.components.sideDrawableRes(value) != null) ||
            (isDessert && com.example.ui.components.dessertDrawableRes(value) != null)
        if (showPhotoThumb) {
            MealThumbImage(
                photoUri = photoUri,
                styleKey = MealPlanEntity.STYLE_COUSCOUS,
                contentDescription = value,
                size = 34.dp,
                isDessert = isDessert,
                isSide = isSide,
                modifier = Modifier.border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickMealEditSheet(
    meals: List<MealPlanEntity>,
    customItems: List<CustomMealItemEntity> = emptyList(),
    initialDayIndex: Int,
    todayDayIndex: Int,
    onApplyQuickChange: (
        dayIndex: Int,
        mainDish: String,
        sideDish: String,
        dessert: String,
        styleKey: String,
        mainPhotoUri: String?,
        sidePhotoUri: String?,
        dessertPhotoUri: String?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val byDay = remember(meals) { meals.associateBy { it.dayIndex } }
    val defaultsByDay = remember { MealPlanEntity.defaultWeekMeals().associateBy { it.dayIndex } }

    val customDishes = remember(customItems) {
        customItems.filter { it.category == CustomMealItemEntity.CATEGORY_MAIN }
    }
    val customSides = remember(customItems) {
        customItems.filter { it.category == CustomMealItemEntity.CATEGORY_SIDE }
    }
    val customDesserts = remember(customItems) {
        customItems.filter { it.category == CustomMealItemEntity.CATEGORY_DESSERT }
    }

    var selectedDay by remember(initialDayIndex) { mutableIntStateOf(initialDayIndex.coerceIn(0, 4)) }
    val baseMeal = byDay[selectedDay] ?: defaultsByDay[selectedDay] ?: MealPlanEntity.defaultWeekMeals().first()

    var mainDish by remember(selectedDay, baseMeal) { mutableStateOf(baseMeal.mainDish) }
    var sideDish by remember(selectedDay, baseMeal) { mutableStateOf(baseMeal.sideDish) }
    var dessert by remember(selectedDay, baseMeal) { mutableStateOf(baseMeal.dessert) }
    var styleKey by remember(selectedDay, baseMeal) { mutableStateOf(baseMeal.dishStyleKey) }
    var mainPhotoUri by remember(selectedDay, baseMeal) { mutableStateOf(baseMeal.mainPhotoUri) }
    var sidePhotoUri by remember(selectedDay, baseMeal) { mutableStateOf(baseMeal.sidePhotoUri) }
    var dessertPhotoUri by remember(selectedDay, baseMeal) { mutableStateOf(baseMeal.dessertPhotoUri) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarningOrangeBgSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlashOn,
                            contentDescription = null,
                            tint = WarningOrangeDark
                        )
                    }
                    Column {
                        Text(
                            text = strings.mealsQuickSheetTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = strings.mealsQuickSheetSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                }
            }

            // Day Selector Row (Dimanche -> Jeudi)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MealPlanEntity.SCHOOL_DAY_INDICES.forEach { dayIdx ->
                    val selected = selectedDay == dayIdx
                    val isToday = dayIdx == todayDayIndex
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) PrimaryViolet else SoftLavender,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (isToday && !selected) {
                                    Modifier.border(1.dp, AcceptedGreenMid, RoundedCornerShape(12.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .testTag("quick_meal_day_$dayIdx")
                            .clickable { selectedDay = dayIdx }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = dayShortLabel(dayIdx, strings),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // One-tap Algerian Specialty Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.mealsQuickPresetsLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ALGERIAN_QUICK_PRESETS.forEach { preset ->
                        val active = mainDish.equals(preset.mainDish, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) PrimaryViolet else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("quick_preset_${preset.id}")
                                .clickable {
                                    mainDish = preset.mainDish
                                    sideDish = preset.sideDish
                                    dessert = preset.dessert
                                    styleKey = preset.styleKey
                                    mainPhotoUri = null
                                    sidePhotoUri = null
                                    dessertPhotoUri = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = dishDrawableRes(preset.styleKey)),
                                    contentDescription = preset.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = preset.label,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 2ème plat (Salade fraîche par défaut + custom sides with photo)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.mealsTabSides,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AcceptedGreenDark
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealPlanEntity.ALL_SIDE_KEYS.forEach { sKey ->
                        val label = com.example.ui.components.sidePresetLabel(sKey, strings)
                        val active = sideDish.equals(label, ignoreCase = true) ||
                            (sidePhotoUri.isNullOrBlank() && MealPlanEntity.inferSideKey(sideDish) == sKey)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) AcceptedGreenMid else AcceptedGreenBgSoft,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    sideDish = label
                                    sidePhotoUri = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MealThumbImage(
                                    photoUri = null,
                                    styleKey = styleKey,
                                    contentDescription = label,
                                    size = 24.dp,
                                    isSide = true,
                                    sideKeyOrName = sKey
                                )
                                Text(
                                    text = label,
                                    color = if (active) Color.White else AcceptedGreenDark,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    customSides.forEach { item ->
                        val active = sideDish.equals(item.name, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) AcceptedGreenMid else AcceptedGreenBgSoft,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    sideDish = item.name
                                    sidePhotoUri = item.photoUri
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MealThumbImage(
                                    photoUri = item.photoUri,
                                    styleKey = item.dishStyleKey,
                                    contentDescription = item.name,
                                    size = 24.dp,
                                    isSide = true,
                                    sideKeyOrName = item.name.ifBlank { MealPlanEntity.SIDE_SALADE }
                                )
                                Text(
                                    text = item.name,
                                    color = if (active) Color.White else AcceptedGreenDark,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Built-in Photo Desserts + Custom Saved Dishes & Desserts quick chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.mealsBuiltInDessertsLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = WarningOrangeDark
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealPlanEntity.ALL_DESSERT_KEYS.forEach { dKey ->
                        val label = com.example.ui.components.dessertPresetLabel(dKey, strings)
                        val active = dessert.equals(label, ignoreCase = true) ||
                            (dessertPhotoUri.isNullOrBlank() && MealPlanEntity.inferDessertKey(dessert) == dKey)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) WarningOrangeMid else WarningOrangeBgSoft,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    dessert = label
                                    dessertPhotoUri = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MealThumbImage(
                                    photoUri = null,
                                    styleKey = styleKey,
                                    contentDescription = label,
                                    size = 24.dp,
                                    isDessert = true,
                                    dessertKeyOrName = dKey
                                )
                                Text(
                                    text = label,
                                    color = if (active) Color.White else WarningOrangeDark,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (customDishes.isNotEmpty() || customDesserts.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.mealsQuickPickSavedLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryViolet
                    )
                    if (customDishes.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            customDishes.forEach { dish ->
                                val active = mainDish.equals(dish.name, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) PrimaryViolet else SoftLavender,
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            mainDish = dish.name
                                            styleKey = dish.dishStyleKey
                                            mainPhotoUri = dish.photoUri
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MealThumbImage(
                                            photoUri = dish.photoUri,
                                            styleKey = dish.dishStyleKey,
                                            contentDescription = dish.name,
                                            size = 24.dp
                                        )
                                        Text(
                                            text = dish.name,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (customDesserts.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            customDesserts.forEach { item ->
                                val active = dessert.equals(item.name, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) WarningOrangeMid else WarningOrangeBgSoft,
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            dessert = item.name
                                            dessertPhotoUri = item.photoUri
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MealThumbImage(
                                            photoUri = item.photoUri,
                                            styleKey = item.dishStyleKey,
                                            contentDescription = item.name,
                                            size = 24.dp,
                                            isDessert = true
                                        )
                                        Text(
                                            text = item.name,
                                            color = if (active) Color.White else WarningOrangeDark,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live 3D Plate Preview + 3 Course Fields
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SidebarNavyTop)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Dish3DStagePlate(
                    styleKey = styleKey,
                    customPhotoUri = mainPhotoUri,
                    contentDescription = mainDish,
                    plateSize = 64.dp,
                    selectionKey = "${selectedDay}_${styleKey}_${mainPhotoUri}"
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dayFullLabel(selectedDay, strings),
                        color = CyanFrame,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = mainDish.ifBlank { strings.mealsMainDishLabel },
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedTextField(
                value = mainDish,
                onValueChange = {
                    mainDish = it
                    styleKey = MealPlanEntity.inferStyleKeyFromDish(it, selectedDay)
                    mainPhotoUri = null
                },
                label = { Text(strings.mealsMainDishLabel) },
                leadingIcon = { Icon(Icons.Rounded.Restaurant, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_meal_main_input")
            )

            OutlinedTextField(
                value = sideDish,
                onValueChange = {
                    sideDish = it
                    sidePhotoUri = null
                },
                label = { Text(strings.mealsSideDishLabel) },
                leadingIcon = { Icon(Icons.Rounded.RiceBowl, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_meal_side_input")
            )

            OutlinedTextField(
                value = dessert,
                onValueChange = {
                    dessert = it
                    dessertPhotoUri = null
                },
                label = { Text(strings.mealsDessertLabel) },
                leadingIcon = { Icon(Icons.Rounded.Icecream, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_meal_dessert_input")
            )

            Button(
                onClick = {
                    onApplyQuickChange(
                        selectedDay,
                        mainDish,
                        sideDish,
                        dessert,
                        styleKey,
                        mainPhotoUri,
                        sidePhotoUri,
                        dessertPhotoUri
                    )
                },
                enabled = mainDish.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarningOrangeMid),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("quick_meal_apply_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.mealsQuickApplyButton,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
