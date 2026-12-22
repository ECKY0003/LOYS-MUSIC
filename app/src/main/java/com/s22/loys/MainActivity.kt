
package com.s22.loys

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

    val gold = Color(0xFFFFC857)
    val glass = Color.White.copy(alpha = 0.10f)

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
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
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
                            .clickable { selectedMenu = index }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            menu,
                            color = if (selectedMenu == index)
                                gold else Color.White,
                            fontSize = 16.sp,
                            fontWeight = if (selectedMenu == index)
                                FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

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
                        .clickable { selectedMenu = 0 }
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
                        isPlaying = !isPlaying
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause
                        else Icons.Default.PlayArrow,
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
                            selectedMenu =
                                (selectedMenu + 1) % menus.size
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
