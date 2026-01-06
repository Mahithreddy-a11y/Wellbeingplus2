package com.example.wellbeingplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.wellbeingplus.data.WellnessRepository
import com.example.wellbeingplus.data.local.DatabaseProvider
import com.example.wellbeingplus.navigation.Screen
import com.example.wellbeingplus.network.NetworkProvider
import com.example.wellbeingplus.ui.screens.AddEntryScreen
import com.example.wellbeingplus.ui.screens.HistoryScreen
import com.example.wellbeingplus.ui.screens.HomeScreen
import com.example.wellbeingplus.ui.screens.SettingsScreen
import com.example.wellbeingplus.ui.theme.WellBeingPlusTheme
import com.example.wellbeingplus.viewmodel.WellnessViewModel
import com.example.wellbeingplus.viewmodel.WellnessViewModelFactory
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = DatabaseProvider.provideDatabase(this)
        val repo = WellnessRepository(db.wellnessEntryDao())
        val factory = WellnessViewModelFactory(repo,)

        setContent {
            WellBeingPlusApp(factory)
        }
    }
}

@Composable
fun WellBeingPlusApp(factory: WellnessViewModelFactory) {
    val navController = rememberNavController()
    val vm: WellnessViewModel = viewModel(factory = factory)

    // collect theme state from ViewModel
    val isDarkTheme by vm.isDarkTheme.collectAsState()

    WellBeingPlusTheme(darkTheme = isDarkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppNavHost(navController, vm)
        }
    }
}


@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: WellnessViewModel
) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onAddEntryClick = { navController.navigate(Screen.AddEntry.route) },
                onHistoryClick = { navController.navigate(Screen.History.route) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.AddEntry.route) {
            AddEntryScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
