package ru.playlistmaker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import ru.playlistmaker.library.FavoritesScreen
import ru.playlistmaker.library.LibraryViewModel
import ru.playlistmaker.library.NewPlaylistScreen
import ru.playlistmaker.library.PlaylistDetailsScreen
import ru.playlistmaker.library.PlaylistsScreen
import ru.playlistmaker.ui.SearchViewModel

@Composable
fun PlaylistHost(navController: NavHostController, searchViewModel: SearchViewModel, libraryViewModel: LibraryViewModel, darkTheme: Boolean = false, onDarkThemeChange: (Boolean) -> Unit = {}) {
    fun openTrack(id: Long) { navController.navigate("${PlaylistScreen.TRACK.name}/$id") }
    NavHost(navController = navController, startDestination = PlaylistScreen.HOME.name) {
        composable(PlaylistScreen.HOME.name) { MainScreen { navController.navigate(it.screen().name) } }
        composable(PlaylistScreen.SEARCH.name) {
            SearchScreen(searchViewModel, libraryViewModel, { navController.popBackStack() }) { track -> libraryViewModel.saveAndOpen(track, ::openTrack) }
        }
        composable("${PlaylistScreen.TRACK.name}/{trackId}", arguments = listOf(navArgument("trackId") { type = NavType.LongType })) { entry ->
            val id = entry.arguments?.getLong("trackId") ?: return@composable
            LaunchedEffect(id) { libraryViewModel.loadTrack(id) }
            val track by libraryViewModel.track.collectAsState()
            TrackDetailsScreen(track?.takeIf { it.id == id }, libraryViewModel, { navController.popBackStack() }) { navController.navigate(PlaylistScreen.NEW_PLAYLIST.name) }
        }
        composable(PlaylistScreen.SETTINGS.name) { SettingsScreen(darkTheme, onDarkThemeChange) { navController.popBackStack() } }
        composable(PlaylistScreen.PLAYLISTS.name) {
            PlaylistsScreen(libraryViewModel, { navController.popBackStack() }, { navController.navigate(PlaylistScreen.NEW_PLAYLIST.name) }) { id -> navController.navigate("${PlaylistScreen.PLAYLIST.name}/$id") }
        }
        composable(PlaylistScreen.NEW_PLAYLIST.name) { NewPlaylistScreen(libraryViewModel) { navController.popBackStack() } }
        composable("${PlaylistScreen.PLAYLIST.name}/{playlistId}", arguments = listOf(navArgument("playlistId") { type = NavType.LongType })) { entry ->
            val id = entry.arguments?.getLong("playlistId") ?: return@composable
            PlaylistDetailsScreen(libraryViewModel, id, { navController.popBackStack() }, ::openTrack)
        }
        composable(PlaylistScreen.FAVORITES.name) { FavoritesScreen(libraryViewModel, { navController.popBackStack() }, ::openTrack) }
    }
}
