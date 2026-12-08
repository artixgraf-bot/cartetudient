package com.local.carteetu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.local.carteetu.data.LocalRepository
import com.local.carteetu.ui.AbsencesScreen
import com.local.carteetu.ui.CardScreen
import com.local.carteetu.ui.NotesScreen
import com.local.carteetu.ui.ProfileFormScreen
import com.local.carteetu.ui.ScheduleScreen
import com.local.carteetu.ui.theme.CarteEtudianteTheme
import com.local.carteetu.ui.theme.NavBarDark
import com.local.carteetu.ui.theme.NavBarGreen
import com.local.carteetu.ui.theme.NavBarIconInactive

private data class Destination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val destinations = listOf(
    Destination("carte", "Carte", Icons.Filled.CreditCard),
    Destination("profil", "Profil", Icons.Filled.Person),
    Destination("notes", "Notes", Icons.Filled.ListAlt),
    Destination("edt", "Planning", Icons.Filled.CalendarMonth),
    Destination("absences", "Absences", Icons.Filled.EventBusy)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = LocalRepository(applicationContext)

        setContent {
            CarteEtudianteTheme {
                val navController = rememberNavController()
                var studentRefreshKey by remember { mutableStateOf(0) }

                Scaffold(
                    bottomBar = {
                        val backStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = backStackEntry?.destination?.route
                        NavigationBar(
                            containerColor = NavBarDark,
                            contentColor = NavBarIconInactive
                        ) {
                            destinations.forEach { dest ->
                                NavigationBarItem(
                                    selected = currentRoute == dest.route,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = { Text(dest.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = androidx.compose.ui.graphics.Color.White,
                                        selectedTextColor = androidx.compose.ui.graphics.Color.White,
                                        indicatorColor = NavBarGreen,
                                        unselectedIconColor = NavBarIconInactive,
                                        unselectedTextColor = NavBarIconInactive
                                    )
                                )
                            }
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "carte",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("carte") {
                            // studentRefreshKey force la relecture après modification du profil
                            val student = remember(studentRefreshKey) { repository.getStudentInfo() }
                            CardScreen(
                                student = student,
                                onNavigateAccueil = {
                                    navController.navigate("carte") {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateProfil = {
                                    navController.navigate("profil") {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        composable("profil") {
                            ProfileFormScreen(repository = repository) {
                                studentRefreshKey++
                                navController.navigate("carte") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                }
                            }
                        }
                        composable("notes") {
                            NotesScreen(repository = repository)
                        }
                        composable("edt") {
                            ScheduleScreen(repository = repository)
                        }
                        composable("absences") {
                            AbsencesScreen(repository = repository)
                        }
                    }
                }
            }
        }
    }
}
