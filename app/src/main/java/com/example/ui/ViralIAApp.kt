package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.ContentType
import com.example.ui.components.ViralIABrandBadge
import com.example.ui.navigation.MainNavDestination
import com.example.ui.navigation.Routes
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BusinessScreen
import com.example.ui.screens.CreateContentScreen
import com.example.ui.screens.CreationsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurpleLight
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.ViralIAUiState
import com.example.viewmodel.ViralIAViewModel

@Composable
fun ViralIAApp(
    viewModel: ViralIAViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showMainNavigation = currentRoute != null &&
        currentRoute != Routes.LANDING &&
        currentRoute != Routes.AUTH

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavigationRail = maxWidth >= 700.dp

        if (showMainNavigation && useNavigationRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                ViralIANavigationRail(
                    currentRoute = currentRoute,
                    onNavigate = { dest -> navigateToTab(navController, dest) }
                )
                VerticalDivider(color = BorderSubtle, thickness = 1.dp)
                Scaffold(
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) { innerPadding ->
                    ViralIANavHost(
                        navController = navController,
                        uiState = uiState,
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = if (showMainNavigation) {
                    WindowInsets.safeDrawing
                } else {
                    WindowInsets(0, 0, 0, 0)
                },
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showMainNavigation) {
                        ViralIABottomBar(
                            currentRoute = currentRoute,
                            onNavigate = { dest -> navigateToTab(navController, dest) }
                        )
                    }
                }
            ) { innerPadding ->
                ViralIANavHost(
                    navController = navController,
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun ViralIANavHost(
    navController: NavHostController,
    uiState: ViralIAUiState,
    viewModel: ViralIAViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.LANDING,
        modifier = modifier.fillMaxSize()
    ) {
        composable(Routes.LANDING) {
            LandingScreen(
                onStartFree = {
                    viewModel.markLandingSeen()
                    if (uiState.session != null) {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LANDING) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Routes.AUTH)
                    }
                },
                onLoginClick = {
                    viewModel.markLandingSeen()
                    if (uiState.session != null) {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LANDING) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Routes.AUTH)
                    }
                }
            )
        }

        composable(Routes.AUTH) {
            AuthScreen(
                isSupabaseConfigured = uiState.isSupabaseConfigured,
                authState = uiState.authState,
                onSignIn = { email, password ->
                    viewModel.signIn(email, password) {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LANDING) { inclusive = true }
                        }
                    }
                },
                onSignUp = { email, password ->
                    viewModel.signUp(email, password) {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LANDING) { inclusive = true }
                        }
                    }
                },
                onContinueToStudio = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LANDING) { inclusive = true }
                    }
                },
                onBackToLanding = {
                    navController.popBackStack()
                },
                onClearError = { viewModel.clearAuthError() }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                uiState = uiState,
                onSelectTool = { type ->
                    viewModel.prepareStudioForType(type)
                    navController.navigate(Routes.createRoute(type.id)) {
                        launchSingleTop = true
                    }
                },
                onViewAllCreations = {
                    navController.navigate(Routes.CREATIONS) {
                        launchSingleTop = true
                    }
                },
                onDeleteCreation = { item -> viewModel.deleteCreation(item) }
            )
        }

        composable(
            route = Routes.CREATE_WITH_TYPE,
            arguments = listOf(
                navArgument("type") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val typeArg = backStackEntry.arguments?.getString("type")
            LaunchedEffect(typeArg) {
                if (!typeArg.isNullOrBlank()) {
                    viewModel.prepareStudioForType(ContentType.fromId(typeArg))
                }
            }
            CreateContentScreen(
                uiState = uiState,
                onUpdateInputs = { name, sell, audience, tone, platform, type ->
                    viewModel.updateStudioInputs(name, sell, audience, tone, platform, type)
                },
                onGenerateClick = { viewModel.generateContentWithAi() }
            )
        }

        composable(Routes.CREATIONS) {
            CreationsScreen(
                uiState = uiState,
                onDeleteCreation = { item -> viewModel.deleteCreation(item) },
                onGoToCreate = {
                    navController.navigate(Routes.CREATE) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.BUSINESS) {
            BusinessScreen(
                uiState = uiState,
                onSaveBusiness = { name, sell, city, style, audience ->
                    viewModel.saveBusinessProfile(name, sell, city, style, audience)
                },
                onClearFeedback = { viewModel.clearBusinessFeedback() }
            )
        }

        composable(Routes.SUBSCRIPTION) {
            SubscriptionScreen(
                uiState = uiState,
                onSelectPlan = { plan -> viewModel.selectSubscriptionPlan(plan) },
                onOpenAuth = { navController.navigate(Routes.AUTH) },
                onSignOut = {
                    viewModel.signOut {
                        navController.navigate(Routes.LANDING) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onOpenLanding = {
                    navController.navigate(Routes.LANDING)
                }
            )
        }
    }
}

@Composable
private fun ViralIABottomBar(
    currentRoute: String?,
    onNavigate: (MainNavDestination) -> Unit
) {
    Column(modifier = Modifier.background(SurfaceDark)) {
        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
        NavigationBar(
            containerColor = SurfaceDark,
            tonalElevation = 0.dp,
            modifier = Modifier.navigationBarsPadding()
        ) {
            MainNavDestination.entries.forEach { dest ->
                val selected = isDestinationSelected(currentRoute, dest)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(dest) },
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label
                        )
                    },
                    label = {
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PurpleLight,
                        selectedTextColor = TextPrimary,
                        indicatorColor = PurpleContainer,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag(dest.testTag)
                )
            }
        }
    }
}

@Composable
private fun ViralIANavigationRail(
    currentRoute: String?,
    onNavigate: (MainNavDestination) -> Unit
) {
    NavigationRail(
        containerColor = SurfaceDark,
        header = {
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 16.dp)
            ) {
                ViralIABrandBadge()
            }
        },
        modifier = Modifier
            .fillMaxHeight()
            .navigationBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        MainNavDestination.entries.forEach { dest ->
            val selected = isDestinationSelected(currentRoute, dest)
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(dest) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label
                    )
                },
                label = {
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = PurpleLight,
                    selectedTextColor = PurpleSoft,
                    indicatorColor = PurpleContainer,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                ),
                modifier = Modifier.testTag(dest.testTag)
            )
        }
    }
}

private fun isDestinationSelected(currentRoute: String?, dest: MainNavDestination): Boolean {
    if (currentRoute == null) return false
    return if (dest == MainNavDestination.CREAR) {
        currentRoute.startsWith(Routes.CREATE)
    } else {
        currentRoute == dest.route
    }
}

private fun navigateToTab(navController: NavHostController, dest: MainNavDestination) {
    navController.navigate(dest.route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
