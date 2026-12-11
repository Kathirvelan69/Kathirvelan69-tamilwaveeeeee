package com.example.tamilwave

import android.Manifest
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

class MainActivity : ComponentActivity() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller by mutableStateOf<MediaController?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                MusicApp(controller)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Connect the UI to the background PlaybackService.
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        controllerFuture = future
        future.addListener(
            { controller = future.get() },
            ContextCompat.getMainExecutor(this)
        )
    }

    override fun onStop() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        controller = null
        super.onStop()
    }
}

private enum class Tab(val label: String) { RADIO("Radio"), PODCASTS("Podcasts"), YOUTUBE("YouTube") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MusicApp(controller: MediaController?) {
    var tab by remember { mutableStateOf(Tab.RADIO) }

    // Ask for notification permission on Android 13+ (needed to show the player notification).
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Observe player state.
    var isPlaying by remember { mutableStateOf(false) }
    var nowTitle by remember { mutableStateOf("") }
    var nowSubtitle by remember { mutableStateOf("") }
    DisposableEffect(controller) {
        val c = controller
        if (c == null) return@DisposableEffect onDispose { }
        fun refresh() {
            isPlaying = c.isPlaying
            nowTitle = c.mediaMetadata.title?.toString().orEmpty()
            nowSubtitle = c.mediaMetadata.artist?.toString().orEmpty()
        }
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) = refresh()
        }
        c.addListener(listener)
        refresh()
        onDispose { c.removeListener(listener) }
    }

    fun play(items: List<AudioItem>, index: Int) {
        val c = controller ?: return
        c.setMediaItems(items.map { it.toMediaItem() }, index, 0L)
        c.prepare()
        c.play()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("TamilWave") }) },
        bottomBar = {
            Column {
                if (nowTitle.isNotEmpty()) {
                    MiniPlayer(
                        title = nowTitle,
                        subtitle = nowSubtitle,
                        isPlaying = isPlaying,
                        onToggle = { controller?.let { if (it.isPlaying) it.pause() else it.play() } }
                    )
                }
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == Tab.RADIO, onClick = { tab = Tab.RADIO },
                        icon = { Icon(Icons.Default.Radio, null) }, label = { Text(Tab.RADIO.label) }
                    )
                    NavigationBarItem(
                        selected = tab == Tab.PODCASTS, onClick = { tab = Tab.PODCASTS },
                        icon = { Icon(Icons.Default.Podcasts, null) }, label = { Text(Tab.PODCASTS.label) }
                    )
                    NavigationBarItem(
                        selected = tab == Tab.YOUTUBE, onClick = { tab = Tab.YOUTUBE },
                        icon = { Icon(Icons.Default.LibraryMusic, null) }, label = { Text(Tab.YOUTUBE.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                Tab.RADIO -> AudioList(DummyData.radio, onPlay = ::play)
                Tab.PODCASTS -> AudioList(DummyData.podcasts, onPlay = ::play)
                Tab.YOUTUBE -> YouTubeTab(onPlay = ::play)
            }
        }
    }
}

@Composable
private fun AudioList(items: List<AudioItem>, onPlay: (List<AudioItem>, Int) -> Unit) {
    LazyColumn(Modifier.fillMaxSize()) {
        itemsIndexed(items) { index, item ->
            ListItem(
                headlineContent = { Text(item.title) },
                supportingContent = { Text(item.subtitle) },
                leadingContent = { Icon(Icons.Default.MusicNote, null) },
                modifier = Modifier.clickable { onPlay(items, index) }
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun YouTubeTab(onPlay: (List<AudioItem>, Int) -> Unit) {
    // DUMMY sign-in state. Later: Google Sign-In (Credential Manager) + YouTube Data API v3.
    var signedIn by remember { mutableStateOf(false) }

    if (!signedIn) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Connect your YouTube account to see your playlists.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { signedIn = true }) { Text("Sign in with Google (dummy)") }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            ListItem(
                headlineContent = { Text("Demo User") },
                supportingContent = { Text("demo.user@gmail.com") },
                leadingContent = { Icon(Icons.Default.AccountCircle, null) },
                trailingContent = { TextButton(onClick = { signedIn = false }) { Text("Sign out") } }
            )
            HorizontalDivider()
            AudioList(DummyData.youtubePlaylists, onPlay)
        }
    }
}

@Composable
private fun MiniPlayer(title: String, subtitle: String, isPlaying: Boolean, onToggle: () -> Unit) {
    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggle) {
                Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
            }
        }
    }
}

private fun AudioItem.toMediaItem(): MediaItem =
    MediaItem.Builder()
        .setMediaId(id)
        .setUri(url)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(subtitle)
                .build()
        )
        .build()
