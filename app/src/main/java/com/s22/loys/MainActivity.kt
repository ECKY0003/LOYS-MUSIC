
package com.s22.loys

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

private val gold = Color(0xFFFFC857)

class MainActivity : ComponentActivity() {

    private var spotifyCallbackUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        spotifyCallbackUri = intent?.data

        setContent {
            LoysApp(
                spotifyCallbackUri = spotifyCallbackUri,
                onSpotifyCallbackHandled = {
                    spotifyCallbackUri = null
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        spotifyCallbackUri = intent.data
    }
}

@Composable
fun LoysApp(
    spotifyCallbackUri: Uri?,
    onSpotifyCallbackHandled: () -> Unit
) {

    var page by remember { mutableIntStateOf(-1) }
    var selected by remember { mutableIntStateOf(0) }
    var refresh by remember { mutableIntStateOf(0) }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Spotify login callback
    LaunchedEffect(spotifyCallbackUri) {

        val uri = spotifyCallbackUri ?: return@LaunchedEffect

        val result = SpotifyAuth.handleCallback(context, uri)

        if (result == null) {
            Toast.makeText(
                context,
                "Spotify berhasil terhubung!",
                Toast.LENGTH_LONG
            ).show()
        } else {
            Toast.makeText(
                context,
                result,
                Toast.LENGTH_LONG
            ).show()
        }

        refresh++
        onSpotifyCallbackHandled()
    }

    val menuItems = listOf(
        "Now Playing",
        "Universal Player",
        "Music",
        "Cover Flow",
        "Playlists",
        "Settings"
    )

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            refresh++
        }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            val permission = Manifest.permission.POST_NOTIFICATIONS

            if (
                context.checkSelfPermission(permission) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }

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

        val filter = android.content.IntentFilter().apply {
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

        ClickWheel(
            selected = selected,
            isPlaying = isPlaying,
            onMenu = { page = -1 },
            onPrevious = previousAction,
            onNext = nextAction,
            onPlayPause = playPauseAction,
            onSelect = { page = selected },
            onRotate = { direction ->
                selected =
                    (selected + direction + menuItems.size) %
                    menuItems.size
            }
        )
    }
}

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

                        if (delta > pi) delta -= 2f * pi
                        if (delta < -pi) delta += 2f * pi

                        accumulatedRotation += delta

                        if (accumulatedRotation >= 0.35f) {
                            currentOnRotate(1)
                            accumulatedRotation = 0f
                        } else if (accumulatedRotation <= -0.35f) {
                            currentOnRotate(-1)
                            accumulatedRotation = 0f
                        }
                    }

                    change.consume()
                }
            },
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .size(105.dp)
                .clip(CircleShape)
                .background(Color(0xFF0A1930))
                .clickable { onSelect() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                "LOYS",
                color = gold,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }

        Text(
            "MENU",
            color = gold,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clickable { onMenu() }
                .padding(18.dp)
        )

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

@Composable
fun AlbumArtwork(
    albumArt: Bitmap?,
    modifier: Modifier = Modifier
) {

    if (albumArt != null) {

        Image(
            bitmap = albumArt.asImageBitmap(),
            contentDescription = "Album Art",
            modifier = modifier
                .clip(RoundedCornerShape(20.dp))
        )

    } else {

        Box(
            modifier = modifier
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

@Composable
fun CoverFlowScreen(
    gold: Color,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val albums = LocalMusicController.albums

    var selectedIndex by remember {
        mutableIntStateOf(0)
    }

    val selectedAlbum = albums.getOrNull(selectedIndex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "COVER FLOW",
            color = gold,
            fontSize = 21.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "${albums.size} album tersedia",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp
        )

        Spacer(Modifier.height(22.dp))

        if (albums.isEmpty()) {

            Icon(
                Icons.Default.Album,
                null,
                tint = gold,
                modifier = Modifier.size(90.dp)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "Belum ada album",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Tambahkan musik ke perangkat dan izinkan akses musik.",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

        } else {

            val safeIndex = selectedIndex.coerceIn(
                0,
                albums.lastIndex
            )

            LaunchedEffect(albums.size) {
                selectedIndex = selectedIndex.coerceIn(
                    0,
                    (albums.size - 1).coerceAtLeast(0)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                albums.forEachIndexed { index, album ->

                    val isSelected = index == safeIndex

                    val artwork = rememberAlbumArtwork(
                        album.artworkUri
                    )

                    Column(
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .width(if (isSelected) 190.dp else 135.dp)
                            .clickable {
                                selectedIndex = index
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        AlbumArtwork(
                            albumArt = artwork,
                            modifier = Modifier
                                .size(
                                    if (isSelected) 190.dp else 135.dp
                                )
                                .shadow(
                                    if (isSelected) 18.dp else 5.dp,
                                    RoundedCornerShape(18.dp)
                                )
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            album.title,
                            color = if (isSelected) gold else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isSelected) 14.sp else 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            album.artist,
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            selectedAlbum?.let { album ->

                Text(
                    album.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    album.artist,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 13.sp
                )

                Text(
                    "${album.trackCount} lagu",
                    color = gold,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = {
                            selectedIndex =
                                (safeIndex - 1 + albums.size) % albums.size
                        }
                    ) {
                        Icon(
                            Icons.Default.SkipPrevious,
                            "Album sebelumnya",
                            tint = Color.White
                        )
                    }

                    Button(
                        onClick = {
                            LocalMusicController.playAlbum(
                                album,
                                context
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gold,
                            contentColor = Color(0xFF101820)
                        )
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            null
                        )

                        Spacer(Modifier.width(6.dp))

                        Text("PUTAR ALBUM")
                    }

                    IconButton(
                        onClick = {
                            selectedIndex =
                                (safeIndex + 1) % albums.size
                        }
                    ) {
                        Icon(
                            Icons.Default.SkipNext,
                            "Album berikutnya",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = onBack) {
            Text("KEMBALI", color = gold)
        }
    }
}

@Composable
fun rememberAlbumArtwork(uri: Uri): Bitmap? {

    val context = LocalContext.current

    var bitmap by remember(uri) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(uri) {

        bitmap = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    return bitmap
}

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
            .weight(1f)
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

            0 -> {

                AlbumArtwork(
                    albumArt,
                    Modifier.size(180.dp)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    songTitle.ifBlank { "Belum ada lagu" },
                    color = Color.White,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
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

            2 -> {
                LocalMusicLibrary(gold = gold)
            }

            3 -> {
                CoverFlowScreen(
                    gold = gold,
                    onBack = onBack
                )
            }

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
