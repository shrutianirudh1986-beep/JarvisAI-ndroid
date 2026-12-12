package com.jarvis.assistant.data

import android.content.Context
import android.net.ConnectivityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

sealed interface Connection {
    data object NotConfigured : Connection
    data object Checking : Connection
    data object Offline : Connection
    data class Online(val version: String, val geminiConfigured: Boolean) : Connection
    data class Failed(val message: String) : Connection
}

class BackendClient(private val context: Context) {
    suspend fun status(baseUrl: String, token: String): Connection = withContext(Dispatchers.IO) {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        if (manager.activeNetwork == null) return@withContext Connection.Offline

        var http: HttpURLConnection? = null
        try {
            http = URL("$baseUrl/v1/status").openConnection() as HttpURLConnection
            http.connectTimeout = 8_000
            http.readTimeout = 8_000
            // Never forward the token to wherever a redirect points.
            http.instanceFollowRedirects = false
            http.setRequestProperty("Authorization", "Bearer $token")
            when (val code = http.responseCode) {
                200 -> {
                    val body = JSONObject(http.inputStream.bufferedReader().use { it.readText() })
                    Connection.Online(
                        body.getString("version"), body.getBoolean("gemini_configured")
                    )
                }
                401 -> Connection.Failed("The backend rejected the access token.")
                429 -> Connection.Failed("Too many failed attempts. Wait a minute.")
                else -> Connection.Failed("The backend answered with HTTP $code.")
            }
        } catch (e: IOException) {
            Connection.Failed("Could not reach the backend.")
        } catch (e: JSONException) {
            Connection.Failed("That address is not a J.A.R.V.I.S. backend.")
        } catch (e: IllegalArgumentException) {
            Connection.Failed("The token contains characters that cannot be sent.")
        } finally {
            http?.disconnect()
        }
    }
}
