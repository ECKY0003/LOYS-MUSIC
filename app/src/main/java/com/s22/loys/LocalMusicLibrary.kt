
package com.s22.loys

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LocalSong(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val uri: Uri,
    val albumId: Long = -1L
)

data class LocalAlbum(
    val id: Long,
    val title: String,
    val artist: String,
    val trackCount: Int,
    val artworkUri: Uri
)

object LocalMusicController {

    var currentSong by mutableStateOf<LocalSong?>(null)
        private set

    var isPlaying by mutableStateOf(false)
        private set

    var songs by mutableStateOf<List<LocalSong>>(emptyList())
        private set

    var albums by mutableStateOf<List<LocalAlbum>>(emptyList())
        private set

    fun setSongs(list: List<LocalSong>) {
        songs = list

        albums = list
            .filter { it.albumId >= 0L }
            .groupBy { it.albumId }
            .map { (albumId, albumSongs) ->

                val first = albumSongs.first()

                LocalAlbum(
                    id = albumId,
                    title = first.album,
                    artist = first.artist,
                    trackCount = albumSongs.size,
                    artworkUri = Uri.parse(
                        "content://media/external/audio/albumart/$albumId"
                    )
                )
            }
            .sortedBy { it.title.lowercase() }
    }

    fun updatePlaybackState(playing: Boolean) {
        isPlaying = playing
    }

    fun play(song: LocalSong, context: Context) {
        val intent = Intent(
            context,
            LoysPlaybackService::class.java
        ).apply {
            action = LoysPlaybackService.ACTION_PLAY
            putExtra(LoysPlaybackService.EXTRA_URI, song.uri)
            putExtra(LoysPlaybackService.EXTRA_TITLE, song.title)
            putExtra(LoysPlaybackService.EXTRA_ARTIST, song.artist)
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }

            currentSong = song
        } catch (_: Exception) {
            isPlaying = false
        }
    }

    fun playAlbum(album: LocalAlbum, context: Context) {
        val firstSong = songs.firstOrNull {
            it.albumId == album.id
        } ?: return

        play(firstSong, context)
    }

    fun toggle(context: Context) {
        val intent = Intent(
            context,
            LoysPlaybackService::class.java
        ).apply {
            action = LoysPlaybackService.ACTION_TOGGLE
        }

        try {
            context.startService(intent)
        } catch (_: Exception) {
            isPlaying = false
        }
    }

    fun next(context: Context) {
        if (songs.isEmpty()) return

        val index = songs.indexOfFirst {
            it.id == currentSong?.id
        }

        val nextIndex = if (index < 0) {
            0
        } else {
            (index + 1) % songs.size
        }

        play(songs[nextIndex], context)
    }

    fun previous(context: Context) {
        if (songs.isEmpty()) return

        val index = songs.indexOfFirst {
            it.id == currentSong?.id
        }

        val previousIndex = if (index <= 0) {
            songs.lastIndex
        } else {
            index - 1
        }

        play(songs[previousIndex], context)
    }

    fun stop(context: Context) {
        val intent = Intent(
            context,
            LoysPlaybackService::class.java
        ).apply {
            action = LoysPlaybackService.ACTION_STOP
        }

        try {
            context.startService(intent)
        } catch (_: Exception) {
        }

        currentSong = null
        isPlaying = false
    }
}

