package mx.edu.utez.hotel.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mx.edu.utez.hotel.AppContainer
import mx.edu.utez.hotel.ui.screens.*
import mx.edu.utez.hotel.ui.viewmodels.*

@Composable
fun AppNavGraph(container: AppContainer) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(container.hotelRepository))
    val hotelViewModel: HotelViewModel = viewModel(factory = HotelViewModelFactory(container.hotelRepository))

    val usuarioActual by authViewModel.usuarioActual.collectAsState()
    val errorMensaje by authViewModel.errorMensaje.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val sesion = container.sessionManager.sesionActiva.first()
        startDestination = if (sesion != null) {
            if (sesion.rol == "ADMIN")
                AppRoutes.AdminDashboard.createRoute(sesion.idUsuario)
            else
                AppRoutes.ClientHome.createRoute(sesion.idUsuario)
        } else {
            AppRoutes.Login.route
        }
    }

    if (startDestination == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(navController = navController, startDestination = startDestination!!) {

        composable(AppRoutes.Login.route) {
            LoginScreen(
                errorMensaje = errorMensaje,
                onLoginClick = { correo, pass ->
                    authViewModel.iniciarSesion(correo, pass) { user ->
                        scope.launch {
                            container.sessionManager.guardarSesion(
                                idUsuario = user.idUsuario,
                                nombre = user.nombreCompleto,
                                rol = user.rol
                            )
                        }
                        val destino = if (user.rol == "ADMIN")
                            AppRoutes.AdminDashboard.createRoute(user.idUsuario)
                        else
                            AppRoutes.ClientHome.createRoute(user.idUsuario)

                        navController.navigate(destino) {
                            popUpTo(AppRoutes.Login.route) { inclusive = true }
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoutes.Register.route)
                }
            )
        }

        composable(AppRoutes.Register.route) {
            RegisterScreen(
                onRegisterSubmit = { nuevoUsuario ->
                    authViewModel.registrarUsuario(nuevoUsuario) { user ->
                        scope.launch {
                            container.sessionManager.guardarSesion(
                                idUsuario = user.idUsuario,
                                nombre = user.nombreCompleto,
                                rol = user.rol
                            )
                        }
                        val destino = if (user.rol == "ADMIN")
                            AppRoutes.AdminDashboard.createRoute(user.idUsuario)
                        else
                            AppRoutes.ClientHome.createRoute(user.idUsuario)

                        navController.navigate(destino) {
                            popUpTo(AppRoutes.Login.route) { inclusive = true }
                        }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoutes.ClientHome.route,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            LaunchedEffect(userId) { authViewModel.cargarUsuario(userId) }

            ClientHomeScreen(
                usuario = usuarioActual,
                hotelViewModel = hotelViewModel,
                onNavigateToProfile = {
                    navController.navigate(AppRoutes.ClientProfile.route)
                },
                onLogout = {
                    scope.launch { container.sessionManager.cerrarSesion() }
                    authViewModel.cerrarSesion()
                    navController.navigate(AppRoutes.Login.route) { popUpTo(0) }
                }
            )
        }

        composable(AppRoutes.ClientProfile.route) {
            ClientProfileScreen(
                usuario = usuarioActual,
                authViewModel = authViewModel,
                onSesionActualizada = { actualizado ->
                    scope.launch {
                        container.sessionManager.guardarSesion(
                            idUsuario = actualizado.idUsuario,
                            nombre = actualizado.nombreCompleto,
                            rol = actualizado.rol
                        )
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoutes.AdminDashboard.route,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            LaunchedEffect(userId) { authViewModel.cargarUsuario(userId) }

            AdminDashboardScreen(
                admin = usuarioActual,
                hotelViewModel = hotelViewModel,
                onNavigateToAddRoom = {
                    navController.navigate(AppRoutes.AddRoom.route)
                },
                onLogout = {
                    scope.launch { container.sessionManager.cerrarSesion() }
                    authViewModel.cerrarSesion()
                    navController.navigate(AppRoutes.Login.route) { popUpTo(0) }
                }
            )
        }

        composable(AppRoutes.AddRoom.route) {
            AddRoomScreen(
                admin = usuarioActual,
                hotelViewModel = hotelViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}