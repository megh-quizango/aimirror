package com.screenmirror.remotetv.smartremotecontrol.manager

import android.util.Base64
import android.util.Log
import okhttp3.*
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.*

/**
 * Samsung Tizen TV Remote Controller via WebSocket.
 *
 * Samsung smart TVs (2016+) expose a WebSocket endpoint on port 8002 (wss)
 * or port 8001 (ws) that accepts remote-control key commands.
 *
 * Connection URL format:
 *   wss://<TV_IP>:8002/api/v2/channels/samsung.remote.control?name=<Base64_AppName>
 *
 * Key command JSON payload:
 *   {"method":"ms.remote.control","params":{"Cmd":"Click","DataOfCmd":"KEY_VOLUP","Option":"false","TypeOfRemote":"SendRemoteKey"}}
 */
class SamsungRemoteController {

    companion object {
        private const val TAG = "SamsungRemote"
        private const val PORT_WSS = 8002
        private const val PORT_WS = 8001
        private const val ENDPOINT = "/api/v2/channels/samsung.remote.control"

        // Samsung TV key codes
        const val KEY_UP = "KEY_UP"
        const val KEY_DOWN = "KEY_DOWN"
        const val KEY_LEFT = "KEY_LEFT"
        const val KEY_RIGHT = "KEY_RIGHT"
        const val KEY_ENTER = "KEY_ENTER"
        const val KEY_RETURN = "KEY_RETURN"
        const val KEY_HOME = "KEY_HOME"
        const val KEY_POWER = "KEY_POWEROFF"
        const val KEY_VOLUP = "KEY_VOLUP"
        const val KEY_VOLDOWN = "KEY_VOLDOWN"
        const val KEY_MUTE = "KEY_MUTE"
        const val KEY_CHUP = "KEY_CHUP"
        const val KEY_CHDOWN = "KEY_CHDOWN"
        const val KEY_SOURCE = "KEY_SOURCE"
        const val KEY_GUIDE = "KEY_GUIDE"
        const val KEY_MENU = "KEY_MENU"
        const val KEY_INFO = "KEY_INFO"
//        const val KEY_TOOLS = "KEY_TOOLS"
        
        const val KEY_0 = "KEY_0"
        const val KEY_1 = "KEY_1"
        const val KEY_2 = "KEY_2"
        const val KEY_3 = "KEY_3"
        const val KEY_4 = "KEY_4"
        const val KEY_5 = "KEY_5"
        const val KEY_6 = "KEY_6"
        const val KEY_7 = "KEY_7"
        const val KEY_8 = "KEY_8"
        const val KEY_9 = "KEY_9"
        
        const val KEY_RED = "KEY_RED"
        const val KEY_GREEN = "KEY_GREEN"
        const val KEY_YELLOW = "KEY_YELLOW"
        const val KEY_CYAN = "KEY_CYAN"
    }

    private var webSocket: WebSocket? = null
    @Volatile
    private var isConnected = false
    private var tvIpAddress: String? = null

