package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cast.LOCAL_TV_PORT
import com.example.cast.StudentPhotoMemoryCache
import com.example.cast.TvCastEvent
import com.example.data.local.AppSettings
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.MealPlanEntity
import com.example.data.local.entity.StudentEntity
import com.example.ui.components.Dish3DStagePlate
import com.example.ui.components.MealThumbImage
import com.example.ui.components.ResultSunbeamBackdrop
import com.example.ui.components.ResultTone
import com.example.ui.components.StudentAvatar
import com.example.ui.components.TvCampusBackdrop
import com.example.ui.components.dayFullLabel
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.i18n.localizedTvTexts
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PacificoScriptFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SidebarNavyTop
import com.example.ui.theme.TextPrimaryNavy
import com.example.ui.theme.TextSecondarySlate
import com.example.ui.theme.WarningOrangeDark
import com.example.ui.theme.WarningOrangeMid

@Composable
fun TvDisplayScreen(
    settings: AppSettings,
    fullDate: String,
    currentTime: String,
    presentCount: Int,
    remainingCount: Int,
    latestAttendance: AttendanceEntity?,
    latestStudent: StudentEntity?,
    activeOverlayEvent: TvCastEvent?,
    @Suppress("UNUSED_PARAMETER") remoteLiveStreamUrl: String?,
    isReceiverListening: Boolean,
    localIpAddress: String,
    onStartReceiver: () -> Unit,
    onStopReceiver: () -> Unit,
    onExitTvMode: () -> Unit,
    modifier: Modifier = Modifier,
    todayMeal: MealPlanEntity? = null
) {
    BackHandler { onExitTvMode() }

    val strings = LocalHorizonStrings.current
    val resolvedSchoolName = settings.schoolName.ifBlank { strings.appName }
    val (welcomeTitle, welcomeSubtitle, footerMessage) = localizedTvTexts(
        settings.tvWelcomeTitle,
        settings.tvWelcomeSubtitle,
        settings.tvFooterMessage,
        strings
    )

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        StudentPhotoMemoryCache.preloadCampusBackdrop(context)
        StudentPhotoMemoryCache.warmTvLocalDiskCacheIntoMemory(context)
    }

    DisposableEffect(Unit) {
        onStartReceiver()
        onDispose { onStopReceiver() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF9A3412))
            .testTag("tv_display_screen"),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isPortraitPhone = maxWidth < maxHeight
            val containerModifier = if (isPortraitPhone) {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .align(Alignment.Center)
            } else {
                Modifier.fillMaxSize()
            }

            Box(modifier = containerModifier) {
                TvCampusBackdrop()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .let { if (!isPortraitPhone) it.statusBarsPadding().navigationBarsPadding() else it },
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (isPortraitPhone) 12.dp else 24.dp,
                                vertical = if (isPortraitPhone) 8.dp else 14.dp
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = resolvedSchoolName,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (isPortraitPhone) 22.dp else 44.dp)
                                )
                                Spacer(modifier = Modifier.width(if (isPortraitPhone) 6.dp else 12.dp))
                                Column {
                                    Text(
                                        text = resolvedSchoolName,
                                        color = Color.White,
                                        fontSize = if (isPortraitPhone) 13.sp else 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = strings.schoolSubtitle,
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontSize = if (isPortraitPhone) 9.sp else 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (isReceiverListening && !isPortraitPhone) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.30f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Wifi,
                                            contentDescription = null,
                                            tint = AcceptedGreenMid,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = String.format(strings.tvReceiverActiveFmt, localIpAddress, LOCAL_TV_PORT),
                                            color = Color.White,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = fullDate,
                                    color = Color.White,
                                    fontSize = if (isPortraitPhone) 9.sp else 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = currentTime,
                                    color = Color.White,
                                    fontSize = if (isPortraitPhone) 16.sp else 40.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = if (isPortraitPhone) 18.sp else 42.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(if (isPortraitPhone) 6.dp else 12.dp))
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.28f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .testTag("tv_exit_button")
                                    .clickable { onExitTvMode() }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = strings.tvExitDesc,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(if (isPortraitPhone) 6.dp else 8.dp)
                                        .size(if (isPortraitPhone) 16.dp else 20.dp)
                                )
                            }
                        }
                    }

                    // Middle Hero
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = if (isPortraitPhone) 12.dp else 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1.18f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            val hasMeal = todayMeal != null && todayMeal.mainDish.isNotBlank()
                            Text(
                                text = welcomeTitle,
                                fontFamily = if (strings.languageCode == "AR") MaterialTheme.typography.displayLarge.fontFamily else PacificoScriptFamily,
                                fontWeight = if (strings.languageCode == "AR") FontWeight.ExtraBold else FontWeight.Normal,
                                color = Color.White,
                                fontSize = if (isPortraitPhone) {
                                    if (hasMeal) 17.sp else 24.sp
                                } else {
                                    if (hasMeal) 44.sp else 58.sp
                                },
                                lineHeight = if (isPortraitPhone) {
                                    if (hasMeal) 19.sp else 28.sp
                                } else {
                                    if (hasMeal) 50.sp else 68.sp
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Canvas(
                                modifier = Modifier
                                    .width(if (isPortraitPhone) 84.dp else 210.dp)
                                    .height(if (isPortraitPhone) 5.dp else 11.dp)
                            ) {
                                val path = Path().apply {
                                    moveTo(0f, size.height * 0.7f)
                                    quadraticTo(
                                        size.width * 0.45f,
                                        0f,
                                        size.width,
                                        size.height * 0.55f
                                    )
                                }
                                drawPath(
                                    path = path,
                                    color = GoldAccent,
                                    style = Stroke(width = (if (isPortraitPhone) 2.5.dp else 4.5.dp).toPx(), cap = StrokeCap.Round)
                                )
                            }
                            if (!isPortraitPhone || !hasMeal) {
                                Spacer(modifier = Modifier.height(if (isPortraitPhone) 2.dp else 4.dp))
                                Text(
                                    text = welcomeSubtitle,
                                    color = Color.White,
                                    fontSize = if (isPortraitPhone) 10.sp else if (hasMeal) 19.sp else 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (todayMeal != null && todayMeal.mainDish.isNotBlank()) {
                                Spacer(modifier = Modifier.height(if (isPortraitPhone) 4.dp else 12.dp))
                                TvTodayMealCard(
                                    meal = todayMeal,
                                    compact = isPortraitPhone
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(if (isPortraitPhone) 8.dp else 16.dp))

                        AnimatedContent(
                            targetState = latestAttendance,
                            transitionSpec = {
                                (fadeIn(tween(80)) + scaleIn(
                                    initialScale = 0.96f,
                                    animationSpec = tween(90)
                                )).togetherWith(fadeOut(tween(60)))
                            },
                            label = "tvLatestCheckIn",
                            modifier = Modifier.weight(1f)
                        ) { latest ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color(0xFFFFFBEB).copy(alpha = 0.92f),
                                shadowElevation = 10.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = if (isPortraitPhone) 12.dp else 20.dp,
                                        vertical = if (isPortraitPhone) 10.dp else 16.dp
                                    )
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = PrimaryViolet,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.tvLatestCheckIn,
                                            color = TextSecondarySlate,
                                            fontSize = if (isPortraitPhone) 11.sp else 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    if (latest != null) {
                                        val isGirl = latest.gender == "F"
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            StudentAvatar(
                                                student = latestStudent,
                                                size = if (isPortraitPhone) 36.dp else 72.dp,
                                                borderColor = Color.White,
                                                borderWidth = if (isPortraitPhone) 2.dp else 3.dp,
                                                instantRender = true
                                            )
                                            Spacer(modifier = Modifier.width(if (isPortraitPhone) 8.dp else 12.dp))
                                            Column {
                                                Text(
                                                    text = latest.studentName,
                                                    color = TextPrimaryNavy,
                                                    fontSize = if (isPortraitPhone) 11.sp else 21.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (settings.tvShowClass) {
                                                    Text(
                                                        text = latest.className,
                                                        color = TextSecondarySlate,
                                                        fontSize = if (isPortraitPhone) 10.sp else 16.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(if (isPortraitPhone) 3.dp else 6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = AcceptedGreenMid
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(
                                                            horizontal = if (isPortraitPhone) 7.dp else 10.dp,
                                                            vertical = if (isPortraitPhone) 2.dp else 4.dp
                                                        ),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(if (isPortraitPhone) 10.dp else 14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = if (isGirl) strings.presentFemaleShort else strings.presentMaleShort,
                                                            color = Color.White,
                                                            fontSize = if (isPortraitPhone) 9.sp else 13.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = strings.tvWaitingFirstStudent,
                                            color = TextSecondarySlate,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Counters + Footer Ticker
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = if (isPortraitPhone) 12.dp else 24.dp,
                                    vertical = if (isPortraitPhone) 4.dp else 10.dp
                                ),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TvCounterPill(
                                count = presentCount,
                                label = strings.tvCheckedInToday,
                                compact = isPortraitPhone
                            )
                            if (settings.tvShowRemainingCount) {
                                Spacer(modifier = Modifier.width(if (isPortraitPhone) 10.dp else 18.dp))
                                TvCounterPill(
                                    count = remainingCount,
                                    label = strings.tvRemaining,
                                    compact = isPortraitPhone
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SidebarNavyTop.copy(alpha = 0.92f))
                                .padding(vertical = if (isPortraitPhone) 4.dp else 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(if (isPortraitPhone) 12.dp else 16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = footerMessage,
                                    color = Color.White,
                                    fontSize = if (isPortraitPhone) 10.sp else 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(if (isPortraitPhone) 12.dp else 16.dp)
                                )
                            }
                        }
                    }
                }

                // Full-screen atomic TV Result Overlay matching Phone Green / Orange / Red screens
                if (activeOverlayEvent != null) {
                    TvFullScreenEventOverlay(
                        event = activeOverlayEvent,
                        showClass = settings.tvShowClass,
                        compact = isPortraitPhone
                    )
                }
            }
        }
    }
}

@Composable
private fun TvFullScreenEventOverlay(
    event: TvCastEvent,
    showClass: Boolean,
    compact: Boolean
) {
    val strings = LocalHorizonStrings.current
    val tone = when (event.type) {
        "ACCEPTED" -> ResultTone.ACCEPTED
        "ALREADY_CHECKED_IN" -> ResultTone.ALREADY_CHECKED_IN
        else -> ResultTone.UNKNOWN
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tv_event_overlay_${event.type}"),
        contentAlignment = Alignment.Center
    ) {
        ResultSunbeamBackdrop(tone = tone)

        if (event.type == "ACCEPTED") {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(if (compact) 10.dp else 24.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.90f),
                shadowElevation = 4.dp
            ) {
                Box(modifier = Modifier.padding(if (compact) 6.dp else 10.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = AcceptedGreenDark,
                        modifier = Modifier.size(if (compact) 14.dp else 22.dp)
                    )
                }
            }
        } else if (event.type != "ALREADY_CHECKED_IN") {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = ErrorRedMid.copy(alpha = 0.25f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(if (compact) 12.dp else 28.dp)
                    .size(if (compact) 32.dp else 60.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (compact) 16.dp else 36.dp, vertical = if (compact) 12.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            when (event.type) {
                "ACCEPTED" -> {
                    val isGirl = event.gender == "F"
                    val presentLabel = if (isGirl) strings.presentFemaleToday else strings.presentMaleToday
                    val acceptedStudent = remember(event.studentUid, event.displayName, event.className, event.gender, event.profilePhotoUri) {
                        StudentEntity(
                            studentUid = event.studentUid,
                            fullName = event.displayName,
                            className = event.className,
                            badgeCode = "",
                            gender = event.gender.ifBlank { "F" },
                            profilePhotoUri = event.profilePhotoUri
                        )
                    }

                    // Top glossy green checkmark circle (matching phone AcceptedResultView)
                    Box(
                        modifier = Modifier
                            .size(if (compact) 48.dp else 86.dp)
                            .shadow(14.dp, CircleShape, ambientColor = AcceptedGreenDark)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF4ADE80), AcceptedGreenDark)))
                            .border(if (compact) 3.dp else 4.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = strings.checkInAcceptedTitle,
                            tint = Color.White,
                            modifier = Modifier.size(if (compact) 28.dp else 48.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        StudentAvatar(
                            student = acceptedStudent,
                            size = if (compact) 76.dp else 156.dp,
                            borderColor = AcceptedGreenMid,
                            borderWidth = if (compact) 3.dp else 5.dp,
                            modifier = Modifier.shadow(12.dp, CircleShape),
                            studentUid = event.studentUid,
                            instantRender = true
                        )
                        Spacer(modifier = Modifier.width(if (compact) 14.dp else 36.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = strings.checkInAcceptedTitle,
                                fontSize = if (compact) 18.sp else 42.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AcceptedGreenDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(if (compact) 6.dp else 14.dp))
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.88f),
                                shadowElevation = 4.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = if (compact) 16.dp else 36.dp,
                                        vertical = if (compact) 8.dp else 14.dp
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = event.displayName,
                                        fontSize = if (compact) 15.sp else 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryNavy,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (showClass && event.className.isNotBlank()) {
                                        Text(
                                            text = event.className,
                                            fontSize = if (compact) 12.sp else 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextSecondarySlate
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(if (compact) 6.dp else 14.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AcceptedGreenMid,
                                shadowElevation = 6.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = if (compact) 12.dp else 24.dp,
                                        vertical = if (compact) 6.dp else 12.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (compact) 16.dp else 22.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = AcceptedGreenDark,
                                            modifier = Modifier.size(if (compact) 12.dp else 16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(if (compact) 6.dp else 10.dp))
                                    Text(
                                        text = presentLabel,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (compact) 12.sp else 20.sp
                                    )
                                }
                            }
                        }
                    }
                }

                "ALREADY_CHECKED_IN" -> {
                    val alreadyStudent = remember(event.studentUid, event.displayName, event.className, event.gender, event.profilePhotoUri) {
                        StudentEntity(
                            studentUid = event.studentUid,
                            fullName = event.displayName,
                            className = event.className,
                            badgeCode = "",
                            gender = event.gender.ifBlank { "F" },
                            profilePhotoUri = event.profilePhotoUri
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(if (compact) 54.dp else 104.dp)
                            .shadow(16.dp, CircleShape, ambientColor = WarningOrangeDark)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.96f))
                            .border(if (compact) 3.dp else 4.dp, WarningOrangeMid, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "😝",
                            fontSize = if (compact) 30.sp else 60.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        StudentAvatar(
                            student = alreadyStudent,
                            size = if (compact) 74.dp else 156.dp,
                            borderColor = WarningOrangeMid,
                            borderWidth = if (compact) 3.dp else 5.dp,
                            modifier = Modifier.shadow(12.dp, CircleShape),
                            studentUid = event.studentUid,
                            instantRender = true
                        )
                        Spacer(modifier = Modifier.width(if (compact) 14.dp else 34.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = strings.alreadyCheckedInTitle,
                                fontSize = if (compact) 18.sp else 42.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarningOrangeDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(if (compact) 6.dp else 12.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White.copy(alpha = 0.88f),
                                shadowElevation = 3.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = if (compact) 14.dp else 28.dp,
                                        vertical = if (compact) 8.dp else 12.dp
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (event.displayName.isNotBlank()) {
                                        val titleLine = if (showClass && event.className.isNotBlank()) {
                                            "${event.displayName} (${event.className})"
                                        } else {
                                            event.displayName
                                        }
                                        Text(
                                            text = titleLine,
                                            fontSize = if (compact) 13.sp else 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimaryNavy,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = strings.thanksForPassing,
                                        fontSize = if (compact) 11.sp else 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSecondarySlate,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(if (compact) 6.dp else 14.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFFFEDD5),
                                shadowElevation = 4.dp,
                                modifier = Modifier.border(
                                    1.dp,
                                    WarningOrangeMid.copy(alpha = 0.35f),
                                    RoundedCornerShape(50)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = if (compact) 12.dp else 22.dp,
                                        vertical = if (compact) 6.dp else 12.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarToday,
                                        contentDescription = null,
                                        tint = WarningOrangeDark,
                                        modifier = Modifier.size(if (compact) 14.dp else 20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val timeLabel = if (event.timeFormatted.isNotBlank()) {
                                        String.format(strings.checkInRecordedAtFmt, event.timeFormatted)
                                    } else {
                                        strings.tvOverlayAlready
                                    }
                                    Text(
                                        text = timeLabel,
                                        color = TextPrimaryNavy,
                                        fontSize = if (compact) 11.sp else 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 54.dp else 104.dp)
                            .shadow(16.dp, CircleShape, ambientColor = ErrorRedDark)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.96f))
                            .border(if (compact) 3.dp else 4.dp, ErrorRedMid, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "😔",
                            fontSize = if (compact) 30.sp else 60.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        val frameSize = if (compact) 72.dp else 148.dp
                        Box(
                            modifier = Modifier
                                .size(frameSize)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(if (compact) 6.dp else 10.dp)) {
                                val w = size.width
                                val h = size.height
                                val c = w * 0.22f
                                val stroke = (if (compact) 3.dp else 5.dp).toPx()
                                val frameColor = PrimaryBlue
                                drawLine(frameColor, Offset(0f, c), Offset(0f, 0f), stroke, StrokeCap.Round)
                                drawLine(frameColor, Offset(0f, 0f), Offset(c, 0f), stroke, StrokeCap.Round)
                                drawLine(frameColor, Offset(w - c, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
                                drawLine(frameColor, Offset(w, 0f), Offset(w, c), stroke, StrokeCap.Round)
                                drawLine(frameColor, Offset(0f, h - c), Offset(0f, h), stroke, StrokeCap.Round)
                                drawLine(frameColor, Offset(0f, h), Offset(c, h), stroke, StrokeCap.Round)
                                drawLine(frameColor, Offset(w - c, h), Offset(w, h), stroke, StrokeCap.Round)
                                drawLine(frameColor, Offset(w, h), Offset(w, h - c), stroke, StrokeCap.Round)
                            }
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = com.example.ui.theme.TextSecondarySlate,
                                modifier = Modifier.size(frameSize * 0.60f)
                            )
                        }

                        Spacer(modifier = Modifier.width(if (compact) 14.dp else 36.dp))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = strings.unknownStudentTitle,
                                fontSize = if (compact) 18.sp else 40.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ErrorRedDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(if (compact) 6.dp else 12.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White.copy(alpha = 0.90f),
                                shadowElevation = 4.dp
                            ) {
                                Text(
                                    text = strings.contactSupervisorMessage,
                                    fontSize = if (compact) 12.sp else 21.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimaryNavy,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(
                                        horizontal = if (compact) 14.dp else 26.dp,
                                        vertical = if (compact) 8.dp else 12.dp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(if (compact) 6.dp else 14.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ErrorRedDark,
                                shadowElevation = 6.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = if (compact) 12.dp else 24.dp,
                                        vertical = if (compact) 6.dp else 12.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SupportAgent,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(if (compact) 14.dp else 22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.tvOverlayVerificationRequired,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (compact) 11.sp else 19.sp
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
private fun TvTodayMealCard(
    meal: MealPlanEntity,
    compact: Boolean
) {
    val strings = LocalHorizonStrings.current
    val dayLabel = dayFullLabel(meal.dayIndex, strings)

    Surface(
        shape = RoundedCornerShape(if (compact) 14.dp else 22.dp),
        color = Color(0xFFB83B0A).copy(alpha = 0.88f),
        shadowElevation = if (compact) 4.dp else 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = GoldAccent.copy(alpha = 0.48f),
                shape = RoundedCornerShape(if (compact) 14.dp else 22.dp)
            )
            .testTag("tv_today_meal_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 8.dp else 16.dp,
                    vertical = if (compact) 6.dp else 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (compact) {
                MealThumbImage(
                    photoUri = meal.mainPhotoUri,
                    styleKey = meal.dishStyleKey,
                    contentDescription = meal.mainDish,
                    size = 34.dp
                )
            } else {
                Dish3DStagePlate(
                    styleKey = meal.dishStyleKey,
                    contentDescription = meal.mainDish,
                    plateSize = 68.dp,
                    customPhotoUri = meal.mainPhotoUri,
                    selectionKey = "${meal.dayIndex}:${meal.dishStyleKey}:${meal.mainPhotoUri.orEmpty()}"
                )
            }

            Spacer(modifier = Modifier.width(if (compact) 7.dp else 12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 4.dp)
            ) {
                Text(
                    text = "${strings.tvTodayMenuHeader} • $dayLabel",
                    color = GoldAccent,
                    fontSize = if (compact) 8.sp else 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = meal.mainDish,
                    color = Color.White,
                    fontSize = if (compact) 10.sp else 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (meal.sideDish.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MealThumbImage(
                            photoUri = meal.sidePhotoUri,
                            styleKey = meal.dishStyleKey,
                            contentDescription = meal.sideDish,
                            size = if (compact) 14.dp else 22.dp,
                            isSide = true,
                            sideKeyOrName = meal.sideDish
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = meal.sideDish,
                            color = Color(0xFFA7F3D0),
                            fontSize = if (compact) 8.5.sp else 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (meal.dessert.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MealThumbImage(
                            photoUri = meal.dessertPhotoUri,
                            styleKey = meal.dishStyleKey,
                            contentDescription = meal.dessert,
                            size = if (compact) 14.dp else 22.dp,
                            isDessert = true,
                            dessertKeyOrName = meal.dessert
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = meal.dessert,
                            color = Color(0xFFFED7AA),
                            fontSize = if (compact) 8.5.sp else 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvCounterPill(
    count: Int,
    label: String,
    compact: Boolean
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.90f),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 14.dp else 24.dp,
                vertical = if (compact) 8.dp else 12.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Groups,
                contentDescription = null,
                tint = PrimaryViolet,
                modifier = Modifier.size(if (compact) 22.dp else 30.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "$count",
                    color = TextPrimaryNavy,
                    fontSize = if (compact) 18.sp else 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = if (compact) 20.sp else 30.sp
                )
                Text(
                    text = label,
                    color = TextSecondarySlate,
                    fontSize = if (compact) 10.sp else 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
