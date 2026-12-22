
package com.s22.loys

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object SpotifyAuth {

    private const val PREFS = "loys_spotify"
    private const val VERIFIER = "pkce_verifier"
    private const val STATE = "auth_state"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun randomString(length: Int): String {
        val bytes = ByteArray(length)
        SecureRandom().nextBytes(bytes)

        return Base64.encodeToString(
            bytes,
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
    }

    private fun createChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(verifier.toByteArray(Charsets.US_ASCII))

        return Base64.encodeToString(
            digest,
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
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

            val connection = URL(SpotifyConfig.TOKEN_URL)
                .openConnection() as HttpURLConnection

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

            connection.disconnect()

            if (responseCode !in 200..299) {
                return@withContext "Spotify error: $responseText"
            }

            val json = JSONObject(responseText)

            val accessToken = json.getString("access_token")
            val refreshToken = json.optString("refresh_token")
            val expiresIn = json.optLong("expires_in", 3600)

            prefs.edit()
                .putString("access_token", accessToken)
                .putString("refresh_token", refreshToken)
                .putLong(
                    "expires_at",
                    System.currentTimeMillis() + expiresIn * 1000
                )
                .remove(VERIFIER)
                .remove(STATE)
                .apply()

            null

        } catch (e: Exception) {

            "Gagal menghubungkan Spotify: ${e.message}"
        }
    }

    private fun encode(value: String): String {
        return java.net.URLEncoder.encode(
            value,
            "UTF-8"
        )
    }

    fun isConnected(context: Context): Boolean {
        return !preferences(context)
            .getString("access_token", null)
            .isNullOrBlank()
    }

    fun getAccessToken(context: Context): String? {
        return preferences(context)
            .getString("access_token", null)
    }

    fun disconnect(context: Context) {
        preferences(context).edit().clear().apply()
    }
}
