
package com.s22.loys

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class SpotifyPlaylist(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val trackCount: Int,
    val spotifyUrl: String
)

object SpotifyPlaylistApi {

    suspend fun getPlaylists(
        context: Context
    ): List<SpotifyPlaylist> = withContext(Dispatchers.IO) {

        val token = SpotifyAuth.getAccessToken(context)
            ?: throw Exception(
                "Silakan hubungkan Spotify terlebih dahulu."
            )

        val connection = URL(
            "${SpotifyConfig.API_BASE_URL}/me/playlists?limit=50"
        ).openConnection() as HttpURLConnection

        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000

        connection.setRequestProperty(
            "Authorization",
            "Bearer $token"
        )

        try {

            val responseCode = connection.responseCode

            val response = (
                if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }
            )?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            if (responseCode == 401) {
                throw Exception(
                    "Sesi Spotify kedaluwarsa. Hubungkan ulang akun."
                )
            }

            if (responseCode !in 200..299) {
                throw Exception(
                    "Spotify API error: $response"
                )
            }

            val json = JSONObject(response)
            val items = json.getJSONArray("items")

            buildList {

                for (i in 0 until items.length()) {

                    val item = items.getJSONObject(i)

                    val images = item.optJSONArray("images")

                    val imageUrl = if (
                        images != null && images.length() > 0
                    ) {
                        images.getJSONObject(0)
                            .optString("url")
                            .takeIf { it.isNotBlank() }
                    } else {
                        null
                    }

                    val tracks = item.optJSONObject("tracks")
                    val trackCount = tracks?.optInt("total", 0) ?: 0

                    val externalUrls =
                        item.optJSONObject("external_urls")

                    add(
                        SpotifyPlaylist(
                            id = item.optString("id"),
                            name = item.optString("name"),
                            imageUrl = imageUrl,
                            trackCount = trackCount,
                            spotifyUrl = externalUrls?.optString(
                                "spotify",
                                ""
                            ) ?: ""
                        )
                    )
                }
            }

        } finally {
            connection.disconnect()
        }
    }
}

@Composable
fun SpotifyPlaylistsScreen(
    gold: Color
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var connected by remember {
        mutableStateOf(
            SpotifyAuth.isConnected(context)
        )
    }

    var playlists by remember {
        mutableStateOf<List<SpotifyPlaylist>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    fun loadPlaylists() {

        if (loading) return

        scope.launch {

            loading = true
            error = null

            try {
                playlists =
                    SpotifyPlaylistApi.getPlaylists(context)

            } catch (e: Exception) {

                error = e.message
                    ?: "Gagal mengambil playlist."

            } finally {
                loading = false
            }
        }
    }

    // Periksa kembali koneksi saat kembali dari Spotify
    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_RESUME) {

                connected = SpotifyAuth.isConnected(context)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Otomatis memuat playlist setelah terhubung
    LaunchedEffect(connected) {

        if (connected && playlists.isEmpty()) {
            loadPlaylists()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    "SPOTIFY PLAYLISTS",
                    color = gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (connected) {
                        "${playlists.size} playlist dimuat"
                    } else {
                        "Akun Spotify belum terhubung"
                    },
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }

            if (connected) {

                IconButton(
                    onClick = { loadPlaylists() },
                    enabled = !loading
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        "Refresh",
                        tint = gold
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (!connected) {

            Icon(
                Icons.Default.MusicNote,
                contentDescription = null,
                tint = Color(0xFF1DB954),
                modifier = Modifier.size(75.dp)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "Hubungkan akun Spotify",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Playlist Spotify kamu akan ditampilkan di LOYS.",
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    SpotifyAuth.startLogin(context)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1DB954),
                    contentColor = Color.Black
                )
            ) {

                Icon(
                    Icons.Default.MusicNote,
                    null
                )

                Spacer(Modifier.width(8.dp))

                Text("CONNECT SPOTIFY")
            }

        } else {

            if (loading) {

                CircularProgressIndicator(
                    color = gold
                )

                Spacer(Modifier.height(12.dp))
            }

            error?.let {

                Text(
                    it,
                    color = Color(0xFFFF7777),
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = { loadPlaylists() },
                    enabled = !loading
                ) {
                    Text("COBA LAGI")
                }
            }

            if (
                !loading &&
                playlists.isEmpty() &&
                error == null
            ) {

                Text(
                    "Belum ada playlist ditemukan.",
                    color = Color.White
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(
                    items = playlists,
                    key = { it.id }
                ) { playlist ->

                    SpotifyPlaylistCard(
                        playlist = playlist,
                        gold = gold,
                        onClick = {
                            openSpotifyPlaylist(
                                context,
                                playlist.spotifyUrl
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            TextButton(
                onClick = {
                    SpotifyAuth.disconnect(context)
                    connected = false
                    playlists = emptyList()
                    error = null
                }
            ) {

                Text(
                    "PUTUSKAN SPOTIFY",
                    color = Color(0xFFFF8888)
                )
            }
        }
    }
}

@Composable
fun SpotifyPlaylistCard(
    playlist: SpotifyPlaylist,
    gold: Color,
    onClick: () -> Unit
) {

    val bitmap = rememberSpotifyImage(
        playlist.imageUrl
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (bitmap != null) {

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = playlist.name,
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

        } else {

            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF243B59)),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    Icons.Default.MusicNote,
                    null,
                    tint = gold
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                playlist.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                "${playlist.trackCount} lagu",
                color = Color.LightGray,
                fontSize = 11.sp
            )

            Text(
                "Buka di Spotify",
                color = gold,
                fontSize = 10.sp
            )
        }

        Icon(
            Icons.Default.MusicNote,
            null,
            tint = Color(0xFF1DB954),
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
fun rememberSpotifyImage(
    imageUrl: String?
): Bitmap? {

    var bitmap by remember(imageUrl) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(imageUrl) {

        bitmap = withContext(Dispatchers.IO) {

            if (imageUrl.isNullOrBlank()) {
                null
            } else {
                try {
                    URL(imageUrl).openStream().use {
                        BitmapFactory.decodeStream(it)
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    return bitmap
}

private fun openSpotifyPlaylist(
    context: Context,
    spotifyUrl: String
) {

    if (spotifyUrl.isBlank()) return

    try {

        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse(spotifyUrl)
            )
        )

    } catch (_: Exception) {
        // Tidak ada aplikasi yang dapat membuka tautan.
    }
}
