
package com.s22.loys
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.provider.Settings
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.DisposableEffect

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
    var isPlaying by remember { mutableStateOf(false) }

    val menus = listOf(
        "Now Playing",
        "Universal Player",
        "Music",
        "Cover Flow",
        "Playlists",
        "Settings"
    )

    val background = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF07182E),
            Color(0xFF102D50),
            Color(0xFF050B16)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "LOYS",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )

            Text(
                text = "S22 × ChatGPT",
                color = Color(0xFFFFC857),
                fontSize = 12.sp
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .padding(18.dp)
            ) {
                menus.forEachIndexed { index, menu ->
                    Text(
                        text = menu,
                        color = if (selectedMenu == index)
                            Color(0xFFFFC857)
                        else Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedMenu = index
                            }
                            .padding(vertical = 13.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(270.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF182B43))
                    .padding(15.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0xFF263C56)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "MENU",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                selectedMenu = 0
                            }.padding(12.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(35.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                selectedMenu =
                                    (selectedMenu + menus.size - 1) % menus.size
                            }) {
                                Icon(
                                    Icons.Default.SkipPrevious,
                                    contentDescription = "Previous",
                                    tint = Color.White
                                )
                            }

                            IconButton(onClick = {
                                isPlaying = !isPlaying
                            }) {
                                Icon(
                                    if (isPlaying) Icons.Default.Pause
                                    else Icons.Default.PlayArrow,
                                    contentDescription = "Play Pause",
                                    tint = Color(0xFFFFC857),
                                    modifier = Modifier.size(38.dp)
                                )
                            }

                            IconButton(onClick = {
                                selectedMenu =
                                    (selectedMenu + 1) % menus.size
                            }) {
                                Icon(
                                    Icons.Default.SkipNext,
                                    contentDescription = "Next",
                                    tint = Color.White
                                )
                            }
                        }

                        Text(
                            "SELECT",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                selectedMenu = (selectedMenu + 1) % menus.size
                            }.padding(12.dp)
                        )
                    }
                }
            }
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0B1728))
                )
            }

            Text(
                text = "LOYS MUSIC PLAYER",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 12.sp
            )
        }
    }
}
