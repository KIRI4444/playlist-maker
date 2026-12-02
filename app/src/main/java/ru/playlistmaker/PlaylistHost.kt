package ru.playlistmaker

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import ru.playlistmaker.ui.SearchViewModel

@Composable
fun PlaylistHost(navController: NavHostController, searchViewModel: SearchViewModel) {
    NavHost(navController = navController, startDestination = PlaylistScreen.HOME.name) {
        composable(PlaylistScreen.HOME.name) { MainScreen { navController.navigate(it.screen().name) } }
        composable(PlaylistScreen.SEARCH.name) {
            SearchScreen(searchViewModel, { navController.popBackStack() }) {
                searchViewModel.select(it)
                navController.navigate(PlaylistScreen.TRACK.name)
            }
        }
        composable(PlaylistScreen.TRACK.name) { TrackDetailsScreen(searchViewModel.selectedTrack) { navController.popBackStack() } }
        composable(PlaylistScreen.SETTINGS.name) { SettingsScreen { navController.popBackStack() } }
        composable(PlaylistScreen.PLAYLISTS.name) { LibraryScreen(R.string.playlists) { navController.popBackStack() } }
        composable(PlaylistScreen.FAVORITES.name) { LibraryScreen(R.string.favorites) { navController.popBackStack() } }
    }
}
