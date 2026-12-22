
package com.s22.loys

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

private val gold = Color(0xFFFFC857)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LoysApp()
        }
    }
}

@Composable
fun LoysApp() {

    var page by remember { mutableIntStateOf(-1) }
    var selected by remember { mutableIntStateOf(0) }
    var refresh by remember { mutableIntStateOf(0) }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val menuItems = listOf(
        "Now Playing",
        "Universal Player",
        "Music",
        "Cover Flow",
        "Playlists",
        "Settings"
    )

    // Izin notifikasi Android 13+
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            refresh++
        }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {

            val permission =
                Manifest.permission.POST_NOTIFICATIONS

            if (
                context.checkSelfPermission(permission) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }

    // Refresh ketika kembali dari pengaturan Android
    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refresh++
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Broadcast status pemutar musik
    DisposableEffect(context) {

        val receiver =
            object : android.content.BroadcastReceiver() {

                override fun onReceive(
                    context: android.content.Context?,
                    intent: Intent?
                ) {

                    if (
                        intent?.action ==
                        LoysPlaybackService.ACTION_STATE_CHANGED
                    ) {
                        LocalMusicController.updatePlaybackState(
                            intent.getBooleanExtra(
                                LoysPlaybackService.EXTRA_IS_PLAYING,
                                false
                            )
                        )
                    }

                    refresh++
                }
            }

        val filter =
            android.content.IntentFilter().apply {
                addAction(LoysNotificationListener.ACTION_UPDATE)
                addAction(LoysPlaybackService.ACTION_STATE_CHANGED)
            }

        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(
                receiver,
                filter,
                android.content.Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    // Informasi musik lokal dan eksternal
    val localSong = LocalMusicController.currentSong
    val localPlaying = LocalMusicController.isPlaying

    val songTitle = localSong?.title
        ?: LoysNotificationListener.songTitle

    val artist = localSong?.artist
        ?: LoysNotificationListener.artist

    val currentApp = if (localSong != null) {
        "LOYS Local Music"
    } else {
        LoysNotificationListener.currentApp
    }

    val isPlaying = if (localSong != null) {
        localPlaying
    } else {
        LoysNotificationListener.isPlaying
    }

    val albumArt: Bitmap? = if (localSong != null) {
        null
    } else {
        LoysNotificationListener.albumArt
    }

    // Status akses Notification Listener
    val hasMediaAccess = remember(refresh) {
        try {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            )

            enabled?.contains(context.packageName) == true

        } catch (_: Exception) {
            false
        }
    }

    // Kontrol musik
    val playPauseAction = {
        if (LocalMusicController.currentSong != null) {
            LocalMusicController.toggle(context)
        } else {
            LoysNotificationListener.playPause()
        }
    }

    val nextAction = {
        if (LocalMusicController.currentSong != null) {
            LocalMusicController.next(context)
        } else {
            LoysNotificationListener.next()
        }
    }

    val previousAction = {
        if (LocalMusicController.currentSong != null) {
            LocalMusicController.previous(context)
        } else {
            LoysNotificationListener.previous()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07152B))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Header
        Text(
            "LOYS",
            color = gold,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            "S22 × ChatGPT",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 11.sp
        )

        Spacer(Modifier.height(20.dp))

        // Menu utama
        if (page == -1) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center
            ) {

                menuItems.forEachIndexed { index, item ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected == index) {
                                    gold.copy(alpha = 0.22f)
                                } else {
                                    Color.White.copy(alpha = 0.06f)
                                }
                            )
                            .clickable {
                                selected = index
                                page = index
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            item,
                            color = if (selected == index) {
                                gold
                            } else {
                                Color.White
                            },
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.weight(1f))

                        if (selected == index) {
                            Icon(
                                Icons.Default.ChevronRight,
                                null,
                                tint = gold
                            )
                        }
                    }
                }
            }

        } else {

            PageContent(
                page = page,
                songTitle = songTitle,
                artist = artist,
                currentApp = currentApp,
                isPlaying = isPlaying,
                albumArt = albumArt,
                hasMediaAccess = hasMediaAccess,
                gold = gold,
                onBack = { page = -1 },
                onMediaAccess = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                        )
                    )
                },
                onPlayPause = playPauseAction,
                onNext = nextAction,
                onPrevious = previousAction
            )
        }

        Spacer(Modifier.height(16.dp))

        // Click Wheel
        ClickWheel(
            selected = selected,
            isPlaying = isPlaying,
            onMenu = {
                page = -1
            },
            onPrevious = previousAction,
            onNext = nextAction,
            onPlayPause = playPauseAction,
            onSelect = {
                page = selected
            },
            onRotate = { direction ->
                selected =
                    (selected + direction + menuItems.size) %
                    menuItems.size
            }
        )
    }
}

