LOYS MUSIC

LOYS adalah pemutar musik Android berbasis Kotlin dan Jetpack Compose.
Fitur yang tersedia mencakup pemindaian dan pemutaran musik lokal,
kontrol media, tampilan album, dan integrasi playlist Spotify.

## Mengunduh dan memasang APK

Setiap push ke branch `main` akan menjalankan build APK di GitHub Actions.

1. Buka tab **Actions** pada repository dan pilih workflow **Build Android APK**.
2. Buka build terbaru yang berhasil.
3. Unduh artifact **LOYS-debug-APK** dan ekstrak file ZIP.
4. Buka `app-debug.apk` di perangkat Android untuk memasangnya.
5. Jika diminta, izinkan browser atau aplikasi file manager memasang aplikasi
   dari sumber tersebut.

APK debug ini ditujukan untuk pemasangan langsung, bukan untuk publikasi ke
Google Play. Aplikasi membutuhkan Android 8.0 (API 26) atau lebih baru.

## Build lokal

Buka repository ini sebagai proyek Android di Android Studio, tunggu Gradle
selesai melakukan sinkronisasi, lalu pilih **Build > Build APK(s)**.
APK debug berada di `app/build/outputs/apk/debug/app-debug.apk`.

Alternatifnya, dengan Gradle 8.13 dan Android SDK API 35 terpasang, jalankan:

```sh
gradle assembleDebug
```

Untuk menggunakan fitur musik lokal, izinkan akses musik saat aplikasi
memintanya. Kontrol musik dari aplikasi lain memerlukan izin akses notifikasi
yang dapat diaktifkan melalui pengaturan Android.
