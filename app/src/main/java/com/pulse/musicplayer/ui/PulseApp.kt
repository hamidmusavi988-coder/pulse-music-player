package com.pulse.musicplayer.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.pulse.musicplayer.ui.components.MiniPlayer
import com.pulse.musicplayer.ui.screens.*
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
@Composable fun PulseApp(vm: PlayerViewModel) {
    val nav = rememberNavController(); val backStack by nav.currentBackStackEntryAsState(); val route = backStack?.destination?.route ?: "library"
    Scaffold(bottomBar = {
        Column {
            MiniPlayer(vm.state.collectAsState().value, onOpen = { nav.navigate("nowplaying") }, onToggle = { vm.togglePlayPause() }, onNext = { vm.next() })
            NavigationBar {
                listOf(Triple("library","Library",Icons.Default.LibraryMusic), Triple("playlists","Playlists",Icons.Default.PlaylistPlay), Triple("favorites","Favorites",Icons.Default.Favorite), Triple("equalizer","Equalizer",Icons.Default.Equalizer), Triple("settings","Settings",Icons.Default.Settings)).forEach { (r,label,icon) ->
                    NavigationBarItem(selected = route==r, onClick = { nav.navigate(r){ popUpTo("library"); launchSingleTop=true } }, icon = { Icon(icon, label) }, label = { Text(label) })
                }
            }
        }
    }) { padding ->
        NavHost(nav, startDestination = "library", Modifier.padding(padding)) {
            composable("library") { LibraryScreen(vm) { nav.navigate("nowplaying") } }
            composable("nowplaying") { NowPlayingScreen(vm) }
            composable("playlists") { PlaylistsScreen(vm) }
            composable("favorites") { FavoritesScreen(vm) { nav.navigate("nowplaying") } }
            composable("equalizer") { EqualizerScreen(vm) }
            composable("settings") { SettingsScreen(vm) }
        }
    }
}
