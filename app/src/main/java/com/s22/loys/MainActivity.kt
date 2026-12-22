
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
                LocalMusicLibrary(gold = gold)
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
