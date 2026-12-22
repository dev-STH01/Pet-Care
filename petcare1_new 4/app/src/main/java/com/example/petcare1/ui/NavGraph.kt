package com.example.petcare1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.petcare1.ui.screens.*
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material.icons.filled.Star


object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val ROLE_SELECTION = "role_selection"
    const val PROVIDER_LOGIN = "provider_login"
    const val PROVIDER_SIGNUP = "provider_signup"
    const val HOME = "home"
    const val PETS = "pets"
    const val BOOKINGS = "bookings"
    const val PROFILE = "profile"
    const val SERVICE_PROVIDER_PROFILE = "service_provider_profile"
    const val ADD_SERVICE = "add_service"
    const val SERVICE_PROVIDER_BOOKINGS = "service_provider_bookings"
    const val SERVICE_PROVIDER_HOME = "service_provider_home"
    const val MAP_SERVICES = "map_services"
    const val PLACES = "places"
    const val PET_SELECT = "pet_select"
    const val BOOKING_CONFIRM = "booking_confirm"
    const val CAMERA = "camera"
    const val PICK_LOCATION = "pick_location"
    const val PROVIDER_RATINGS = "provider_ratings"
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(isServiceProvider: Boolean = false) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainScreenRoutes = if (isServiceProvider) {
        listOf(Routes.SERVICE_PROVIDER_HOME, Routes.ADD_SERVICE, Routes.SERVICE_PROVIDER_BOOKINGS, Routes.PROVIDER_RATINGS, Routes.SERVICE_PROVIDER_PROFILE)
    } else {
        listOf(Routes.HOME, Routes.PETS, Routes.BOOKINGS, Routes.PROFILE)
    }

    val showBottomBar = currentRoute in mainScreenRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                if (isServiceProvider) SBottomNavigationBar(navController)
                else BottomNavigationBar(navController)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.ROLE_SELECTION,
            modifier = Modifier.padding(paddingValues)
        ) {
            // Role Selection
            composable(Routes.ROLE_SELECTION) {
                RoleSelectionScreen(
                    onUserSelected = { navController.navigate(Routes.LOGIN) },
                    onProviderSelected = { navController.navigate(Routes.PROVIDER_LOGIN) }
                )
            }

            // Provider Login/Signup
            composable(Routes.PROVIDER_LOGIN) {
                ProviderLoginScreen(
                    onGoToSignUp = { navController.navigate(Routes.PROVIDER_SIGNUP) },
                    onLoginSuccess = {
                        navController.navigate(Routes.SERVICE_PROVIDER_HOME) {
                            popUpTo(Routes.PROVIDER_LOGIN) { inclusive = true }
                        }
                    },
                    onBackToRoleSelection = {
                        navController.navigate(Routes.ROLE_SELECTION) {
                            popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.PROVIDER_SIGNUP) {
                ProviderSignUpScreen(
                    onBackToLogin = { navController.popBackStack() },
                    onSignUpDone = {
                        navController.navigate(Routes.SERVICE_PROVIDER_HOME) {
                            popUpTo(Routes.PROVIDER_LOGIN) { inclusive = true }
                        }
                    },
                    onBackToRoleSelection = {
                        navController.navigate(Routes.ROLE_SELECTION) {
                            popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.SERVICE_PROVIDER_HOME) {
                ServiceProviderHomeScreen(navController as NavHostController)
            }
            // User Login/Signup
            composable(Routes.LOGIN) {
                LoginScreen(
                    onGoToSignUp = { navController.navigate(Routes.SIGNUP) },
                    onLoginSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onBackToRoleSelection = {
                        navController.navigate(Routes.ROLE_SELECTION) {
                            popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.SIGNUP) {
                SignUpScreen(
                    onBackToLogin = { navController.popBackStack() },
                    onSignUpDone = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onBackToRoleSelection = {
                        navController.navigate(Routes.ROLE_SELECTION) {
                            popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                        }
                    }
                )
            }

            //user screens
            composable(Routes.HOME) { ServicesScreen(navController) }
            composable(Routes.PETS) { PetScreen(navController, returnAfterAdd = false) }
            composable(Routes.BOOKINGS) { BookingsScreen(navController) }
            composable(Routes.PROFILE) {
                ProfileScreen(navController)
            }

            //service provider screens
            composable(Routes.SERVICE_PROVIDER_PROFILE) { ServiceProviderProfileScreen(navController) }
            composable(Routes.ADD_SERVICE) { AddServiceScreen(navController) }
            composable(Routes.SERVICE_PROVIDER_BOOKINGS) { ServiceProviderBookingsScreenWrapper(navController) }
            composable(Routes.PROVIDER_RATINGS) { ProviderRatingsScreen(navController)
            }
            //shared screens
            composable(Routes.CAMERA) {
                CameraCaptureScreen(navController)
            }
            composable(Routes.MAP_SERVICES) { MapServicesScreen(navController) }
            composable(Routes.PICK_LOCATION) {
                PickLocationScreen(navController)
            }
            composable("vet_clinics") { VetClinicListScreen() }

            composable("${Routes.PLACES}/{serviceType}") { backStackEntry ->
                val type = backStackEntry.arguments?.getString("serviceType") ?: "grooming"
                PlacesScreen(navController, type)
            }
            composable("${Routes.PET_SELECT}/{serviceType}") { backStackEntry ->
                val type = backStackEntry.arguments?.getString("serviceType") ?: "grooming"
                PetSelectionScreen(navController, type)
            }
            composable("${Routes.PETS}/add_for_booking/{serviceType}") { backStackEntry ->
                val type = backStackEntry.arguments?.getString("serviceType") ?: "grooming"
                PetScreen(navController, returnAfterAdd = true)
            }
            composable("${Routes.BOOKING_CONFIRM}/{serviceType}") { backStackEntry ->
                val type = backStackEntry.arguments?.getString("serviceType") ?: "grooming"
                BookingConfirmScreen(navController, type)
            }

            // Rating screen
            composable("rating") {
                ServiceRatingScreen(navController)
            }
            composable("booking_success") {
                BookingSuccessScreen(navController)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController, isServiceProvider: Boolean = false, containerColor: Color = Color.White) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val current = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = containerColor) {
        NavigationBarItem(
            selected = current == Routes.HOME,
            onClick = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.HOME) { inclusive = true }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = current == Routes.PETS,
            onClick = {
                navController.navigate(Routes.PETS) {
                    popUpTo(Routes.PETS) { inclusive = true }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.Pets, contentDescription = "Pets") },
            label = { Text("Pets") }
        )
        NavigationBarItem(
            selected = current == Routes.BOOKINGS,
            onClick = {
                navController.navigate(Routes.BOOKINGS) {
                    popUpTo(Routes.BOOKINGS) { inclusive = true }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.DateRange, contentDescription = "Bookings") },
            label = { Text("Bookings") }
        )
        NavigationBarItem(
            selected = current == Routes.PROFILE,
            onClick = {
                navController.navigate(Routes.PROFILE) {
                    popUpTo(Routes.PROFILE) { inclusive = true }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}

@Composable
fun SBottomNavigationBar(navController: NavController, containerColor: Color = Color.White) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val current = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = containerColor) {
        NavigationBarItem(
            selected = current == Routes.SERVICE_PROVIDER_HOME,
            onClick = {
                navController.navigate(Routes.SERVICE_PROVIDER_HOME) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = current == Routes.ADD_SERVICE,
            onClick = {
                navController.navigate(Routes.ADD_SERVICE) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.AddBusiness, contentDescription = "Add Service") },
            label = { Text("Add Service") }
        )
        NavigationBarItem(
            selected = current == Routes.SERVICE_PROVIDER_BOOKINGS,
            onClick = {
                navController.navigate(Routes.SERVICE_PROVIDER_BOOKINGS) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.DateRange, contentDescription = "Bookings") },
            label = { Text("Bookings") }
        )

        NavigationBarItem(
            selected = current == Routes.PROVIDER_RATINGS,
            onClick = {
                navController.navigate(Routes.PROVIDER_RATINGS) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.Star, contentDescription = "Ratings") },
            label = { Text("Ratings") }
        )

        NavigationBarItem(
            selected = current == Routes.SERVICE_PROVIDER_PROFILE,
            onClick = {
                navController.navigate(Routes.SERVICE_PROVIDER_PROFILE) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}

@Composable
fun ServiceProviderBookingsScreenWrapper(navController: NavHostController) {
    Scaffold(
        bottomBar = { SBottomNavigationBar(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            ServiceProviderBookingsScreen()
        }
    }
}