    /**
     * Creates a trust-all SSL context for the self-signed Samsung TV certificate.
     */
    private fun createTrustAllClient(): OkHttpClient {
        val trustAllCerts = arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun checkClientTrusted(
                    chain: Array<out X509Certificate>?,
                    authType: String?,
                ) {
                }

                override fun checkServerTrusted(
                    chain: Array<out X509Certificate>?,
                    authType: String?,
                ) {
                }

                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            },
        )

        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, trustAllCerts, java.security.SecureRandom())

        return OkHttpClient.Builder()
            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS) // No read timeout for persistent connection
            .build()
    }

    /**
     * Connect to the Samsung TV at the given IP address.
     * This will trigger the "Allow/Deny" permission dialog on the TV.
     */
    fun connect(ipAddress: String, appName: String = "AIScreenMirror") {
        if (isConnected && tvIpAddress == ipAddress) {
            Log.d(TAG, "Already connected to $ipAddress")
            return
        }

        disconnect()
        tvIpAddress = ipAddress

        val encodedName = Base64.encodeToString(appName.toByteArray(), Base64.NO_WRAP)
        val url = "wss://$ipAddress:$PORT_WSS$ENDPOINT?name=$encodedName"

        Log.d(TAG, "Connecting to Samsung TV at: $url")

        val client = createTrustAllClient()
        val request = Request.Builder().url(url).build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected to Samsung TV")
                isConnected = true
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "Received from TV: $text")
                // Samsung TV sends back events like token grants, etc.
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket connection failed: ${t.message}")
                isConnected = false
                // Retry with non-SSL port if WSS fails
                if (response == null && tvIpAddress != null) {
                    connectInsecure(ipAddress, appName)
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $reason")
                isConnected = false
            }
        })
    }

    /**
     * Fallback: connect via non-SSL WebSocket (port 8001) for older Samsung TVs.
     */
    private fun connectInsecure(ipAddress: String, appName: String) {
        val encodedName = Base64.encodeToString(appName.toByteArray(), Base64.NO_WRAP)
        val url = "ws://$ipAddress:$PORT_WS$ENDPOINT?name=$encodedName"

        Log.d(TAG, "Retrying with insecure connection: $url")

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .build()

        val request = Request.Builder().url(url).build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket (insecure) connected to Samsung TV")
                isConnected = true
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "Received from TV: $text")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "Insecure WebSocket also failed: ${t.message}")
                isConnected = false
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket (insecure) closed: $reason")
                isConnected = false
            }
        })
    }

    /**
     * Send a key command to the Samsung TV.
     */
    fun sendKey(keyCode: String) {
        if (!isConnected || webSocket == null) {
            Log.w(TAG, "Not connected to Samsung TV, cannot send key: $keyCode")
            return
        }

        val payload = JSONObject().apply {
            put("method", "ms.remote.control")
            put("params", JSONObject().apply {
                put("Cmd", "Click")
                put("DataOfCmd", keyCode)
                put("Option", "false")
                put("TypeOfRemote", "SendRemoteKey")
            })
        }

        Log.d(TAG, "Sending key: $keyCode")
        webSocket?.send(payload.toString())
    }

    /**
     * Disconnect from the Samsung TV.
     */
    fun disconnect() {
        try {
            webSocket?.close(1000, "User disconnected")
        } catch (e: Exception) {
            Log.e(TAG, "Error disconnecting: ${e.message}")
        }
        webSocket = null
        isConnected = false
        tvIpAddress = null
    }

    /**
     * Check if an app is installed on the Samsung TV.
     */
//    fun isAppInstalled(appId: String, callback: (Boolean) -> Unit) {
//        val ip = tvIpAddress
//        if (ip == null) {
//            callback(false)
//            return
//        }
//
//        val url = "http://$ip:$PORT_WS/api/v2/applications/$appId"
//        val client = OkHttpClient()
//        val request = Request.Builder().url(url).build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call, e: IOException) {
//                Log.e(TAG, "Failed to check if app is installed: ${e.message}")
//                callback(false)
//            }
//
//            override fun onResponse(call: Call, response: Response) {
//                val isInstalled = response.isSuccessful
//                response.close()
//                callback(isInstalled)
//            }
//        })
//    }

    /**
     * Launch an app on the Samsung TV.
     */
    fun launchApp(appId: String, callback: (Boolean) -> Unit) {
        val ip = tvIpAddress
        if (ip == null) {
            callback(false)
            return
        }

        val url = "http://$ip:$PORT_WS/api/v2/applications/$appId"
        val client = OkHttpClient()
        // Empty body for POST request
        val content = ByteArray(0)
        val emptyBody = content.toRequestBody(null, 0, content.size)
        val request = Request.Builder()
            .url(url)
            .post(emptyBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "Failed to launch app: ${e.message}")
                callback(false)
            }

            override fun onResponse(call: Call, response: Response) {
                val success = response.isSuccessful
                response.close()
                callback(success)
            }
        })
    }

    fun isConnected(): Boolean = isConnected
}
