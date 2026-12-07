package com.example.ucp2pam.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.ui.screens.HewanFormScreen
import com.example.ucp2pam.ui.screens.HewanListScreen
import com.example.ucp2pam.ui.screens.LoginScreen
import com.example.ucp2pam.ui.screens.RegisterScreen
import com.example.ucp2pam.ui.viewmodel.SessionViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LIST = "list"
    const val FORM = "form?id={id}"

    fun form(id: Int? = null) = if (id == null) "form" else "form?id=$id"
}

@Composable
fun AppNavigation(sessionVm: SessionViewModel = viewModel()) {
    val loggedIn by sessionVm.isLoggedIn.collectAsState()
    val navController = rememberNavController()

    when (val state = loggedIn) {
        null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        else -> {
            val startDestination = if (state) Routes.LIST else Routes.LOGIN

            // Token hilang (logout / sesi berakhir 401-403) -> paksa kembali ke Login
            LaunchedEffect(state) {
                val current = navController.currentDestination?.route
                if (!state && current != null &&
                    current != Routes.LOGIN && current != Routes.REGISTER
                ) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }

            NavHost(navController = navController, startDestination = startDestination) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(Routes.LIST) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        onGoRegister = { navController.navigate(Routes.REGISTER) }
                    )
                }

                composable(Routes.REGISTER) {
                    RegisterScreen(
                        onRegistered = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.LIST) {
                    HewanListScreen(
                        onAdd = { navController.navigate(Routes.form()) },
                        onEdit = { id -> navController.navigate(Routes.form(id)) },
                        onLogout = { sessionVm.logout() }
                    )
                }

                composable(
                    route = Routes.FORM,
                    arguments = listOf(
                        navArgument("id") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) {
                    HewanFormScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}