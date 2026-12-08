package com.example.ternakku.ui.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.local.SessionEvents
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.auth.RegisterScreen
import com.example.ternakku.ui.hewan.HewanDetailScreen
import com.example.ternakku.ui.hewan.HewanFormScreen
import com.example.ternakku.ui.hewan.HewanListScreen
import com.example.ternakku.ui.profile.ProfileScreen

object Routes {
    const val LOGIN = "login?email={email}"
    const val REGISTER = "register"
    const val LIST = "list"
    const val DETAIL = "detail/{id}"
    const val FORM = "form?id={id}"

    fun login(email: String? = null) =
        if (email.isNullOrBlank()) "login" else "login?email=${Uri.encode(email)}"

    fun detail(id: Int) = "detail/$id"

    fun form(id: Int? = null) = if (id == null) "form" else "form?id=$id"
}

@Composable
fun AppNavHost(startDestination: String) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Kalau server nolak token (401/403) -> sesi dihapus, paksa balik ke Login
    LaunchedEffect(Unit) {
        SessionEvents.expired.collect {
            Toast.makeText(context, "Sesi berakhir, silakan login lagi", Toast.LENGTH_SHORT).show()
            navController.navigate(Routes.login()) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(
            route = Routes.LOGIN,
            arguments = listOf(navArgument("email") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { entry ->
            LoginScreen(
                initialEmail = entry.arguments?.getString("email").orEmpty(),
                onLoginSuccess = {
                    navController.navigate(Routes.LIST) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onGoToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { email ->
                    Toast.makeText(context, "Registrasi berhasil, silakan login", Toast.LENGTH_SHORT).show()
                    navController.navigate(Routes.login(email)) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LIST) {
            HewanListScreen(
                onAdd = { navController.navigate(Routes.form()) },
                onOpen = { id -> navController.navigate(Routes.detail(id)) },
                onEdit = { id -> navController.navigate(Routes.form(id)) },
                onProfile = { navController.navigate("profile") },
                onLoggedOut = {
                    navController.navigate(Routes.login()) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            HewanDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.form(id)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) {
            HewanFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable("profile") {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Routes.login()) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}