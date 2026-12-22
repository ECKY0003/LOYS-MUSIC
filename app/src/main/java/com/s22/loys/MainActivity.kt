
package com.s22.loys

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var page by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }

    val menuItems = listOf(
        "Now Playing",
        "Universal Player",
        "Music",
        "Cover Flow",
        "Playlists",
        "Settings"
    )

    val background = Color(0xFF07152B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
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

        Spacer(Modifier.height(25.dp))

        if (page == -1) {
            menuItems.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected == index)
                                gold.copy(alpha = 0.22f)
                            else Color.White.copy(alpha = 0.06f)
                        )
                        .clickable {
                            page = index
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item,
                        color = if (selected == index) gold else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            PageContent(
                page = page,
                songTitle = LoysNotificationListener.songTitle,
                artist = LoysNotificationListener.artist,
                currentApp = LoysNotificationListener.currentApp,
                isPlaying = LoysNotificationListener.isPlaying,
                albumArt = LoysNotificationListener.albumArt,
                hasMediaAccess = true,
                gold = gold,
                onBack = { page = -1 },
                onMediaAccess = {
                    page = 1
                },
                onPlayPause = {
                    LoysNotificationListener.playPause()
                },
                onNext = {
                    LoysNotificationListener.next()
                },
                onPrevious = {
                    LoysNotificationListener.previous()
                }
            )
        }

        Spacer(Modifier.weight(1f))

        ClickWheel(
            selected = selected,
            onMenu = {
                page = -1
            },
            onPrevious = {
                LoysNotificationListener.previous()
            },
            onNext = {
                LoysNotificationListener.next()
            },
            onPlayPause = {
                LoysNotificationListener.playPause()
            },
            onSelect = {
                page = selected
            },
            onRotate = { direction ->
                selected = (selected + direction + menuItems.size) % menuItems.size
            }
        )
    }
}

@Composable
fun ClickWheel(
    selected: Int,
    onMenu: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPlayPause: () -> Unit,
    onSelect: () -> Unit,
    onRotate: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .size(280.dp)
            .shadow(20.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xFF192D49)),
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
            contentDescription = "Previous",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clickable { onPrevious() }
                .padding(18.dp)
                .size(28.dp)
        )

        Icon(
            Icons.Default.SkipNext,
            contentDescription = "Next",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable { onNext() }
                .padding(18.dp)
                .size(28.dp)
        )

        Icon(
            Icons.Default.PlayArrow,
            contentDescription = "Play Pause",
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
fun AlbumArtwork(albumArt: Bitmap?) {
    if (albumArt != null) {
        androidx.compose.foundation.Image(
            bitmap = androidx.compose.ui.graphics.asImageBitmap(albumArt),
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
                contentDescription = null,
                tint = gold,
                modifier = Modifier.size(65.dp)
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
            .weight(1f, fill = false)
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

        Spacer(Modifier.height(20.dp))

        when (page) {
            0 -> {
                AlbumArtwork(albumArt)

                Spacer(Modifier.height(16.dp))

                Text(songTitle, color = Color.White, fontSize = 20.sp)
                Text(artist, color = Color.LightGray)

                Text(
                    if (isPlaying) "PLAYING" else "PAUSED",
                    color = gold,
                    modifier = Modifier.padding(12.dp)
                )

                Text(currentApp, color = Color(0xFF75C9FF))

                Row {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.Default.SkipPrevious, null, tint = Color.White)
                    }

                    IconButton(onClick = onPlayPause) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            null,
                            tint = gold
                        )
                    }

                    IconButton(onClick = onNext) {
                        Icon(Icons.Default.SkipNext, null, tint = Color.White)
                    }
                }
            }

            1 -> {
                Text("UNIVERSAL PLAYER", color = gold)
                Text("Sumber aktif: ${currentApp.ifBlank { "Tidak ada" }}", color = Color.White)

                Button(onClick = onMediaAccess) {
                    Text(
                        if (hasMediaAccess) "MEDIA ACCESS AKTIF"
                        else "AKTIFKAN MEDIA ACCESS"
                    )
                }
            }

            2 -> LocalMusicLibrary(gold = gold)

            3 -> {
                AlbumArtwork(albumArt)
                Text("COVER FLOW", color = gold)
            }

            4 -> {
                Icon(Icons.Default.QueueMusic, null, tint = gold)
                Text("PLAYLISTS", color = Color.White)
            }

            5 -> {
                Icon(Icons.Default.Settings, null, tint = gold)
                Text("LOYS SETTINGS", color = Color.White)
                Button(onClick = onMediaAccess) {
                    Text("PENGATURAN MEDIA ACCESS")
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        OutlinedButton(onClick = onBack) {
            Text("KEMBALI KE MENU", color = gold)
        }
    }
}
