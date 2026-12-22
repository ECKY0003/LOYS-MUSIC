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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import kotlin.math.abs

private val Ink = Color(0xFF202020)
private val Paper = Color(0xFFF6F3E9)
private val Yellow = Color(0xFFFFC928)
private val SoftGray = Color(0xFFE6E2D8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Paper) {
                    LoysApp()
                }
            }
        }
    }
}

@Composable
private fun LoysApp() {
    val menus = listOf("Now Playing", "Music", "Cover Flow", "Playlists", "Settings")
    var selected by remember { mutableIntStateOf(0) }
    var page by remember { mutableStateOf("LOYS") }
    var isPlaying by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("LOYS", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Yellow)
        Text("MUSIC PLAYER", fontSize = 10.sp, letterSpacing = 3.sp, color = Ink.copy(alpha = .55f))
        Spacer(Modifier.height(24.dp))

        // Classic device screen
        Column(
            modifier = Modifier.fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFFFFFFFF))
                .padding(18.dp)
        ) {
            Text(page, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(14.dp))
            if (page == "LOYS") {
                menus.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected == index) Yellow else Color.Transparent)
                            .clickable { selected = index; page = item }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item, modifier = Modifier.weight(1f), fontSize = 16.sp,
                            fontWeight = if (selected == index) FontWeight.Bold else FontWeight.Medium,
                            color = Ink)
                        Text("›", fontSize = 24.sp, color = Ink)
                    }
                }
            } else {
                when (page) {
                    "Now Playing" -> {
                        Spacer(Modifier.height(22.dp))
                        Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(132.dp).clip(RoundedCornerShape(24.dp)).background(Yellow),
                                contentAlignment = Alignment.Center) {
                                Text("♫", fontSize = 64.sp, color = Color.White)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Nothing playing", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("Choose a song from Music", fontSize = 13.sp, color = Ink.copy(alpha = .55f))
                    }
                    "Music" -> listOf("All Songs", "Artists", "Albums", "Genres").forEach {
                        Text(it, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), color = Ink, fontSize = 17.sp)
                    }
                    "Cover Flow" -> Text("Album artwork will appear here.", color = Ink, fontSize = 15.sp)
                    "Playlists" -> Text("Your playlists will appear here.", color = Ink, fontSize = 15.sp)
                    "Settings" -> Text("Theme Studio\nClassic Yellow • Liquid Glass • Midnight", color = Ink, fontSize = 15.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("‹ Back", modifier = Modifier.clickable { page = "LOYS" }.padding(8.dp), color = Ink, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(22.dp))
        // Click-wheel prototype: drag around the wheel or tap its controls.
        Box(
            modifier = Modifier.size(250.dp).clip(CircleShape).background(SoftGray)
                .pointerInput(page, selected) {
                    var total = 0f
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        total += dragAmount.y + dragAmount.x
                        if (abs(total) > 24f) {
                            selected = (selected + (if (total > 0) 1 else -1) + menus.size) % menus.size
                            total = 0f
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("MENU", modifier = Modifier.align(Alignment.TopCenter).clickable {
                page = "LOYS"
            }.padding(top = 22.dp), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("❮❮", modifier = Modifier.align(Alignment.CenterStart).clickable {
                selected = (selected - 1 + menus.size) % menus.size
            }.padding(start = 18.dp), color = Ink, fontSize = 18.sp)
            Text("❯❯", modifier = Modifier.align(Alignment.CenterEnd).clickable {
                selected = (selected + 1) % menus.size
            }.padding(end = 18.dp), color = Ink, fontSize = 18.sp)
            Text(if (isPlaying) "Ⅱ" else "▶", modifier = Modifier.align(Alignment.BottomCenter)
                .clickable { isPlaying = !isPlaying }.padding(bottom = 20.dp), color = Ink, fontSize = 18.sp)
            Box(
                modifier = Modifier.size(94.dp).clip(CircleShape).background(Color.White)
                    .clickable {
                        page = menus[selected]
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("LOYS", color = Yellow, fontSize = 19.sp, fontWeight = FontWeight.Black)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("S22  ×  ChatGPT", color = Ink.copy(alpha = .45f), fontSize = 11.sp)
    }
}
