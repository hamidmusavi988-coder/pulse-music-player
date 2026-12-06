package com.pulse.musicplayer
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.media3.common.util.UnstableApi
import com.pulse.musicplayer.data.preferences.AppSettings
import com.pulse.musicplayer.ui.PulseApp
import com.pulse.musicplayer.ui.theme.PulseTheme
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
@UnstableApi
class MainActivity : ComponentActivity() {
    private val vm: PlayerViewModel by viewModels()
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) vm.loadSongs()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestAudioPermission()
        setContent {
            val settings by vm.prefs.settings.collectAsState(initial = AppSettings())
            PulseTheme(mode = settings.themeMode) { PulseApp(vm) }
        }
    }
    private fun requestAudioPermission() {
        val perms = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33) perms += Manifest.permission.READ_MEDIA_AUDIO else perms += Manifest.permission.READ_EXTERNAL_STORAGE
        if (Build.VERSION.SDK_INT >= 33) perms += Manifest.permission.POST_NOTIFICATIONS
        val missing = perms.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isEmpty()) vm.loadSongs() else permissionLauncher.launch(missing.toTypedArray())
    }
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Media buttons: singleTask activity forwards headset / media keys to the player.
        return when (keyCode) {
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_HEADSETHOOK -> { vm.togglePlayPause(); true }
            KeyEvent.KEYCODE_MEDIA_NEXT -> { vm.next(); true }
            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { vm.previous(); true }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
