package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val LANDING = "landing"
    const val AUTH = "auth"
    const val DASHBOARD = "dashboard"
    const val CREATE = "create"
    const val CREATE_WITH_TYPE = "create?type={type}"
    const val CREATIONS = "creations"
    const val BUSINESS = "business"
    const val SUBSCRIPTION = "subscription"

    fun createRoute(typeId: String? = null): String {
        return if (typeId.isNullOrBlank()) CREATE else "create?type=$typeId"
    }
}

enum class MainNavDestination(
    val route: String,
    val label: String,
    val testTag: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    INICIO(
        route = Routes.DASHBOARD,
        label = "Inicio",
        testTag = "nav_inicio",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    CREAR(
        route = Routes.CREATE,
        label = "Crear",
        testTag = "nav_crear",
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircleOutline
    ),
    MIS_CREACIONES(
        route = Routes.CREATIONS,
        label = "Mis Creaciones",
        testTag = "nav_mis_creaciones",
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks
    ),
    MI_NEGOCIO(
        route = Routes.BUSINESS,
        label = "Mi Negocio",
        testTag = "nav_mi_negocio",
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront
    ),
    SUSCRIPCION(
        route = Routes.SUBSCRIPTION,
        label = "Suscripción",
        testTag = "nav_suscripcion",
        selectedIcon = Icons.Filled.WorkspacePremium,
        unselectedIcon = Icons.Outlined.WorkspacePremium
    )
}
