
package com.s22.loys

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

object SpotifyAuth {

    private const val PREFS = "loys_spotify"
    private const val VERIFIER = "pkce_verifier"
    private const val STATE = "auth_state"

    private const val ACCESS_TOKEN = "access_token"
    private const val REFRESH_TOKEN = "refresh_token"
    private const val EXPIRES_AT = "expires_at"

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

    private fun randomString(length: Int): String {
        val bytes = ByteArray(length)
        SecureRandom().nextBytes(bytes)

        return Base64.encodeToString(
            bytes,
            Base64.URL_SAFE or
                Base64.NO_WRAP or
                Base64.NO_PADDING
        )
    }

    private fun createChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(verifier.toByteArray(Charsets.US_ASCII))

        return Base64.encodeToString(
            digest,
            Base64.URL_SAFE or
                Base64.NO_WRAP or
                Base64.NO_PADDING
        )
    }

    fun startLogin(context: Context) {

        val verifier = randomString(64)
        val state = randomString(24)
        val challenge = createChallenge(verifier)

        preferences(context).edit()
            .putString(VERIFIER, verifier)
            .putString(STATE, state)
            .apply()

        val uri = Uri.parse(SpotifyConfig.AUTH_URL)
            .buildUpon()
            .appendQueryParameter(
                "client_id",
                SpotifyConfig.CLIENT_ID
            )
            .appendQueryParameter(
                "response_type",
                "code"
            )
            .appendQueryParameter(
                "redirect_uri",
                SpotifyConfig.REDIRECT_URI
            )
            .appendQueryParameter(
                "scope",
                SpotifyConfig.SCOPES
            )
            .appendQueryParameter(
                "state",
                state
            )
            .appendQueryParameter(
                "code_challenge_method",
                "S256"
            )
            .appendQueryParameter(
                "code_challenge",
                challenge
            )
            .build()

        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri)
        )
    }

    suspend fun handleCallback(
        context: Context,
        uri: Uri
    ): String? = withContext(Dispatchers.IO) {

        val prefs = preferences(context)

        val error = uri.getQueryParameter("error")

        if (error != null) {
            prefs.edit()
                .remove(VERIFIER)
                .remove(STATE)
                .apply()

            return@withContext "Login dibatalkan: $error"
        }

        val code = uri.getQueryParameter("code")
            ?: return@withContext "Authorization code tidak ditemukan"

        val returnedState = uri.getQueryParameter("state")
        val savedState = prefs.getString(STATE, null)
        val verifier = prefs.getString(VERIFIER, null)

        if (
            returnedState == null ||
            savedState == null ||
            returnedState != savedState ||
            verifier == null
        ) {
            return@withContext "Verifikasi keamanan Spotify gagal"
        }

        try {

            val body = listOf(
                "grant_type" to "authorization_code",
                "code" to code,
                "redirect_uri" to SpotifyConfig.REDIRECT_URI,
                "client_id" to SpotifyConfig.CLIENT_ID,
                "code_verifier" to verifier
            ).joinToString("&") { (key, value) ->
                "${encode(key)}=${encode(value)}"
            }

            val json = requestToken(body)

            saveTokens(context, json)

            prefs.edit()
                .remove(VERIFIER)
                .remove(STATE)
                .apply()

            null

        } catch (e: Exception) {

            "Gagal menghubungkan Spotify: ${e.message}"
        }
    }

    // Mengambil token dan memperbaruinya jika hampir kedaluwarsa.
    suspend fun getAccessToken(
        context: Context
    ): String? = withContext(Dispatchers.IO) {

        val prefs = preferences(context)

        val accessToken = prefs.getString(
            ACCESS_TOKEN,
            null
        )

        val expiresAt = prefs.getLong(
            EXPIRES_AT,
            0L
        )

        // Token masih berlaku lebih dari 60 detik.
        if (
            !accessToken.isNullOrBlank() &&
            System.currentTimeMillis() < expiresAt - 60000
        ) {
            return@withContext accessToken
        }

        val refreshToken = prefs.getString(
            REFRESH_TOKEN,
            null
        )

        if (refreshToken.isNullOrBlank()) {
            return@withContext null
        }

        try {

            val body = listOf(
                "grant_type" to "refresh_token",
                "refresh_token" to refreshToken,
                "client_id" to SpotifyConfig.CLIENT_ID
            ).joinToString("&") { (key, value) ->
                "${encode(key)}=${encode(value)}"
            }

            val json = requestToken(body)

            saveTokens(context, json)

            prefs.getString(ACCESS_TOKEN, null)

        } catch (_: Exception) {

            null
        }
    }

    private fun requestToken(
        body: String
    ): JSONObject {

        val connection = URL(SpotifyConfig.TOKEN_URL)
            .openConnection() as HttpURLConnection

        try {

            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            connection.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )

            connection.outputStream.use {
                it.write(body.toByteArray(Charsets.UTF_8))
            }

            val responseCode = connection.responseCode

            val responseText = (
                if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }
            )?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            if (responseCode !in 200..299) {
                throw Exception(responseText)
            }

            return JSONObject(responseText)

        } finally {
            connection.disconnect()
        }
    }

    private fun saveTokens(
        context: Context,
        json: JSONObject
    ) {

        val prefs = preferences(context)

        val accessToken = json.getString("access_token")

        // Spotify bisa memberikan refresh token baru.
        // Jika tidak, gunakan refresh token yang lama.
        val newRefreshToken = json.optString(
            REFRESH_TOKEN,
            ""
        )

        val oldRefreshToken = prefs.getString(
            REFRESH_TOKEN,
            null
        )

        val finalRefreshToken =
            newRefreshToken.takeIf { it.isNotBlank() }
                ?: oldRefreshToken

        val expiresIn = json.optLong(
            "expires_in",
            3600
        )

        prefs.edit()
            .putString(ACCESS_TOKEN, accessToken)
            .putString(REFRESH_TOKEN, finalRefreshToken)
            .putLong(
                EXPIRES_AT,
                System.currentTimeMillis() + expiresIn * 1000
            )
            .apply()
    }

    private fun encode(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
    }

    fun isConnected(context: Context): Boolean {

        val prefs = preferences(context)

        val accessToken = prefs.getString(
            ACCESS_TOKEN,
            null
        )

        val refreshToken = prefs.getString(
            REFRESH_TOKEN,
            null
        )

        return !accessToken.isNullOrBlank() ||
            !refreshToken.isNullOrBlank()
    }

    fun disconnect(context: Context) {
        preferences(context).edit().clear().apply()
    }
}
