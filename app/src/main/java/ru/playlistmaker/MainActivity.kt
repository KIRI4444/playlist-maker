package ru.playlistmaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import ru.playlistmaker.ui.theme.PlaylistTheme
import ru.playlistmaker.ui.theme.ThemePreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.core.view.WindowCompat
import org.koin.core.context.GlobalContext
import ru.playlistmaker.ui.SearchViewModel
import ru.playlistmaker.library.LibraryViewModel

class MainActivity : ComponentActivity() {
    private val searchViewModel: SearchViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == SearchViewModel::class.java)
                return GlobalContext.get().get<SearchViewModel>() as T
            }
        }
    }
    private val libraryViewModel: LibraryViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == LibraryViewModel::class.java)
                return GlobalContext.get().get<LibraryViewModel>() as T
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val preferences = remember { ThemePreferences(applicationContext) }
            val dark by preferences.dark.collectAsState(initial = false)
            val scope = rememberCoroutineScope()
            val navController = rememberNavController()
            val entry by navController.currentBackStackEntryAsState()
            val isHome = entry?.destination?.route == PlaylistScreen.HOME.name
            SideEffect { WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !dark && !isHome }
            PlaylistTheme(dark) {
                PlaylistHost(navController, searchViewModel, libraryViewModel, dark) { value ->
                    scope.launch { preferences.setDark(value) }
                }
            }
        }
    }
}
