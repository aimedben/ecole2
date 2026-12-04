package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cast.CastConnectionState
import com.example.ui.i18n.HorizonStrings
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.navigation.AppRoute
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LogoutRed
import com.example.ui.theme.SidebarActiveEnd
import com.example.ui.theme.SidebarActiveStart
import com.example.ui.theme.SidebarInactiveText
import com.example.ui.theme.SidebarNavyBottom
import com.example.ui.theme.SidebarNavyTop

data class SidebarNavItem(
    val route: AppRoute,
    val labelSelector: (HorizonStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val HorizonSidebarItems = listOf(
    SidebarNavItem(AppRoute.CheckIn, { it.navCheckIn }, Icons.Rounded.Fingerprint, Icons.Outlined.Fingerprint, "nav_checkin"),
    SidebarNavItem(AppRoute.Meals, { it.navMeals }, Icons.Rounded.RestaurantMenu, Icons.Outlined.RestaurantMenu, "nav_meals"),
    SidebarNavItem(AppRoute.Dashboard, { it.navDashboard }, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    SidebarNavItem(AppRoute.Students, { it.navStudents }, Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_students"),
    SidebarNavItem(AppRoute.Classes, { it.navClasses }, Icons.Rounded.Class, Icons.Outlined.Class, "nav_classes"),
    SidebarNavItem(AppRoute.History, { it.navHistory }, Icons.Rounded.History, Icons.Outlined.History, "nav_history"),
    SidebarNavItem(AppRoute.Statistics, { it.navStatistics }, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_statistics"),
    SidebarNavItem(AppRoute.TvDisplay, { it.navTvDisplay }, Icons.Rounded.Tv, Icons.Outlined.Tv, "nav_tv"),
    SidebarNavItem(AppRoute.Settings, { it.navSettings }, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun SchoolSidebar(
    currentRoute: AppRoute,
    schoolDisplayName: String,
    onNavigate: (AppRoute) -> Unit,
    onKioskToggle: () -> Unit,
    isKioskLocked: Boolean,
    castState: CastConnectionState = CastConnectionState(),
    onCastToTv: () -> Unit = { onNavigate(AppRoute.TvDisplay) },
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val resolvedSchoolName = schoolDisplayName.ifBlank { strings.appName }
    var directorMenuExpanded by rememberSaveable { mutableStateOf(true) }
    val isCastConnected = castState.connectedDevice != null

    Column(
        modifier = modifier
            .width(238.dp)
            .fillMaxHeight()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SidebarNavyTop, SidebarNavyBottom)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // School Brand Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = resolvedSchoolName,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.schoolSubtitle,
                        color = SidebarInactiveText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = resolvedSchoolName,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Director Profile Menu Card with instant zero-latency "Caster à la télé" button
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.13f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("director_profile_menu")
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { directorMenuExpanded = !directorMenuExpanded }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = strings.directorProfileTitle,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.directorProfileTitle,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.directorRoleSubtitle,
                                color = SidebarInactiveText,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (directorMenuExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = strings.directorMenuDesc,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = directorMenuExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .testTag("director_cast_tv_button")
                                    .clickable { onCastToTv() }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isCastConnected) AcceptedGreenMid.copy(alpha = 0.16f)
                                                else SidebarNavyBottom.copy(alpha = 0.14f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isCastConnected) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                                            contentDescription = strings.directorCastToTvButton,
                                            tint = if (isCastConnected) AcceptedGreenMid else SidebarNavyTop,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.directorCastToTvButton,
                                            color = SidebarNavyTop,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isCastConnected) strings.directorCastLiveStatus else strings.directorCastReadyStatus,
                                            color = if (isCastConnected) AcceptedGreenMid else Color(0xFF57534E),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nav items
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                HorizonSidebarItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val itemLabel = item.labelSelector(strings)
                    val pillModifier = if (isSelected) {
                        Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(14.dp), ambientColor = SidebarActiveStart)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(SidebarActiveStart, SidebarActiveEnd)
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                    }

                    Row(
                        modifier = pillModifier
                            .minimumInteractiveComponentSize()
                            .testTag(item.testTag)
                            .clickable { onNavigate(item.route) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = itemLabel,
                            tint = if (isSelected) Color.White else SidebarInactiveText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = itemLabel,
                            color = if (isSelected) Color.White else SidebarInactiveText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Bottom logout / Kiosk mode toggle
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.12f),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .minimumInteractiveComponentSize()
                .testTag("nav_logout_kiosk")
                .clickable { onKioskToggle() }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.PowerSettingsNew,
                    contentDescription = if (isKioskLocked) strings.unlockAdminDesc else strings.navLogout,
                    tint = LogoutRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isKioskLocked) strings.navAdminMode else strings.navLogout,
                    color = LogoutRed,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}