// CLICK WHEEL
@Composable
fun ClickWheel(
    selected: Int,
    isPlaying: Boolean,
    onMenu: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPlayPause: () -> Unit,
    onSelect: () -> Unit,
    onRotate: (Int) -> Unit
) {

    var accumulatedRotation by remember {
        mutableFloatStateOf(0f)
    }

    val currentOnRotate by rememberUpdatedState(onRotate)

    Box(
        modifier = Modifier
            .size(260.dp)
            .shadow(20.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xFF192D49))
            .pointerInput(Unit) {

                detectDragGestures(
                    onDragStart = {
                        accumulatedRotation = 0f
                    }
                ) { change, dragAmount ->

                    val centerX = size.width / 2f
                    val centerY = size.height / 2f

                    val currentX = change.position.x
                    val currentY = change.position.y

                    val previousX = currentX - dragAmount.x
                    val previousY = currentY - dragAmount.y

                    val currentRadius = sqrt(
                        (currentX - centerX) *
                        (currentX - centerX) +
                        (currentY - centerY) *
                        (currentY - centerY)
                    )

                    val previousRadius = sqrt(
                        (previousX - centerX) *
                        (previousX - centerX) +
                        (previousY - centerY) *
                        (previousY - centerY)
                    )

                    val innerRadius = size.minDimension * 0.22f
                    val outerRadius = size.minDimension * 0.49f

                    if (
                        currentRadius > innerRadius &&
                        currentRadius < outerRadius &&
                        previousRadius > innerRadius
                    ) {

                        val previousAngle = atan2(
                            previousY - centerY,
                            previousX - centerX
                        )

                        val currentAngle = atan2(
                            currentY - centerY,
                            currentX - centerX
                        )

                        var delta = currentAngle - previousAngle

                        val pi = PI.toFloat()

                        if (delta > pi) {
                            delta -= 2f * pi
                        }

                        if (delta < -pi) {
                            delta += 2f * pi
                        }

                        accumulatedRotation += delta

                        val threshold = 0.35f

                        if (accumulatedRotation >= threshold) {
                            currentOnRotate(1)
                            accumulatedRotation = 0f
                        } else if (accumulatedRotation <= -threshold) {
                            currentOnRotate(-1)
                            accumulatedRotation = 0f
                        }
                    }

                    change.consume()
                }
            },
        contentAlignment = Alignment.Center
    ) {

        // Tombol tengah
        Box(
            modifier = Modifier
                .size(105.dp)
                .clip(CircleShape)
                .background(Color(0xFF0A1930))
                .clickable {
                    onSelect()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                "LOYS",
                color = gold,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }

        // MENU
        Text(
            "MENU",
            color = gold,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clickable { onMenu() }
                .padding(18.dp)
        )

        // PREVIOUS
        Icon(
            Icons.Default.SkipPrevious,
            "Previous",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clickable { onPrevious() }
                .padding(18.dp)
                .size(28.dp)
        )

        // NEXT
        Icon(
            Icons.Default.SkipNext,
            "Next",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable { onNext() }
                .padding(18.dp)
                .size(28.dp)
        )

        // PLAY / PAUSE
        Icon(
            if (isPlaying) {
                Icons.Default.Pause
            } else {
                Icons.Default.PlayArrow
            },
            "Play Pause",
            tint = gold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clickable { onPlayPause() }
                .padding(18.dp)
                .size(28.dp)
        )
    }
}

