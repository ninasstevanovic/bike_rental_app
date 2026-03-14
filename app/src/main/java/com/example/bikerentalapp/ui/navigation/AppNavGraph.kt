package com.example.bikerentalapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bikerentalapp.ui.login.LoginScreen
import com.example.bikerentalapp.ui.login.RegisterScreen
import com.example.bikerentalapp.viewmodel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikerentalapp.ui.bike.BikeDetailsScreen
import com.example.bikerentalapp.ui.history.RentalHistoryScreen
import com.example.bikerentalapp.ui.map.MapScreen
import com.example.bikerentalapp.ui.profile.ProfileScreen
import com.example.bikerentalapp.viewmodel.MapViewModel
import com.example.bikerentalapp.ui.rental.ActiveRentalScreen
import com.example.bikerentalapp.ui.rental.QrScanScreen
import com.example.bikerentalapp.ui.report.ReportProblemScreen
import com.example.bikerentalapp.viewmodel.RentalViewModel


@Composable
fun AppNavGraph(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val mapViewModel: MapViewModel = viewModel()
    val rentalViewModel: RentalViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("map")
                },
                onRegisterClick = {
                    navController.navigate("register")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack("login", inclusive = false)
                }
            )
        }

        composable("map") {
            MapScreen(
                viewModel = mapViewModel,
                activeRental = rentalViewModel.activeRental.collectAsState().value,
                onBikeSelected = { bikeId ->
                    navController.navigate("bikeDetails/$bikeId")
                },
                onOpenHistory = {
                    navController.navigate("history")
                },
                onOpenProfile = {
                    navController.navigate("profile")
                },
                onOpenActiveRental = {
                    navController.navigate("activeRental")
                }
            )
        }

        composable("bikeDetails/{bikeId}") { backStack ->
            val bikeId = backStack.arguments?.getString("bikeId")!!
            BikeDetailsScreen(
                bikeId = bikeId,
                mapViewModel = mapViewModel,
                onStartScan = { navController.navigate("qrScan/$bikeId") },
                onReportProblem = { navController.navigate("reportProblem/$bikeId") },
                onBack = { navController.popBackStack() }
            )
        }

        composable("qrScan/{expectedBikeId}") { backStack ->
            val expectedId = backStack.arguments?.getString("expectedBikeId")!!
            QrScanScreen(
                expectedBikeId = expectedId,
                rentalViewModel = rentalViewModel,
                mapViewModel = mapViewModel,
                onRentalStarted = { navController.navigate("activeRental") },
                onBack = { navController.popBackStack() }
            )
        }

        composable("activeRental") {
            ActiveRentalScreen(
                viewModel = rentalViewModel,
                mapViewModel = mapViewModel,
                onFinish = { navController.popBackStack("map", false) },
                onReportProblem = { bikeId ->
                    navController.navigate("reportProblem/$bikeId")
                },
                onBackToMap = {
                    navController.popBackStack("map", false)
                },
                onViewParkingOnMap = {
                    navController.popBackStack("map", false)
                }

            )
        }


        composable("history") {
            RentalHistoryScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("profile") {
            ProfileScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onLogoutToLogin = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }



        composable("reportProblem/{bikeId}") { backStack ->
            val bikeId = backStack.arguments?.getString("bikeId")!!
            ReportProblemScreen(
                bikeId = bikeId,
                onSubmitted = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }


    }
}

