Kotlin

package com.s22.loys

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Yellow = Color(0xFFFFC928)
private val White = Color.White
private val GlassBorder = Color.White.copy(alpha = 0.35f)

class MainActivity : ComponentActivity() {

    private var resumeCounter by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoysPlayer(resumeCounter)
        }
    }

    override fun onResume() {
        super.onResume()
        resumeCounter++
    }
}

@Composable
fun GlassBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    Color(0xFF101827),
                    Color(0xFF263B59),
                    Color(0xFF101522)
                )
            )
        )
    ) {
        Box(
            Modifier
                .offset(x = (-50).dp, y = 100.dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(Color(0xFF547BBD).copy(alpha = 0.20f))
        )

        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = (-100).dp)
                .size(250.dp)
                .clip(CircleShape)
                .background(Yellow.copy(alpha = 0.10f))
        )
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(25.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        White.copy(alpha = 0.23f),
                        White.copy(alpha = 0.07f),
                        White.copy(alpha = 0.13f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        White.copy(alpha = 0.65f),
                        White.copy(alpha = 0.10f),
                        White.copy(alpha = 0.35f)
                    )
                ),
                RoundedCornerShape(25.dp)
            )
            .padding(18.dp),
        content = content
    )
}

@Composable
fun LoysPlayer(resumeCounter: Int = 0) {

    val context = LocalContext.current

    val menus = listOf(
        "Now Playing",
        "Universal Player",
        "Music",
        "Cover Flow",
        "Playlists",
        "Settings"
    )

    var selected by remember { mutableIntStateOf(0) }
    var page by remember { mutableStateOf("LOYS") }

    var songTitle by remember {
        mutableStateOf(LoysNotificationListener.songTitle)
    }

    var artist by remember {
        mutableStateOf(LoysNotificationListener.artist)
    }

    var playing by remember {
        mutableStateOf(LoysNotificationListener.isPlaying)
    }

    val component = ComponentName(
        context,
        LoysNotificationListener::class.java
    )

    val enabledListeners = Settings.Secure.getString(
        context.contentResolver,
        "enabled_notification_listeners"
    ) ?: ""

    val hasAccess = enabledListeners.contains(
        component.flattenToString()
    )

    LaunchedEffect(resumeCounter) {
        songTitle = LoysNotificationListener.songTitle
        artist = LoysNotificationListener.artist
        playing = LoysNotificationListener.isPlaying
    }

    DisposableEffect(context) {

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(
                context: Context?,
                intent: Intent?
            ) {
                songTitle = LoysNotificationListener.songTitle
                artist = LoysNotificationListener.artist
                playing = LoysNotificationListener.isPlaying
            }
        }

        val filter = IntentFilter(
            LoysNotificationListener.ACTION_UPDATE
        )

        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(
                receiver,
                filter,
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            context.registerReceiver(receiver, filter)
        }

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        GlassBackground(Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(12.dp))

            Text(
                "𝙻𝙾𝚈𝚂",
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                color = White
            )

            Text(
                "MUSIC PLAYER",
                fontSize = 10.sp,
                letterSpacing = 5.sp,
                color = White.copy(alpha = 0.65f)
            )

            Spacer(Modifier.height(25.dp))

            GlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        page,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        "●",
                        color = Yellow,
                        fontSize = 15.sp
                    )
                }

                Spacer(Modifier.height(18.dp))

                if (page == "LOYS") {

                    menus.forEachIndexed { index, item ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected == index)
                                        Yellow.copy(alpha = 0.25f)
                                    else White.copy(alpha = 0.06f)
                                )
                                .border(
                                    1.dp,
                                    if (selected == index)
                                        Yellow.copy(alpha = 0.55f)
                                    else GlassBorder.copy(alpha = 0.12f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    selected = index
                                    page = item
                                }
                                .padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                item,
                                modifier = Modifier.weight(1f),
                                fontSize = 17.sp,
                                fontWeight = if (selected == index)
                                    FontWeight.Bold
                                else FontWeight.Normal,
                                color = White
                            )

                            Text(
                                "›",
                                fontSize = 24.sp,
                                color = Yellow
                            )
                        }
                    }

                } else {

                    when (page) {

                        "Now Playing", "Universal Player" -> {

                            Spacer(Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(125.dp)
                                        .clip(RoundedCornerShape(25.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Yellow.copy(alpha = 0.8f),
                                                    Color(0xFFDB8D24).copy(alpha = 0.5f)
                                                )
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            White.copy(alpha = 0.5f),
                                            RoundedCornerShape(25.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "♫",
                                        fontSize = 70.sp,
                                        color = White
                                    )
                                }
                            }

                            Text(
                                songTitle,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = White
                            )

                            Text(
                                artist,
                                fontSize = 13.sp,
                                color = White.copy(alpha = 0.65f)
                            )

                            Spacer(Modifier.height(18.dp))

                            Text(
                                if (playing) "NOW PLAYING" else "NOT PLAYING",
                                fontSize = 10.sp,
                                letterSpacing = 3.sp,
                                color = Yellow
                            )

                            Spacer(Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    "◀◀",
                                    modifier = Modifier.clickable {
                                        LoysNotificationListener.previous()
                                    },
                                    fontSize = 25.sp,
                                    color = White
                                )

                                Text(
                                    if (playing) "Ⅱ" else "▶",
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Yellow.copy(alpha = 0.25f))
                                        .clickable {
                                            LoysNotificationListener.playPause()
                                        }
                                        .padding(15.dp),
                                    fontSize = 28.sp,
                                    color = Yellow
                                )

                                Text(
                                    "▶▶",
                                    modifier = Modifier.clickable {
                                        LoysNotificationListener.next()
                                    },
                                    fontSize = 25.sp,
                                    color = White
                                )
                            }

                            Spacer(Modifier.height(20.dp))

                            if (!hasAccess) {
                                Text(
                                    "CONNECT MEDIA ACCESS",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Yellow)
                                        .clickable {
                                            context.startActivity(
                                                Intent(
                                                    Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                                                )
                                            )
                                        }
                                        .padding(13.dp),
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            } else {
                                Text(
                                    "MEDIA ACCESS CONNECTED",
                                    color = Yellow,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        "Music" -> {
                            listOf(
                                "All Songs",
                                "Artists",
                                "Albums",
                                "Genres"
                            ).forEach {
                                Text(
                                    it,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp),
                                    fontSize = 18.sp,
                                    color = White
                                )
                            }
                        }

                        "Cover Flow" -> {
                            Text(
                                "ALBUM COLLECTION",
                                color = White,
                                fontSize = 17.sp
                            )
                        }

                        "Playlists" -> {
                            Text(
                                "Your Playlists",
                                color = White,
                                fontSize = 18.sp
                            )
                        }

                        "Settings" -> {
                            Text(
                                "Theme Studio",
                                color = White,
                                fontSize = 18.sp
                            )
                            Text(
                                "Liquid Glass",
                                color = Yellow
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Text(
                        "‹  BACK",
                        modifier = Modifier
                            .clickable { page = "LOYS" }
                            .padding(8.dp),
                        color = Yellow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(25.dp))

            Box(
                modifier = Modifier
                    .size(265.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                White.copy(alpha = 0.27f),
                                White.copy(alpha = 0.07f),
                                White.copy(alpha = 0.18f)
                            )
                        )
                    )
                    .border(
                        2.dp,
                        Brush.linearGradient(
                            listOf(
                                White.copy(alpha = 0.7f),
                                White.copy(alpha = 0.12f),
                                White.copy(alpha = 0.5f)
                            )
                        ),
                        CircleShape
                    )
                    .pointerInput(Unit) {

                        var movement = 0f

                        detectDragGestures { change, drag ->

                            change.consume()
                            movement += drag.y + drag.x

                            if (movement > 30f) {
                                selected = (selected + 1) % menus.size
                                movement = 0f
                            }

                            if (movement < -30f) {
                                selected =
                                    (selected - 1 + menus.size) % menus.size
                                movement = 0f
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {

                Text(
                    "MENU",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .clickable { page = "LOYS" }
                        .padding(top = 22.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )

                Text(
                    "◀◀",
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clickable {
                            selected =
                                (selected - 1 + menus.size) % menus.size
                        }
                        .padding(start = 17.dp),
                    color = White,
                    fontSize = 18.sp
                )

                Text(
                    "▶▶",
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clickable {
                            selected = (selected + 1) % menus.size
                        }
                        .padding(end = 17.dp),
                    color = White,
                    fontSize = 18.sp
                )

                Text(
                    if (playing) "Ⅱ" else "▶",
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clickable {
                            LoysNotificationListener.playPause()
                        }
                        .padding(bottom = 20.dp),
                    fontSize = 19.sp,
                    color = White
                )

                Box(
                    modifier = Modifier
                        .size(95.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    White.copy(alpha = 0.65f),
                                    White.copy(alpha = 0.20f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            White.copy(alpha = 0.65f),
                            CircleShape
                        )
                        .clickable {
                            page = menus[selected]
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "LOYS",
                        color = Yellow,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "S22 × ChatGPT",
                fontSize = 11.sp,
                color = White.copy(alpha = 0.6f)
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}
