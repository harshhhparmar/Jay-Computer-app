package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

const val PHONE_NUMBER = "+919925658113"
const val WHATSAPP_NUMBER = "919925658113"
const val ADDRESS_URL = "geo:0,0?q=Bus Station Road, Halvad 363330"

const val ROUTE_HOME = "home"
const val ROUTE_SERVICES = "services"
const val ROUTE_INQUIRY = "inquiry"
const val ROUTE_ABOUT = "about"

fun navigateToTab(navController: NavController, route: String) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    if (currentRoute == route) return

    if (route == ROUTE_HOME) {
        val popped = navController.popBackStack(ROUTE_HOME, inclusive = false)
        if (!popped) {
            navController.navigate(ROUTE_HOME) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
        return
    }

    if (route == ROUTE_SERVICES && currentRoute?.startsWith("service_details") == true) {
        if (navController.popBackStack(ROUTE_SERVICES, inclusive = false)) {
            return
        }
    }

    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
    val view = LocalView.current
    val context = LocalContext.current

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (currentRoute == ROUTE_INQUIRY) {
                FloatingActionButton(
                    onClick = { openDialer(context) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .testTag("call_support_fab")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Call Support")
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    color = Color(0xFFFBF9FF),
                    shadowElevation = 10.dp,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CustomBottomNavItem(
                            icon = if (currentRoute == ROUTE_HOME) Icons.Filled.Home else Icons.Outlined.Home,
                            label = "Home",
                            selected = currentRoute == ROUTE_HOME,
                            testTag = "nav_home",
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                navigateToTab(navController, ROUTE_HOME)
                            }
                        )
                        CustomBottomNavItem(
                            icon = if (currentRoute == ROUTE_SERVICES) Icons.AutoMirrored.Filled.List else Icons.AutoMirrored.Outlined.List,
                            label = "Services",
                            selected = currentRoute == ROUTE_SERVICES,
                            testTag = "nav_services",
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                navigateToTab(navController, ROUTE_SERVICES)
                            }
                        )
                        CustomBottomNavItem(
                            icon = if (currentRoute == ROUTE_INQUIRY) Icons.Filled.Email else Icons.Outlined.Email,
                            label = "Inquiry",
                            selected = currentRoute == ROUTE_INQUIRY,
                            testTag = "nav_inquiry",
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                navigateToTab(navController, ROUTE_INQUIRY)
                            }
                        )
                        CustomBottomNavItem(
                            icon = if (currentRoute == ROUTE_ABOUT) Icons.Filled.Info else Icons.Outlined.Info,
                            label = "About",
                            selected = currentRoute == ROUTE_ABOUT,
                            testTag = "nav_about",
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                navigateToTab(navController, ROUTE_ABOUT)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            modifier = modifier.padding(innerPadding),
            enterTransition = {
                if (targetState.destination.route?.startsWith("service_details") == true) {
                    fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            tween(200, easing = FastOutSlowInEasing)
                        )
                } else {
                    EnterTransition.None
                }
            },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = {
                if (initialState.destination.route?.startsWith("service_details") == true) {
                    fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Right,
                            tween(180, easing = FastOutSlowInEasing)
                        )
                } else {
                    ExitTransition.None
                }
            }
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(navController)
            }
            composable(ROUTE_SERVICES) {
                ServicesScreen(navController)
            }
            composable(
                "service_details/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                val service = remember(id) { ServicesData.services.find { it.id == id } }
                if (service != null) {
                    ServiceDetailsScreen(navController, service)
                }
            }
            composable(ROUTE_INQUIRY) { InquiryScreen() }
            composable(ROUTE_ABOUT) { AboutScreen() }
        }
    }
}

// Helpers
fun openWhatsApp(context: Context, message: String = "") {
    try {
        val uri = Uri.parse("https://wa.me/$WHATSAPP_NUMBER?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
    }
}

fun openDialer(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE_NUMBER"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Dialer not available", Toast.LENGTH_SHORT).show()
    }
}

fun openMaps(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ADDRESS_URL))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Maps app not available", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun RowScope.CustomBottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val activeColor = Color(0xFF5E35B1)
    val inactiveColor = Color(0xFF9E9E9E)
    val indicatorColor = Color(0xFFEDE7F6)

    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1.0f,
        animationSpec = tween(140, easing = FastOutSlowInEasing),
        label = "scale"
    )
    val color by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveColor,
        animationSpec = tween(140, easing = FastOutSlowInEasing),
        label = "color"
    )
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(140, easing = FastOutSlowInEasing),
        label = "alpha"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .drawBehind {
                        if (indicatorAlpha > 0f) {
                            drawRoundRect(
                                color = indicatorColor.copy(alpha = indicatorAlpha),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        }
                    }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                )
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = color,
                maxLines = 1
            )
        }
    }
}
