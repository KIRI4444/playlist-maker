package ru.playlistmaker

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun PlaylistHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = PlaylistScreen.HOME.name) {
        composable(PlaylistScreen.HOME.name) {
            MainScreen { destination ->
                navController.navigate(destination.screen().name)
            }
        }
        composable(PlaylistScreen.SEARCH.name) { SearchScreen { navController.popBackStack() } }
        composable(PlaylistScreen.SETTINGS.name) { SettingsScreen { navController.popBackStack() } }
        composable(PlaylistScreen.PLAYLISTS.name) { LibraryScreen(R.string.playlists) { navController.popBackStack() } }
        composable(PlaylistScreen.FAVORITES.name) { LibraryScreen(R.string.favorites) { navController.popBackStack() } }
    }
}
