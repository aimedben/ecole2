package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cast.CastConnectionState
import com.example.cast.TvCastEvent
import com.example.data.local.entity.CustomMealItemEntity
import com.example.data.local.entity.MealPlanEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.security.ArchiveInspectionResult
import com.example.security.configureAppCheck
import com.example.ui.components.CastDevicePickerSheet
import com.example.ui.components.CastStatusButton
import com.example.ui.components.HorizonSidebarItems
import com.example.ui.components.SchoolSidebar
import com.example.ui.i18n.LocalHorizonLanguage
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.navigation.AppRoute
import com.example.ui.screens.ArchiveRestoreConfirmationDialog
import com.example.ui.screens.CheckInScreen
import com.example.ui.screens.ClassesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FaceCaptureDialogScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MealsScreen
import com.example.ui.screens.QuickMealEditSheet
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.TvDisplayScreen
import com.example.ui.theme.EcoleHorizonTheme
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.ScreenWidthClass
import com.example.ui.theme.SidebarInactiveText
import com.example.ui.theme.SidebarNavyBottom
import com.example.ui.theme.SidebarNavyTop
import com.example.ui.viewmodel.CheckInScreenState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val horizonStrings = remember(settings.language) { stringsForLanguage(settings.language) }
            val layoutDirection = if (settings.language.equals("AR", ignoreCase = true)) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(
                LocalHorizonStrings provides horizonStrings,
                LocalHorizonLanguage provides settings.language,
                LocalLayoutDirection provides layoutDirection
            ) {
                EcoleHorizonTheme(themeMode = settings.themeMode) {
                    EcoleHorizonApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun EcoleHorizonApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshVoiceAvailability()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val classes by viewModel.classes.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val allAttendance by viewModel.allAttendance.collectAsStateWithLifecycle()
    val todayAttendance by viewModel.todayAttendance.collectAsStateWithLifecycle()
    val latestToday by viewModel.latestTodayAttendance.collectAsStateWithLifecycle()
    val currentTime by viewModel.currentTime.collectAsStateWithLifecycle()
    val shortDate by viewModel.currentShortDate.collectAsStateWithLifecycle()
    val fullDate by viewModel.currentFullDate.collectAsStateWithLifecycle()
    val checkInState by viewModel.checkInState.collectAsStateWithLifecycle()
    val isCameraScanningActive by viewModel.isCameraScanningActive.collectAsStateWithLifecycle()
    val detectedFaceBoxes by viewModel.detectedFaceBoxes.collectAsStateWithLifecycle()
    val historySummary by viewModel.historySummary.collectAsStateWithLifecycle()
    val weeklyTrend by viewModel.weeklyTrend.collectAsStateWithLifecycle()
    val classDistribution by viewModel.classDistribution.collectAsStateWithLifecycle()
    val backups by viewModel.backups.collectAsStateWithLifecycle()
    val weeklyMeals by viewModel.weeklyMeals.collectAsStateWithLifecycle()
    val customMealItems by viewModel.customMealItems.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val castState by viewModel.castState.collectAsStateWithLifecycle()
    val activeTvOverlayEvent by viewModel.activeTvOverlayEvent.collectAsStateWithLifecycle()
    val remoteLiveStreamUrl by viewModel.remoteLiveStreamUrl.collectAsStateWithLifecycle()
    val remoteTvStatus by viewModel.remoteTvStatus.collectAsStateWithLifecycle()
    val tvReceiverListening by viewModel.tvReceiverListening.collectAsStateWithLifecycle()
    val zeroPhotosVerified by viewModel.zeroPhotosVerified.collectAsStateWithLifecycle()

    val todayMealDayIndex = remember(shortDate) { MealPlanEntity.currentSchoolDayIndex() }
    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.CheckIn) }
    var previousRoute by remember { mutableStateOf<AppRoute>(AppRoute.CheckIn) }
    var isKioskLocked by remember { mutableStateOf(false) }
    var isScanFullscreen by remember { mutableStateOf(false) }
    var showUnlockDialog by remember { mutableStateOf(false) }
    var showCastPickerSheet by remember { mutableStateOf(false) }
    var homeQuickEditMealDay by remember { mutableStateOf<Int?>(null) }
    var activeCaptureStudent by remember { mutableStateOf<StudentEntity?>(null) }

    var pendingCsvDateKey by remember { mutableStateOf<String?>(null) }
    var pendingExportPassword by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var pendingImportedRawText by remember { mutableStateOf<String?>(null) }
    var confirmedImportPayload by remember { mutableStateOf<ArchiveInspectionResult.Valid?>(null) }
    var importPasswordError by remember { mutableStateOf<String?>(null) }

    val strings = LocalHorizonStrings.current

    val encryptedArchiveExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val params = pendingExportPassword
        pendingExportPassword = null
        if (uri != null && params != null) {
            scope.launch {
                val content = viewModel.generateEncryptedArchive(params.first, params.second)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
                viewModel.showMessage(strings.archiveExportSuccess)
            }
        }
    }

    val encryptedArchiveImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val raw = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (raw != null) {
                importPasswordError = null
                pendingImportedRawText = raw
            } else {
                viewModel.showMessage(strings.fileReadError)
            }
        }
    }

    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = viewModel.generateCsvExport(pendingCsvDateKey)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray())
                }
                viewModel.showMessage(strings.csvExportSuccess)
            }
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    fun navigateTo(route: AppRoute) {
        if (isKioskLocked && route != AppRoute.CheckIn && route != AppRoute.TvDisplay) {
            showUnlockDialog = true
            return
        }
        if (route != currentRoute) {
            previousRoute = currentRoute
            currentRoute = route
        }
        if (route != AppRoute.CheckIn) {
            isScanFullscreen = false
        }
        navController.navigate(route) {
            popUpTo(AppRoute.CheckIn) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute != AppRoute.CheckIn && isCameraScanningActive) {
            viewModel.setCameraScanningActive(false)
        }
    }

    BackHandler(enabled = currentRoute != AppRoute.CheckIn && currentRoute != AppRoute.TvDisplay && !isKioskLocked) {
        val target = if (previousRoute != currentRoute && previousRoute != AppRoute.TvDisplay) {
            previousRoute
        } else {
            AppRoute.CheckIn
        }
        navigateTo(target)
    }

    val activeStudentCount = remember(students) { students.count { it.isActive } }
    val todayPresentCount = todayAttendance.size
    val todayAbsentCount = (activeStudentCount - todayPresentCount).coerceAtLeast(0)
    val todayRatePercent = if (activeStudentCount > 0) {
        ((todayPresentCount * 100f) / activeStudentCount).toInt()
    } else 0

    val hideSidebarForScreen = currentRoute == AppRoute.TvDisplay ||
        (currentRoute == AppRoute.CheckIn && (checkInState !is CheckInScreenState.Detecting || isScanFullscreen)) ||
        isKioskLocked

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthClass = HorizonBreakpoints.classifyWidth(maxWidth)
        val isShortLandscapePhone = maxWidth >= 600.dp && maxHeight < 460.dp
        val useTabletSidebarShell = widthClass != ScreenWidthClass.COMPACT && !isShortLandscapePhone

        if (useTabletSidebarShell) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (!hideSidebarForScreen) {
                        SchoolSidebar(
                            currentRoute = currentRoute,
                            schoolDisplayName = settings.schoolName.ifBlank { strings.appName },
                            onNavigate = { navigateTo(it) },
                            onKioskToggle = {
                                isKioskLocked = true
                                navigateTo(AppRoute.CheckIn)
                                viewModel.showMessage(strings.kioskLockedSnackbar)
                            },
                            isKioskLocked = isKioskLocked,
                            castState = castState,
                            onCastToTv = {
                                viewModel.castDashboardAndMealsNow()
                                navigateTo(AppRoute.TvDisplay)
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        AppNavHost(
                            navController = navController,
                            viewModel = viewModel,
                            settings = settings,
                            castState = castState,
                            activeTvOverlayEvent = activeTvOverlayEvent,
                            remoteLiveStreamUrl = remoteLiveStreamUrl,
                            remoteTvStatus = remoteTvStatus,
                            tvReceiverListening = tvReceiverListening,
                            zeroPhotosVerified = zeroPhotosVerified,
                            classes = classes,
                            students = students,
                            allAttendance = allAttendance,
                            todayAttendance = todayAttendance,
                            latestToday = latestToday,
                            currentTime = currentTime,
                            shortDate = shortDate,
                            fullDate = fullDate,
                            checkInState = checkInState,
                            isCameraScanningActive = isCameraScanningActive,
                            detectedFaceBoxes = detectedFaceBoxes,
                            historySummary = historySummary,
                            weeklyTrend = weeklyTrend,
                            classDistribution = classDistribution,
                            backups = backups,
                            weeklyMeals = weeklyMeals,
                            customMealItems = customMealItems,
                            todayMealDayIndex = todayMealDayIndex,
                            todayPresentCount = todayPresentCount,
                            todayAbsentCount = todayAbsentCount,
                            todayRatePercent = todayRatePercent,
                            showInlineCastButton = true,
                            isScanFullscreen = isScanFullscreen,
                            onToggleScanFullscreen = { isScanFullscreen = it },
                            onNavigate = ::navigateTo,
                            onOpenCastSheet = { showCastPickerSheet = true },
                            onQuickEditMealDay = { dayIdx ->
                                if (isKioskLocked) showUnlockDialog = true else homeQuickEditMealDay = dayIdx
                            },
                            onStartFaceCapture = { stu -> activeCaptureStudent = stu },
                            onRequestExportArchive = { pwd, includeAtt ->
                                pendingExportPassword = pwd to includeAtt
                                encryptedArchiveExportLauncher.launch("ecole_profils.ehbackup")
                            },
                            onRequestImportArchive = {
                                encryptedArchiveImportLauncher.launch(arrayOf("*/*"))
                            },
                            onExportCsv = { dateKey ->
                                pendingCsvDateKey = dateKey
                                csvExportLauncher.launch("ecole_pointages.csv")
                            },
                            onExportDualDatabases = { viewModel.exportDualDatabases() }
                        )

                        if (isKioskLocked && currentRoute == AppRoute.CheckIn) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SidebarNavyTop.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(16.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showUnlockDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = strings.unlockAdminDesc,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.adminButtonLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val compactBottomRoutes = remember {
                val allowed = setOf(
                    AppRoute.CheckIn,
                    AppRoute.Meals,
                    AppRoute.Dashboard,
                    AppRoute.Students,
                    AppRoute.Settings
                )
                HorizonSidebarItems.filter { it.route in allowed }
            }

            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = !hideSidebarForScreen,
                drawerContent = {
                    SchoolSidebar(
                        currentRoute = currentRoute,
                        schoolDisplayName = settings.schoolName.ifBlank { strings.appName },
                        onNavigate = { route ->
                            scope.launch { drawerState.close() }
                            navigateTo(route)
                        },
                        onKioskToggle = {
                            scope.launch { drawerState.close() }
                            isKioskLocked = true
                            navigateTo(AppRoute.CheckIn)
                            viewModel.showMessage(strings.kioskLockedSnackbar)
                        },
                        isKioskLocked = isKioskLocked,
                        castState = castState,
                        onCastToTv = {
                            scope.launch { drawerState.close() }
                            viewModel.castDashboardAndMealsNow()
                            navigateTo(AppRoute.TvDisplay)
                        }
                    )
                }
            ) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (!hideSidebarForScreen) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(listOf(SidebarNavyTop, SidebarNavyBottom))
                                    )
                                    .statusBarsPadding()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (currentRoute != AppRoute.CheckIn) {
                                        IconButton(onClick = { navigateTo(AppRoute.CheckIn) }) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = strings.backToCheckInDesc,
                                                tint = Color.White
                                            )
                                        }
                                    }
                                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Menu,
                                            contentDescription = strings.mainMenuDesc,
                                            tint = Color.White
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = settings.schoolName.ifBlank { strings.appName },
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    CastStatusButton(
                                        castState = castState,
                                        onClick = { showCastPickerSheet = true },
                                        compact = true
                                    )
                                }
                            }
                        }
                    },
                    bottomBar = {
                        if (!hideSidebarForScreen && !isShortLandscapePhone) {
                            // Keep bottom navigation bar strictly LTR even in Arabic RTL so tabs never mirror
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                NavigationBar(
                                    containerColor = SidebarNavyTop,
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                ) {
                                    compactBottomRoutes.forEach { item ->
                                        val selected = currentRoute == item.route
                                        val itemLabel = item.labelSelector(strings)
                                        val shortLabel = when (item.route) {
                                            AppRoute.Dashboard -> strings.navDashboardShort
                                            AppRoute.Settings -> strings.navSettingsShort
                                            else -> itemLabel
                                        }
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTo(item.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = itemLabel
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = shortLabel,
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = Color.White,
                                                selectedTextColor = Color.White,
                                                indicatorColor = PrimaryViolet,
                                                unselectedIconColor = SidebarInactiveText,
                                                unselectedTextColor = SidebarInactiveText
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AppNavHost(
                            navController = navController,
                            viewModel = viewModel,
                            settings = settings,
                            castState = castState,
                            activeTvOverlayEvent = activeTvOverlayEvent,
                            remoteLiveStreamUrl = remoteLiveStreamUrl,
                            remoteTvStatus = remoteTvStatus,
                            tvReceiverListening = tvReceiverListening,
                            zeroPhotosVerified = zeroPhotosVerified,
                            classes = classes,
                            students = students,
                            allAttendance = allAttendance,
                            todayAttendance = todayAttendance,
                            latestToday = latestToday,
                            currentTime = currentTime,
                            shortDate = shortDate,
                            fullDate = fullDate,
                            checkInState = checkInState,
                            isCameraScanningActive = isCameraScanningActive,
                            detectedFaceBoxes = detectedFaceBoxes,
                            historySummary = historySummary,
                            weeklyTrend = weeklyTrend,
                            classDistribution = classDistribution,
                            backups = backups,
                            weeklyMeals = weeklyMeals,
                            customMealItems = customMealItems,
                            todayMealDayIndex = todayMealDayIndex,
                            todayPresentCount = todayPresentCount,
                            todayAbsentCount = todayAbsentCount,
                            todayRatePercent = todayRatePercent,
                            showInlineCastButton = false,
                            isScanFullscreen = isScanFullscreen,
                            onToggleScanFullscreen = { isScanFullscreen = it },
                            onNavigate = ::navigateTo,
                            onOpenCastSheet = { showCastPickerSheet = true },
                            onQuickEditMealDay = { dayIdx ->
                                if (isKioskLocked) showUnlockDialog = true else homeQuickEditMealDay = dayIdx
                            },
                            onStartFaceCapture = { stu -> activeCaptureStudent = stu },
                            onRequestExportArchive = { pwd, includeAtt ->
                                pendingExportPassword = pwd to includeAtt
                                encryptedArchiveExportLauncher.launch("ecole_profils.ehbackup")
                            },
                            onRequestImportArchive = {
                                encryptedArchiveImportLauncher.launch(arrayOf("*/*"))
                            },
                            onExportCsv = { dateKey ->
                                pendingCsvDateKey = dateKey
                                csvExportLauncher.launch("ecole_pointages.csv")
                            },
                            onExportDualDatabases = { viewModel.exportDualDatabases() }
                        )

                        if (isKioskLocked && currentRoute == AppRoute.CheckIn) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SidebarNavyTop.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(14.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showUnlockDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = strings.unlockAdminDesc,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.adminButtonLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dedicated biometric face capture camera modal (zero photos saved!)
    activeCaptureStudent?.let { stu ->
        FaceCaptureDialogScreen(
            studentName = stu.fullName,
            studentClass = stu.className,
            useFrontCamera = settings.useFrontCamera,
            faceEngine = viewModel.faceEngine,
            onEmbeddingCaptured = { encryptedEmbedding ->
                viewModel.enrollEncryptedFaceVector(stu.id, encryptedEmbedding)
            },
            onDismiss = { activeCaptureStudent = null }
        )
    }

    // YouTube-style Cast Device Picker Sheet
    if (showCastPickerSheet) {
        CastDevicePickerSheet(
            castState = castState,
            onStartDiscovery = viewModel::startCastDiscovery,
            onStopDiscovery = viewModel::stopCastDiscovery,
            onSelectDevice = viewModel::connectCastDevice,
            onConnectDirectIp = viewModel::connectCastIp,
            onDisconnect = viewModel::disconnectCast,
            onTestBroadcast = viewModel::sendTestTvBroadcast,
            onOpenLocalTvMode = { navigateTo(AppRoute.TvDisplay) },
            onDismiss = { showCastPickerSheet = false }
        )
    }

    // Quick Last-Minute Meal Modification Sheet triggered from Home 3D Card
    homeQuickEditMealDay?.let { targetDay ->
        QuickMealEditSheet(
            meals = weeklyMeals,
            customItems = customMealItems,
            initialDayIndex = targetDay,
            todayDayIndex = todayMealDayIndex,
            onApplyQuickChange = { dayIdx, main, side, dessert, styleKey, mainPhotoUri, sidePhotoUri, dessertPhotoUri ->
                viewModel.saveDayMeal(
                    dayIndex = dayIdx,
                    mainDish = main,
                    sideDish = side,
                    dessert = dessert,
                    dishStyleKey = styleKey,
                    mainPhotoUri = mainPhotoUri,
                    sidePhotoUri = sidePhotoUri,
                    dessertPhotoUri = dessertPhotoUri,
                    isLastMinute = true
                )
                homeQuickEditMealDay = null
            },
            onDismiss = { homeQuickEditMealDay = null }
        )
    }

    // Import Password prompt for SAF .ehbackup file
    pendingImportedRawText?.let { raw ->
        var password by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pendingImportedRawText = null },
            title = { Text(strings.importDialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(strings.importDialogSubtitle)
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            importPasswordError = null
                        },
                        label = { Text(strings.passwordLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    importPasswordError?.let {
                        Text(it, color = ErrorRedMid, style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when (val res = viewModel.inspectArchive(raw, password)) {
                            is ArchiveInspectionResult.Valid -> {
                                pendingImportedRawText = null
                                confirmedImportPayload = res
                            }
                            ArchiveInspectionResult.CorruptedOrWrongPassword ->
                                importPasswordError = strings.wrongPasswordOrCorruptArchive
                            is ArchiveInspectionResult.IncompatibleModel ->
                                importPasswordError = String.format(strings.incompatibleModelFmt, res.found, res.expected)
                            is ArchiveInspectionResult.IncompatibleDimensions ->
                                importPasswordError = String.format(strings.incompatibleDimensionFmt, res.found, res.expected)
                            ArchiveInspectionResult.InvalidFormat ->
                                importPasswordError = strings.invalidArchiveFile
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet)
                ) {
                    Text(strings.verifyArchiveButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportedRawText = null }) { Text(strings.cancelButton) }
            }
        )
    }

    confirmedImportPayload?.let { valid ->
        ArchiveRestoreConfirmationDialog(
            inspection = valid,
            onConfirmRestore = {
                viewModel.applyValidatedArchive(valid.payload)
                confirmedImportPayload = null
            },
            onCancel = { confirmedImportPayload = null }
        )
    }

    if (showUnlockDialog) {
        var pin by remember { mutableStateOf("") }
        var error by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showUnlockDialog = false },
            title = { Text(strings.adminAccessTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(strings.adminPinPrompt)
                    OutlinedTextField(
                        value = pin,
                        onValueChange = {
                            pin = it
                            error = false
                        },
                        label = { Text(strings.adminPinLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = error,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error) {
                        Text(strings.adminPinIncorrect, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pin == "1234") {
                            isKioskLocked = false
                            showUnlockDialog = false
                            navigateTo(AppRoute.Dashboard)
                        } else {
                            error = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet)
                ) {
                    Text(strings.unlockButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnlockDialog = false }) { Text(strings.cancelButton) }
            }
        )
    }

    if (!settings.schoolSetupCompleted) {
        var setupSchoolName by remember(settings.schoolName) { mutableStateOf(settings.schoolName) }
        var setupLang by remember(settings.language) { mutableStateOf(settings.language) }
        val setupStrings = remember(setupLang) { stringsForLanguage(setupLang) }

        AlertDialog(
            onDismissRequest = {},
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = PrimaryViolet
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(setupStrings.schoolSetupTitle, fontWeight = FontWeight.ExtraBold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = setupStrings.schoolSetupSubtitle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = setupSchoolName,
                        onValueChange = { setupSchoolName = it },
                        label = { Text(setupStrings.schoolNameFieldLabel) },
                        placeholder = { Text(setupStrings.schoolNamePlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("FR" to "🇫🇷 FR", "AR" to "🇸🇦 AR", "EN" to "🇬🇧 EN").forEach { (code, label) ->
                            val selected = setupLang.equals(code, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) PrimaryViolet else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { setupLang = code }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveSchoolSetup(
                            schoolName = setupSchoolName,
                            language = setupLang
                        )
                    },
                    enabled = setupSchoolName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet)
                ) {
                    Text(setupStrings.continueButton, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun AppNavHost(
    navController: androidx.navigation.NavHostController,
    viewModel: MainViewModel,
    settings: com.example.data.local.AppSettings,
    castState: CastConnectionState,
    activeTvOverlayEvent: TvCastEvent?,
    remoteLiveStreamUrl: String?,
    remoteTvStatus: TvCastEvent?,
    tvReceiverListening: Boolean,
    zeroPhotosVerified: Boolean,
    classes: List<com.example.data.local.entity.SchoolClassEntity>,
    students: List<StudentEntity>,
    allAttendance: List<com.example.data.local.entity.AttendanceEntity>,
    todayAttendance: List<com.example.data.local.entity.AttendanceEntity>,
    latestToday: com.example.data.local.entity.AttendanceEntity?,
    currentTime: String,
    shortDate: String,
    fullDate: String,
    checkInState: CheckInScreenState,
    isCameraScanningActive: Boolean,
    detectedFaceBoxes: List<com.example.vision.DetectedFaceBox>,
    historySummary: com.example.ui.viewmodel.HistorySummary,
    weeklyTrend: List<com.example.ui.viewmodel.DailyTrendPoint>,
    classDistribution: List<com.example.ui.viewmodel.ClassShareSlice>,
    backups: List<com.example.data.repository.LocalBackupSummary>,
    weeklyMeals: List<MealPlanEntity>,
    customMealItems: List<CustomMealItemEntity>,
    todayMealDayIndex: Int,
    todayPresentCount: Int,
    todayAbsentCount: Int,
    todayRatePercent: Int,
    showInlineCastButton: Boolean,
    isScanFullscreen: Boolean,
    onToggleScanFullscreen: (Boolean) -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onOpenCastSheet: () -> Unit,
    onQuickEditMealDay: (Int) -> Unit,
    onStartFaceCapture: (StudentEntity) -> Unit,
    onRequestExportArchive: (String, Boolean) -> Unit,
    onRequestImportArchive: () -> Unit,
    onExportCsv: (String?) -> Unit,
    onExportDualDatabases: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.CheckIn
    ) {
        composable<AppRoute.CheckIn> {
            CheckInScreen(
                checkInState = checkInState,
                detectedFaceBoxes = detectedFaceBoxes,
                isCameraScanningActive = isCameraScanningActive,
                todayCount = todayPresentCount,
                shortDate = shortDate,
                currentTime = currentTime,
                settings = settings,
                castState = castState,
                students = students,
                faceEngine = viewModel.faceEngine,
                showInlineCastButton = showInlineCastButton,
                isFullscreen = isScanFullscreen,
                onToggleFullscreen = onToggleScanFullscreen,
                onSetCameraScanningActive = viewModel::setCameraScanningActive,
                canAcceptLiveFrame = viewModel::canAcceptLiveCameraFrame,
                onLiveCameraFrame = viewModel::updateLiveCameraFrame,
                onFaceBoxesUpdated = viewModel::updateDetectedFaceBoxes,
                onFaceCaptured = viewModel::onLiveFaceCaptured,
                onQrScanned = viewModel::onQrBadgeScanned,
                onManualCheckIn = viewModel::triggerManualCheckIn,
                onTriggerUnknown = viewModel::triggerUnknownDemo,
                onReturnToDetection = viewModel::returnToDetection,
                onPauseAutoReturn = viewModel::pauseAutoReturn,
                onOpenCastSheet = onOpenCastSheet,
                weeklyMeals = weeklyMeals,
                todayMealDayIndex = todayMealDayIndex,
                onOpenMealsManager = { onNavigate(AppRoute.Meals) },
                onQuickEditMealDay = onQuickEditMealDay
            )
        }

        composable<AppRoute.Meals> {
            MealsScreen(
                meals = weeklyMeals,
                customItems = customMealItems,
                todayDayIndex = todayMealDayIndex,
                onSaveMeal = { dayIdx, main, side, dessert, styleKey, mainPhotoUri, sidePhotoUri, dessertPhotoUri, isLastMinute ->
                    viewModel.saveDayMeal(
                        dayIndex = dayIdx,
                        mainDish = main,
                        sideDish = side,
                        dessert = dessert,
                        dishStyleKey = styleKey,
                        mainPhotoUri = mainPhotoUri,
                        sidePhotoUri = sidePhotoUri,
                        dessertPhotoUri = dessertPhotoUri,
                        isLastMinute = isLastMinute
                    )
                },
                onSaveMealPhoto = viewModel::savePickedMealPhoto,
                onAddCustomMealItem = viewModel::saveCustomMealItem,
                onDeleteCustomMealItem = viewModel::deleteCustomMealItem,
                onResetDefaults = viewModel::resetWeeklyMeals
            )
        }

        composable<AppRoute.Dashboard> {
            DashboardScreen(
                presentCount = todayPresentCount,
                absentCount = todayAbsentCount,
                attendanceRate = todayRatePercent,
                weeklyTrend = weeklyTrend,
                classDistribution = classDistribution,
                recentAttendance = todayAttendance,
                onOpenTvDisplay = { onNavigate(AppRoute.TvDisplay) },
                onCreateBackup = { onNavigate(AppRoute.Settings) },
                onGoToCheckIn = { onNavigate(AppRoute.CheckIn) },
                onCastToTv = {
                    viewModel.castDashboardAndMealsNow()
                    onNavigate(AppRoute.TvDisplay)
                }
            )
        }

        composable<AppRoute.Students> {
            StudentsScreen(
                students = students,
                classes = classes,
                onSaveStudent = viewModel::saveStudentAndReturnId,
                onSaveProfilePhoto = viewModel::savePickedProfilePhoto,
                onDeleteStudent = viewModel::deleteStudent,
                onClearFaceVector = viewModel::clearStudentFaceVector,
                onStartFaceCapture = onStartFaceCapture
            )
        }

        composable<AppRoute.Classes> {
            ClassesScreen(
                classes = classes,
                students = students,
                todayAttendance = todayAttendance,
                onAddClass = viewModel::addClass,
                onUpdateClass = viewModel::updateClass,
                onDeleteClass = viewModel::deleteClass
            )
        }

        composable<AppRoute.History> {
            HistoryScreen(
                summary = historySummary,
                onDateChanged = viewModel::setHistoryDate,
                onExportCsv = { dateKey -> onExportCsv(dateKey) },
                onToggleAttendance = { row, markPresent ->
                    viewModel.updateHistoryAttendanceStatus(
                        student = row.student,
                        dateKey = historySummary.dateKey,
                        markPresent = markPresent
                    )
                }
            )
        }

        composable<AppRoute.Statistics> {
            StatisticsScreen(
                classes = classes,
                students = students,
                allAttendance = allAttendance,
                weeklyMeals = weeklyMeals
            )
        }

        composable<AppRoute.Settings> {
            val voiceAvailability by viewModel.voiceAvailability.collectAsStateWithLifecycle()
            val dualDbUploadState by viewModel.dualDbUploadState.collectAsStateWithLifecycle()
            SettingsScreen(
                currentSettings = settings,
                backups = backups,
                zeroPhotosVerified = zeroPhotosVerified,
                enrolledFaceCount = students.count { it.hasEnrolledFace },
                voiceAvailability = voiceAvailability,
                onSaveSettings = viewModel::saveSettings,
                onTestVoice = viewModel::testVoiceGreeting,
                onPrecacheVoices = viewModel::precacheAllStudentVoices,
                onVoicePrefsChanged = viewModel::refreshVoiceCacheStats,
                onSaveLocalSnapshot = viewModel::saveEncryptedLocalSnapshot,
                onRequestExportFile = onRequestExportArchive,
                onRequestImportFile = onRequestImportArchive,
                onInspectLocalBackup = { fileName, pwd ->
                    val raw = viewModel.readLocalBackup(fileName)
                    if (raw == null) ArchiveInspectionResult.InvalidFormat
                    else viewModel.inspectArchive(raw, pwd)
                },
                onApplyValidatedArchive = viewModel::applyValidatedArchive,
                onExportCsv = { onExportCsv(null) },
                onExportDualDatabases = onExportDualDatabases,
                dualDbUploadState = dualDbUploadState,
                onPrepareDualDbUpload = viewModel::prepareDualDbUploadDialog,
                onInspectPickedDualDbUris = viewModel::inspectPickedDualDbUris,
                onLoadPublicEcoleIntoDialog = viewModel::loadPublicEcoleIntoUploadDialog,
                onConfirmApplyDualDbUpload = viewModel::confirmApplyDualDbUpload,
                onClearDualDbUploadState = viewModel::clearDualDbUploadState,
                onPurgeBiometrics = viewModel::purgeBiometrics,
                onOpenTvDisplay = { onNavigate(AppRoute.TvDisplay) }
            )
        }

        composable<AppRoute.TvDisplay> {
            val localLatestStudent = remember(latestToday, students) {
                latestToday?.let { rec -> students.find { it.id == rec.studentId } }
            }
            val localIp = remember { viewModel.getLocalWifiIpAddress() }
            val effectiveSettings = remember(settings, remoteTvStatus) {
                val remoteSchool = remoteTvStatus?.schoolName?.takeIf { it.isNotBlank() }
                if (settings.schoolName.isBlank() && remoteSchool != null) {
                    settings.copy(schoolName = remoteSchool)
                } else {
                    settings
                }
            }
            val useRemoteStats = students.isEmpty() && remoteTvStatus != null
            val effectivePresentCount = if (useRemoteStats) {
                remoteTvStatus?.presentCount ?: todayPresentCount
            } else {
                todayPresentCount
            }
            val effectiveRemainingCount = if (useRemoteStats) {
                remoteTvStatus?.remainingCount ?: todayAbsentCount
            } else {
                todayAbsentCount
            }
            val effectiveLatestAttendance = remember(latestToday, remoteTvStatus) {
                latestToday ?: remoteTvStatus?.takeIf { it.displayName.isNotBlank() }?.let { ev ->
                    com.example.data.local.entity.AttendanceEntity(
                        studentId = 0,
                        studentName = ev.displayName,
                        className = ev.className,
                        gender = ev.gender.ifBlank { "F" },
                        dateKey = "",
                        timestampMillis = ev.timestampMillis,
                        timeFormatted = ev.timeFormatted
                    )
                }
            }
            val effectiveLatestStudent = remember(localLatestStudent, remoteTvStatus) {
                localLatestStudent ?: remoteTvStatus?.takeIf { it.displayName.isNotBlank() }?.let { ev ->
                    StudentEntity(
                        studentUid = ev.studentUid,
                        fullName = ev.displayName,
                        className = ev.className,
                        badgeCode = "",
                        gender = ev.gender.ifBlank { "F" },
                        profilePhotoUri = ev.profilePhotoUri
                    )
                }
            }
            val effectiveTodayMeal = remember(weeklyMeals, todayMealDayIndex, remoteTvStatus) {
                val localMeal = weeklyMeals.find { it.dayIndex == todayMealDayIndex }
                    ?: MealPlanEntity.defaultWeekMeals()[todayMealDayIndex.coerceIn(0, 4)]
                val remoteMain = remoteTvStatus?.todayMealMainDish?.takeIf { it.isNotBlank() }
                if (remoteMain != null) {
                    val dayIdx = remoteTvStatus.todayMealDayIndex ?: todayMealDayIndex
                    MealPlanEntity(
                        dayIndex = dayIdx,
                        mainDish = remoteMain,
                        sideDish = remoteTvStatus.todayMealSideDish,
                        dessert = remoteTvStatus.todayMealDessert,
                        dishStyleKey = remoteTvStatus.todayMealStyleKey.ifBlank {
                            MealPlanEntity.inferStyleKeyFromDish(remoteMain, dayIdx)
                        },
                        mainPhotoUri = remoteTvStatus.todayMealMainPhotoUri,
                        sidePhotoUri = remoteTvStatus.todayMealSidePhotoUri,
                        dessertPhotoUri = remoteTvStatus.todayMealDessertPhotoUri
                    )
                } else {
                    localMeal
                }
            }
            TvDisplayScreen(
                settings = effectiveSettings,
                fullDate = fullDate,
                currentTime = currentTime,
                presentCount = effectivePresentCount,
                remainingCount = effectiveRemainingCount,
                latestAttendance = effectiveLatestAttendance,
                latestStudent = effectiveLatestStudent,
                activeOverlayEvent = activeTvOverlayEvent,
                remoteLiveStreamUrl = remoteLiveStreamUrl,
                isReceiverListening = tvReceiverListening,
                localIpAddress = localIp,
                onStartReceiver = viewModel::startTvReceiverServer,
                onStopReceiver = viewModel::stopTvReceiverServer,
                onExitTvMode = { onNavigate(AppRoute.CheckIn) },
                todayMeal = effectiveTodayMeal
            )
        }
    }
}