// ALBUM ARTWORK
@Composable
fun AlbumArtwork(albumArt: Bitmap?) {

    if (albumArt != null) {

        androidx.compose.foundation.Image(
            bitmap = androidx.compose.ui.graphics.asImageBitmap(
                albumArt
            ),
            contentDescription = "Album Art",
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(20.dp))
        )

    } else {

        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF243B59)),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                Icons.Default.MusicNote,
                null,
                tint = gold,
                modifier = Modifier.size(65.dp)
            )
        }
    }
}

// PAGE CONTENT
@Composable
fun PageContent(
    page: Int,
    songTitle: String,
    artist: String,
    currentApp: String,
    isPlaying: Boolean,
    albumArt: Bitmap?,
    hasMediaAccess: Boolean,
    gold: Color,
    onBack: () -> Unit,
    onMediaAccess: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {

    val titles = listOf(
        "Now Playing",
        "Universal Player",
        "Music",
        "Cover Flow",
        "Playlists",
        "Settings"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    null,
                    tint = Color.White
                )
            }

            Text(
                titles.getOrElse(page) { "LOYS" },
                color = gold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        when (page) {

            // NOW PLAYING
            0 -> {

                AlbumArtwork(albumArt)

                Spacer(Modifier.height(16.dp))

                Text(
                    songTitle.ifBlank { "Belum ada lagu" },
                    color = Color.White,
                    fontSize = 20.sp
                )

                Text(
                    artist.ifBlank { "Unknown Artist" },
                    color = Color.LightGray
                )

                Text(
                    if (isPlaying) "PLAYING" else "PAUSED",
                    color = gold,
                    modifier = Modifier.padding(12.dp)
                )

                Text(
                    currentApp.ifBlank {
                        "Tidak ada sumber aktif"
                    },
                    color = Color(0xFF75C9FF)
                )

                Row {

                    IconButton(onClick = onPrevious) {
                        Icon(
                            Icons.Default.SkipPrevious,
                            null,
                            tint = Color.White
                        )
                    }

                    IconButton(onClick = onPlayPause) {
                        Icon(
                            if (isPlaying) {
                                Icons.Default.Pause
                            } else {
                                Icons.Default.PlayArrow
                            },
                            null,
                            tint = gold
                        )
                    }

                    IconButton(onClick = onNext) {
                        Icon(
                            Icons.Default.SkipNext,
                            null,
                            tint = Color.White
                        )
                    }
                }
            }

            // UNIVERSAL PLAYER
            1 -> {

                Text(
                    "UNIVERSAL PLAYER",
                    color = gold
                )

                Text(
                    "Sumber aktif: ${
                        currentApp.ifBlank { "Tidak ada" }
                    }",
                    color = Color.White
                )

                Button(onClick = onMediaAccess) {
                    Text(
                        if (hasMediaAccess) {
                            "MEDIA ACCESS AKTIF"
                        } else {
                            "AKTIFKAN MEDIA ACCESS"
                        }
                    )
                }
            }

            // MUSIC
            2 -> {
                LocalMusicLibrary(gold = gold)
            }

            // COVER FLOW
            3 -> {
                AlbumArtwork(albumArt)
                Text("COVER FLOW", color = gold)
            }

            // PLAYLISTS
            4 -> {
                Icon(
                    Icons.Default.QueueMusic,
                    null,
                    tint = gold
                )

                Text(
                    "PLAYLISTS",
                    color = Color.White
                )
            }

            // SETTINGS
            5 -> {

                Icon(
                    Icons.Default.Settings,
                    null,
                    tint = gold
                )

                Text(
                    "LOYS SETTINGS",
                    color = Color.White
                )

                Button(onClick = onMediaAccess) {
                    Text("PENGATURAN MEDIA ACCESS")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(onClick = onBack) {
            Text(
                "KEMBALI KE MENU",
                color = gold
            )
        }
    }
}