@Composable
fun LocalMusicLibrary(gold: Color) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val permission = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(
            context.checkSelfPermission(permission) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    var permissionRefresh by remember {
        mutableIntStateOf(0)
    }

    var songs by remember {
        mutableStateOf<List<LocalSong>>(emptyList())
    }

    var search by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    val currentSong = LocalMusicController.currentSong
    val isPlaying = LocalMusicController.isPlaying

    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission =
                    context.checkSelfPermission(permission) ==
                        PackageManager.PERMISSION_GRANTED

                permissionRefresh++
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(context) {

        val receiver = object : BroadcastReceiver() {

            override fun onReceive(
                context: Context?,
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
            }
        }

        val filter = IntentFilter(
            LoysPlaybackService.ACTION_STATE_CHANGED
        )

        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(
                receiver,
                filter,
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            hasPermission = granted

            if (granted) {
                permissionRefresh++
            }
        }

    LaunchedEffect(hasPermission, permissionRefresh) {

        if (!hasPermission) {
            songs = emptyList()
            LocalMusicController.setSongs(emptyList())
            return@LaunchedEffect
        }

        loading = true

        try {

            val result = withContext(Dispatchers.IO) {

                val musicList = mutableListOf<LocalSong>()

                val collection =
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

                val projection = arrayOf(
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.ALBUM_ID
                )

                val selection =
                    "${MediaStore.Audio.Media.IS_MUSIC} != 0"

                context.contentResolver.query(
                    collection,
                    projection,
                    selection,
                    null,
                    "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
                )?.use { cursor ->

                    val idColumn = cursor.getColumnIndexOrThrow(
                        MediaStore.Audio.Media._ID
                    )

                    val titleColumn = cursor.getColumnIndexOrThrow(
                        MediaStore.Audio.Media.TITLE
                    )

                    val artistColumn = cursor.getColumnIndexOrThrow(
                        MediaStore.Audio.Media.ARTIST
                    )

                    val albumColumn = cursor.getColumnIndexOrThrow(
                        MediaStore.Audio.Media.ALBUM
                    )

                    val durationColumn = cursor.getColumnIndexOrThrow(
                        MediaStore.Audio.Media.DURATION
                    )

                    val albumIdColumn = cursor.getColumnIndexOrThrow(
                        MediaStore.Audio.Media.ALBUM_ID
                    )

                    while (cursor.moveToNext()) {

                        val id = cursor.getLong(idColumn)
                        val albumId = cursor.getLong(albumIdColumn)

                        musicList.add(
                            LocalSong(
                                id = id,
                                title = cursor.getString(titleColumn)
                                    ?: "Unknown Title",
                                artist = cursor.getString(artistColumn)
                                    ?: "Unknown Artist",
                                album = cursor.getString(albumColumn)
                                    ?: "Unknown Album",
                                duration = cursor.getLong(durationColumn),
                                uri = Uri.withAppendedPath(
                                    collection,
                                    id.toString()
                                ),
                                albumId = albumId
                            )
                        )
                    }
                }

                musicList
            }

            songs = result
            LocalMusicController.setSongs(result)

        } catch (_: Exception) {

            songs = emptyList()
            LocalMusicController.setSongs(emptyList())

        } finally {
            loading = false
        }
    }

    val filteredSongs = songs.filter { song ->

        song.title.contains(search, ignoreCase = true) ||
        song.artist.contains(search, ignoreCase = true) ||
        song.album.contains(search, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(16.dp)
    ) {

        Text(
            "MUSIC LIBRARY",
            color = gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "${songs.size} lagu • ${LocalMusicController.albums.size} album",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp
        )

        Spacer(Modifier.height(16.dp))

        if (!hasPermission) {

            Text(
                "LOYS membutuhkan izin membaca musik perangkat.",
                color = Color.White
            )

            Button(
                onClick = {
                    permissionLauncher.launch(permission)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = gold,
                    contentColor = Color(0xFF101820)
                )
            ) {
                Text("IZINKAN AKSES MUSIK")
            }

        } else {

            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Cari lagu atau artis...")
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = gold,
                    unfocusedBorderColor =
                        Color.White.copy(alpha = 0.3f),
                    cursorColor = gold
                )
            )

            Spacer(Modifier.height(14.dp))

            when {

                loading -> {
                    CircularProgressIndicator(color = gold)
                }

                filteredSongs.isEmpty() -> {
                    Text(
                        if (songs.isEmpty()) {
                            "Belum ada lagu lokal yang ditemukan."
                        } else {
                            "Lagu tidak ditemukan."
                        },
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }

                else -> {

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 350.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        items(
                            items = filteredSongs,
                            key = { it.id }
                        ) { song ->

                            val selected =
                                currentSong?.id == song.id

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) {
                                            gold.copy(alpha = 0.15f)
                                        } else {
                                            Color.White.copy(alpha = 0.05f)
                                        }
                                    )
                                    .clickable {
                                        LocalMusicController.play(
                                            song,
                                            context
                                        )
                                    }
                                    .padding(12.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.Album,
                                    contentDescription = null,
                                    tint = gold,
                                    modifier = Modifier.size(38.dp)
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        song.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        song.artist,
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Icon(
                                    if (selected && isPlaying) {
                                        Icons.Default.Pause
                                    } else {
                                        Icons.Default.PlayArrow
                                    },
                                    contentDescription = null,
                                    tint = gold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (currentSong != null) {

            Spacer(Modifier.height(16.dp))

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.15f)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "LOCAL NOW PLAYING",
                color = gold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                currentSong.title,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                currentSong.artist,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        LocalMusicController.previous(context)
                    }
                ) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = Color.White
                    )
                }

                IconButton(
                    onClick = {
                        LocalMusicController.toggle(context)
                    }
                ) {
                    Icon(
                        if (isPlaying) {
                            Icons.Default.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },
                        contentDescription = "Play Pause",
                        tint = gold
                    )
                }

                IconButton(
                    onClick = {
                        LocalMusicController.next(context)
                    }
                ) {
                    Icon(
                        Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White
                    )
                }

                Text(
                    if (isPlaying) {
                        "Sedang diputar"
                    } else {
                        "Dijeda"
                    },
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }
    }
}
