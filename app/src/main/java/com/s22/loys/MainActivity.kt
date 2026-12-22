
package com.s22.loys

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoysPlayer()
        }
    }
}

@Composable
fun LoysPlayer() {
    var selectedMenu by remember { mutableIntStateOf(0) }
    var openedPage by remember { mutableIntStateOf(-1) }

    var songTitle by remember { mutableStateOf("Nothing Playing") }
    var artist by remember { mutableStateOf("Select a music app") }
    var currentApp by remember { mutableStateOf("") }
    var isPlaying by remember { mutableStateOf(false) }
    var hasMediaAccess by remember { mutableStateOf(false) }

    var albumArt by remember {
        mutableStateOf<android.graphics.Bitmap?>(null)
    }

    val context = LocalContext.current

    val menus = listOf(
        "Now Playing",
        "Universal Player",
        "Music",
        "Cover Flow",
        "Playlists",
        "Settings"
    )

    val gold = Color(0xFFFFC857)
    val glass = Color.White.copy(alpha = 0.10f)

    LaunchedEffect(Unit) {
        while (true) {
            songTitle = LoysNotificationListener.songTitle
            artist = LoysNotificationListener.artist
            currentApp = LoysNotificationListener.currentApp
            isPlaying = LoysNotificationListener.isPlaying
            albumArt = LoysNotificationListener.albumArt

            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            )

            hasMediaAccess = enabled?.contains(
                ComponentName(
                    context,
                    LoysNotificationListener::class.java
                ).flattenToString()
            ) == true

            delay(800)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF061426),
                        Color(0xFF102B4A),
                        Color(0xFF030914)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                "LOYS",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "MUSIC EXPERIENCE",
                color = gold,
                fontSize = 11.sp,
                letterSpacing = 3.sp
            )

            if (openedPage == -1) {

                // MAIN MENU
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(18.dp, RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp))
                        .background(glass)
                        .padding(18.dp)
                ) {
                    menus.forEachIndexed { index, menu ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selectedMenu == index)
                                        gold.copy(alpha = 0.16f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    selectedMenu = index
                                }
                                .padding(
                                    horizontal = 14.dp,
                                    vertical = 13.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                menu,
                                color = if (selectedMenu == index)
                                    gold else Color.White,
                                fontSize = 16.sp,
                                fontWeight = if (selectedMenu == index)
                                    FontWeight.Bold
                                else FontWeight.Normal
                            )

                            Spacer(Modifier.weight(1f))

                            if (selectedMenu == index) {
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = gold
                                )
                            }
                        }
                    }
                }

                // NOW PLAYING CARD
                NowPlayingCard(
                    songTitle = songTitle,
                    artist = artist,
                    currentApp = currentApp,
                    isPlaying = isPlaying,
                    albumArt = albumArt,
                    hasMediaAccess = hasMediaAccess,
                    gold = gold,
                    onMediaAccess = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                            )
                        )
                    }
                )

            } else {
                // PAGE CONTENT
                PageContent(
                    page = openedPage,
                    songTitle = songTitle,
                    artist = artist,
                    currentApp = currentApp,
                    isPlaying = isPlaying,
                    albumArt = albumArt,
                    hasMediaAccess = hasMediaAccess,
                    gold = gold,
                    onBack = {
                        openedPage = -1
                    },
                    onMediaAccess = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                            )
                        )
                    }
                )
            }

            // CLICK WHEEL
            Box(
                modifier = Modifier
                    .size(290.dp)
                    .shadow(24.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF526A83),
                                Color(0xFF101E30),
                                Color(0xFF354B63)
                            )
                        )
                    )
                    .pointerInput(Unit) {
                        var previousAngle: Float? = null
                        var accumulated = 0f

                        detectDragGestures(
                            onDragStart = { position ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f

                                previousAngle = (
                                    atan2(
                                        position.y - cy,
                                        position.x - cx
                                    ) * 180f / PI.toFloat()
                                )
                            },
                            onDragEnd = {
                                previousAngle = null
                                accumulated = 0f
                            },
                            onDragCancel = {
                                previousAngle = null
                                accumulated = 0f
                            }
                        ) { change, _ ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f

                            val angle = atan2(
                                change.position.y - cy,
                                change.position.x - cx
                            ) * 180f / PI.toFloat()

                            val oldAngle = previousAngle

                            if (oldAngle != null) {
                                var delta = angle - oldAngle

                                if (delta > 180f) delta -= 360f
                                if (delta < -180f) delta += 360f

                                accumulated += delta

                                if (accumulated >= 30f) {
                                    selectedMenu =
                                        (selectedMenu + 1) % menus.size
                                    accumulated = 0f
                                } else if (accumulated <= -30f) {
                                    selectedMenu =
                                        (selectedMenu - 1 + menus.size) % menus.size
                                    accumulated = 0f
                                }
                            }

                            previousAngle = angle
                            change.consume()
                        }
                    }
                    .padding(13.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(0xFF314B68),
                                    Color(0xFF101D30)
                                )
                            )
                        )
                )

                Text(
                    "MENU",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .clickable {
                            openedPage = -1
                        }
                        .padding(top = 25.dp)
                )

                IconButton(
                    onClick = {
                        LoysNotificationListener.previous()
                    },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(
                    onClick = {
                        LoysNotificationListener.next()
                    },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(
                    onClick = {
                        LoysNotificationListener.playPause()
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Icon(
                        if (isPlaying)
                            Icons.Default.Pause
                        else
                            Icons.Default.PlayArrow,
                        contentDescription = "Play Pause",
                        tint = gold,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .shadow(12.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF263D55),
                                    Color(0xFF071321)
                                )
                            )
                        )
                        .clickable {
                            if (openedPage == -1) {
                                openedPage = selectedMenu
                            } else {
                                openedPage = -1
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "SELECT",
                        color = gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                }
            }

            Text(
                "S22 × ChatGPT",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun NowPlayingCard(
    songTitle: String,
    artist: String,
    currentApp: String,
    isPlaying: Boolean,
    albumArt: android.graphics.Bitmap?,
    hasMediaAccess: Boolean,
    gold: Color,
    onMediaAccess: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF263F5C),
                        Color(0xFF101E30)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Text(
            "NOW PLAYING",
            color = gold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(albumArt)

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    songTitle,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    artist,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (currentApp.isNotBlank()) {
                    Spacer(Modifier.height(5.dp))

                    Text(
                        currentApp.uppercase(),
                        color = Color(0xFF75C9FF),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    if (isPlaying) "● PLAYING" else "● PAUSED",
                    color = if (isPlaying) gold
                    else Color.White.copy(alpha = 0.55f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onMediaAccess,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (hasMediaAccess)
                    Color(0xFF245C49)
                else gold,
                contentColor = if (hasMediaAccess)
                    Color.White
                else Color(0xFF101820)
            )
        ) {
            Text(
                if (hasMediaAccess)
                    "MEDIA ACCESS AKTIF"
                else
                    "AKTIFKAN AKSES MEDIA"
            )
        }
    }
}

@Composable
fun AlbumArtwork(bitmap: android.graphics.Bitmap?) {
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFFFD36A),
                        Color(0xFFB87525)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Album Cover",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                Icons.Default.Album,
                contentDescription = "Album cover",
                tint = Color.White,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}

@Composable
fun PageContent(
    page: Int,
    songTitle: String,
    artist: String,
    currentApp: String,
    isPlaying: Boolean,
    albumArt: android.graphics.Bitmap?,
    hasMediaAccess: Boolean,
    gold: Color,
    onBack: () -> Unit,
    onMediaAccess: () -> Unit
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
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Text(
                titles[page],
                color = gold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(24.dp))

        when (page) {
            0 -> {
                AlbumArtwork(albumArt)

                Spacer(Modifier.height(16.dp))

                Text(
                    songTitle,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    artist,
                    color = Color.White.copy(alpha = 0.65f)
                )

                Text(
                    if (isPlaying) "PLAYING" else "PAUSED",
                    color = gold,
                    modifier = Modifier.padding(12.dp)
                )

                Text(
                    currentApp,
                    color = Color(0xFF75C9FF)
                )
            }

            1 -> {
                Text(
                    "UNIVERSAL PLAYER",
                    color = gold,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Kontrol sesi media yang tersedia di perangkat Android.",
                    color = Color.White,
                    fontSize = 14.sp
                )

                Text(
                    "Sumber aktif: ${currentApp.ifBlank { "Tidak ada" }}",
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(12.dp)
                )

                Button(onClick = onMediaAccess) {
                    Text(
                        if (hasMediaAccess)
                            "MEDIA ACCESS AKTIF"
                        else
                            "AKTIFKAN MEDIA ACCESS"
                    )
                }
            }

            2 -> {
                Icon(
                    Icons.Default.LibraryMusic,
                    contentDescription = null,
                    tint = gold,
                    modifier = Modifier.size(55.dp)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "MUSIC LIBRARY",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Perpustakaan musik lokal akan dikembangkan pada tahap berikutnya.",
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            3 -> {
                AlbumArtwork(albumArt)

                Spacer(Modifier.height(12.dp))

                Text(
                    "COVER FLOW",
                    color = gold,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Tampilan koleksi cover album akan dikembangkan berikutnya.",
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            4 -> {
                Icon(
                    Icons.Default.QueueMusic,
                    contentDescription = null,
                    tint = gold,
                    modifier = Modifier.size(55.dp)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "PLAYLISTS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Fitur playlist akan dikembangkan berikutnya.",
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            5 -> {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = null,
                    tint = gold,
                    modifier = Modifier.size(55.dp)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "LOYS SETTINGS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Button(onClick = onMediaAccess) {
                    Text("PENGATURAN MEDIA ACCESS")
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedButton(onClick = onBack) {
            Text(
                "KEMBALI KE MENU",
                color = gold
            )
        }
    }
}
