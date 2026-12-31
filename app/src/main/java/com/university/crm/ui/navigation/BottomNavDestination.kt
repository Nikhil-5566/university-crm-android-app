package com.university.crm.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.People
import androidx.compose.ui.graphics.vector.ImageVector
import com.university.crm.ui.components.BottomNavItem

/**
 * 5 Counsellor-first bottom navigation destinations.
 */
enum class BottomNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    HOME(
        route = Routes.DASHBOARD,
        label = "Home",
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Rounded.Home,
    ),
    LEADS(
        route = Routes.LEADS,
        label = "Leads",
        icon = Icons.Outlined.PeopleOutline,
        selectedIcon = Icons.Rounded.People,
    ),
    CALLS(
        route = Routes.CALLS,
        label = "Calls",
        icon = Icons.Outlined.Call,
        selectedIcon = Icons.Rounded.Call,
    ),
    FOLLOW_UPS(
        route = Routes.FOLLOW_UPS,
        label = "Follow-ups",
        icon = Icons.Outlined.EventAvailable,
        selectedIcon = Icons.Rounded.EventAvailable,
    ),
    MORE(
        route = Routes.MORE,
        label = "More",
        icon = Icons.Outlined.GridView,
        selectedIcon = Icons.Rounded.GridView,
    );

    companion object {
        val topLevelRoutes: Set<String> = entries.map { it.route }.toSet()

        fun toNavItems(
            followUpsBadge: Int = 0,
            moreBadge: Int = 0,
        ): List<BottomNavItem> = entries.map { dest ->
            BottomNavItem(
                route = dest.route,
                label = dest.label,
                icon = dest.icon,
                selectedIcon = dest.selectedIcon,
                badgeCount = when (dest) {
                    FOLLOW_UPS -> followUpsBadge
                    MORE -> moreBadge
                    else -> 0
                },
            )
        }
    }
}
