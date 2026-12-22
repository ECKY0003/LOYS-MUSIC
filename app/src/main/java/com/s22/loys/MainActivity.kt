
package com.s22.loys

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Yellow = Color(0xFFFFC928)
private val Black = Color(0xFF171717)
private val White = Color(0xFFFFFFFF)
private val Gray = Color(0xFFE9E9E9)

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

    val menus = listOf(
        "Now Playing",
        "Music",
        "Cover Flow",
        "Playlists",
        "Settings"
    )

    var selected by remember { mutableIntStateOf(0) }
    var page by remember { mutableStateOf("LOYS") }
    var playing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F1E8))
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "𝙻𝙾𝚈𝚂",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Black
        )

        Text(
            "MUSIC PLAYER",
            fontSize = 10.sp,
            letterSpacing = 4.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(22.dp))

        // CLASSIC SCREEN

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(15.dp))
                .background(White)
                .padding(18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    page,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Black,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    "●",
                    color = Yellow,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(15.dp))

            if (page == "LOYS") {

                menus.forEachIndexed { index, item ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                if (selected == index) Yellow
                                else White
                            )
                            .clickable {
                                selected = index
                                page = item
                            }
                            .padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            item,
                            modifier = Modifier.weight(1f),
                            fontSize = 17.sp,
                            fontWeight = if (selected == index)
                                FontWeight.Bold
                            else FontWeight.Normal,
                            color = Black
                        )

                        Text(
                            "›",
                            fontSize = 24.sp,
                            color = Black
                        )
                    }
                }

            } else {

                when (page) {

                    "Now Playing" -> {
                        Spacer(Modifier.height(35.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Yellow),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("♫", fontSize = 75.sp, color = White)
                            }
                        }

                        Text(
                            "Nothing Playing",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )

                        Text(
                            "Select a song to start listening",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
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
                                color = Black
                            )
                        }
                    }

                    "Cover Flow" -> {
                        Text(
                            "ALBUM COLLECTION",
                            color = Black,
                            fontSize = 17.sp
                        )
                    }

                    "Playlists" -> {
                        Text(
                            "Your Playlists",
                            color = Black,
                            fontSize = 18.sp
                        )
                    }

                    "Settings" -> {
                        Text(
                            "Theme Studio",
                            color = Black,
                            fontSize = 18.sp
                        )
                        Text(
                            "Classic Yellow",
                            color = Color.Gray
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "‹  BACK",
                    modifier = Modifier
                        .clickable { page = "LOYS" }
                        .padding(8.dp),
                    color = Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        // CLICK WHEEL

        Box(
            modifier = Modifier
                .size(265.dp)
                .clip(CircleShape)
                .background(Gray)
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
                color = Black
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
                color = Black,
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
                color = Black,
                fontSize = 18.sp
            )

            Text(
                if (playing) "Ⅱ" else "▶",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .clickable { playing = !playing }
                    .padding(bottom = 20.dp),
                fontSize = 19.sp,
                color = Black
            )

            Box(
                modifier = Modifier
                    .size(95.dp)
                    .clip(CircleShape)
                    .background(White)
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
            color = Color.Gray
        )
    }
}
