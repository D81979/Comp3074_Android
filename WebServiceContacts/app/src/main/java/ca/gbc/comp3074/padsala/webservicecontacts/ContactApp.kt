package ca.gbc.comp3074.padsala.webservicecontacts

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ca.gbc.comp3074.padsala.webservicecontacts.ui.ContactDetailsScreen
import ca.gbc.comp3074.padsala.webservicecontacts.ui.ContactListScreen

@Composable
fun ContactApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "contacts"
    ) {
        composable("contacts") {
            ContactListScreen(
                onContactClick = { userId ->
                    navController.navigate("details/$userId")
                }
            )
        }

        composable(
            route = "details/{userId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType }
            )
        ) { entry ->
            ContactDetailsScreen(
                userId = entry.arguments?.getInt("userId"),
                onBack = { navController.popBackStack() }
            )
        }
    }
}