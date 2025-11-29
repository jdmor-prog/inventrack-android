package com.inventrack.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.inventrack.data.api.RetrofitClient
import com.inventrack.ui.login.LoginScreen
import com.inventrack.ui.products.ProductsScreen
import com.inventrack.ui.theme.InvenTrackTheme
import com.inventrack.utils.TokenManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize RetrofitClient with context
        RetrofitClient.initialize(this)
        
        setContent {
            InvenTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    InvenTrackApp()
                }
            }
        }
    }
}


@Composable
fun InvenTrackApp() {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    var isLoggedIn by remember { mutableStateOf(tokenManager.isLoggedIn()) }
    var hasEnteredApp by remember { mutableStateOf(tokenManager.isLoggedIn()) }
    val navController = rememberNavController()

    if (!hasEnteredApp) {
        LoginScreen(
            onLoginSuccess = {
                isLoggedIn = true
                hasEnteredApp = true
            },
            onContinueAsGuest = {
                isLoggedIn = false
                hasEnteredApp = true
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    listOf(
                        Screen.Products,
                        Screen.Warehouses,
                        Screen.Movements,
                        Screen.Profile
                    ).forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "products",
                modifier = Modifier.padding(padding)
            ) {
                composable("products") {
                    ProductsScreen(isLoggedIn = isLoggedIn)
                }
                composable("warehouses") {
                    if (!isLoggedIn) {
                        GuestAccessDenied(
                            onLogin = {
                                hasEnteredApp = false
                            }
                        )
                    } else {
                        com.inventrack.ui.warehouses.WarehousesScreen()
                    }
                }
                composable("movements") {
                    if (!isLoggedIn) {
                        GuestAccessDenied(
                            onLogin = {
                                hasEnteredApp = false
                            }
                        )
                    } else {
                        com.inventrack.ui.movements.MovementsScreen()
                    }
                }
                composable("profile") {
                    if (!isLoggedIn) {
                        GuestAccessDenied(
                            onLogin = {
                                hasEnteredApp = false
                            }
                        )
                    } else {
                        com.inventrack.ui.profile.ProfileScreen(
                            onLogout = {
                                isLoggedIn = false
                                hasEnteredApp = false
                                navController.navigate("products") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            onManageUsers = {
                                navController.navigate("users")
                            }
                        )
                    }
                }
                composable("users") {
                    if (!isLoggedIn) {
                        GuestAccessDenied(
                            onLogin = {
                                hasEnteredApp = false
                            }
                        )
                    } else {
                        com.inventrack.ui.users.UsersScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun GuestAccessDenied(onLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Locked",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Acceso Restringido",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Esta función requiere iniciar sesión",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Los invitados solo pueden ver productos",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Iniciar Sesión")
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Products : Screen("products", "Productos", Icons.Default.ShoppingCart)
    object Warehouses : Screen("warehouses", "Almacenes", Icons.Default.Home)
    object Movements : Screen("movements", "Movimientos", Icons.Default.List)
    object Profile : Screen("profile", "Perfil", Icons.Default.Person)
}
