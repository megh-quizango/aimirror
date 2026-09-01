package com.screenmirror.remotetv.smartremotecontrol.manager

import android.content.Context
import android.util.Log
import okhttp3.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import androidx.core.content.edit

/**
 * LG WebOS TV Remote Controller via WebSocket (SSAP protocol).
 *
 * LG webOS TVs expose a WebSocket endpoint on port 3000 (ws) that accepts
 * SSAP-format JSON commands for remote control, app launching, and more.
 *
 * Connection flow:
 *   1. Connect to ws://TV_IP:3000
 *   2. Send a registration payload (with saved client-key if available)
 *   3. TV responds with a client-key on first pairing (user must accept on TV)
 *   4. Save client-key for future connections
 *
 * Key command format:
 *   {"type":"request","id":"N","uri":"ssap://input/generateKey","payload":{"name":"ENTER"}}
 */
class LGRemoteController(private val context: Context) {

    companion object {
        private const val TAG = "LGRemote"
        private const val PORT = 3000
        private const val PREFS_NAME = "lg_remote_prefs"
        private const val KEY_CLIENT_KEY = "client_key"

        // LG WebOS key names for ssap://input/generateKey
        const val KEY_UP = "UP"
        const val KEY_DOWN = "DOWN"
        const val KEY_LEFT = "LEFT"
        const val KEY_RIGHT = "RIGHT"
        const val KEY_ENTER = "ENTER"
        const val KEY_BACK = "BACK"
        const val KEY_HOME = "HOME"
        const val KEY_MENU = "MENU"
        const val KEY_GUIDE = "GUIDE"
        const val KEY_INFO = "INFO"
        const val KEY_MUTE = "MUTE"
        const val KEY_VOLUMEUP = "VOLUMEUP"
        const val KEY_VOLUMEDOWN = "VOLUMEDOWN"
        const val KEY_CHANNELUP = "CHANNELUP"
        const val KEY_CHANNELDOWN = "CHANNELDOWN"
        const val KEY_RED = "RED"
        const val KEY_GREEN = "GREEN"
        const val KEY_YELLOW = "YELLOW"
        const val KEY_BLUE = "BLUE"
        const val KEY_0 = "0"
        const val KEY_1 = "1"
        const val KEY_2 = "2"
        const val KEY_3 = "3"
        const val KEY_4 = "4"
        const val KEY_5 = "5"
        const val KEY_6 = "6"
        const val KEY_7 = "7"
        const val KEY_8 = "8"
        const val KEY_9 = "9"
    }

    private var webSocket: WebSocket? = null
    @Volatile
    private var isConnected = false
    private var tvIpAddress: String? = null
    private val requestIdCounter = AtomicInteger(1)
    private val pendingCallbacks = java.util.concurrent.ConcurrentHashMap<String, (JSONObject) -> Unit>()

    /**
     * Connect to the LG WebOS TV at the given IP address.
     * On first connection, the TV will display a pairing prompt.
     */
    fun connect(ipAddress: String) {
        if (isConnected && tvIpAddress == ipAddress) {
            Log.d(TAG, "Already connected to $ipAddress")
            return
        }

        disconnect()
        tvIpAddress = ipAddress

        val url = "ws://$ipAddress:$PORT"
        Log.d(TAG, "Connecting to LG TV at: $url")

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .build()

        val request = Request.Builder().url(url).build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected to LG TV, sending registration")
                sendRegistration()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleMessage(text)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket connection failed: ${t.message}")
                isConnected = false
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $reason")
                isConnected = false
            }
        })
    }

    /**
     * Send the SSAP registration handshake to the TV.
     * Includes the saved client-key if available to skip the pairing prompt.
     */
    private fun sendRegistration() {
        val savedKey = getSavedClientKey()

        val payload = JSONObject().apply {
            put("forcePairing", false)
            put("pairingType", "PROMPT")
            if (savedKey != null) {
                put("client-key", savedKey)
            }
            put("manifest", JSONObject().apply {
                put("manifestVersion", 1)
                put("appVersion", "1.1")
                put("signed", JSONObject().apply {
                    put("created", "20140509")
                    put("appId", "com.lge.test")
                    put("vendorId", "com.lge")
                    put("localizedAppNames", JSONObject())
                    put("localizedVendorNames", JSONObject())
                    put("permissions", JSONArray().apply {
                        put("TEST_SECURE")
                        put("CONTROL_INPUT_TEXT")
                        put("CONTROL_MOUSE_AND_KEYBOARD")
                        put("READ_INSTALLED_APPS")
                        put("READ_LGE_SDX")
                        put("READ_NOTIFICATIONS")
                        put("SEARCH")
                        put("WRITE_SETTINGS")
                        put("WRITE_NOTIFICATION_ALERT")
                        put("CONTROL_POWER")
                        put("READ_CURRENT_CHANNEL")
                        put("READ_RUNNING_APPS")
                        put("READ_UPDATE_INFO")
                        put("UPDATE_FROM_REMOTE_APP")
                        put("READ_LGE_TV_INPUT_EVENTS")
                        put("READ_TV_CURRENT_TIME")
                    })
                    put("serial", "2f930e2d2cfe083771f68e4fe3199f186d98c68f")
                })
                put("permissions", JSONArray().apply {
                    put("LAUNCH")
                    put("LAUNCH_WEBAPP")
                    put("APP_TO_APP")
                    put("CLOSE")
                    put("TEST_OPEN")
                    put("TEST_PROTECTED")
                    put("CONTROL_AUDIO")
                    put("CONTROL_DISPLAY")
                    put("CONTROL_INPUT_JOYSTICK")
                    put("CONTROL_INPUT_MEDIA_RECORDING")
                    put("CONTROL_INPUT_MEDIA_PLAYBACK")
                    put("CONTROL_INPUT_TV")
                    put("CONTROL_POWER")
                    put("READ_APP_STATUS")
                    put("READ_CURRENT_CHANNEL")
                    put("READ_INPUT_DEVICE_LIST")
                    put("READ_NETWORK_STATE")
                    put("READ_RUNNING_APPS")
                    put("READ_TV_CHANNEL_LIST")
                    put("WRITE_NOTIFICATION_TOAST")
                    put("READ_POWER_STATE")
                    put("READ_COUNTRY_INFO")
                    put("READ_SETTINGS")
                    put("CONTROL_TV_SCREEN")
                    put("CONTROL_TV_STANBY")
                    put("CONTROL_FAVORITE_GROUP")
                    put("CONTROL_USER_INFO")
                    put("CHECK_BLUETOOTH_DEVICE")
                    put("CONTROL_BLUETOOTH")
                    put("CONTROL_TIMER_INFO")
                    put("STB_INTERNAL_CONNECTION")
                    put("CONTROL_RECORDING")
                    put("READ_RECORDING_STATE")
                    put("WRITE_RECORDING_LIST")
                    put("READ_RECORDING_LIST")
                    put("READ_RECORDING_SCHEDULE")
                    put("WRITE_RECORDING_SCHEDULE")
                    put("READ_STORAGE_DEVICE_LIST")
                    put("READ_TV_PROGRAM_INFO")
                    put("CONTROL_BOX_CHANNEL")
                    put("READ_TV_ACR_AUTH_TOKEN")
                    put("READ_TV_CONTENT_STATE")
                    put("READ_TV_CURRENT_TIME")
                    put("ADD_LAUNCHER_CHANNEL")
                    put("SET_CHANNEL_SKIP")
                    put("RELEASE_CHANNEL_SKIP")
                    put("CONTROL_CHANNEL_BLOCK")
                    put("DELETE_SELECT_CHANNEL")
                    put("CONTROL_CHANNEL_GROUP")
                    put("SCAN_TV_CHANNELS")
                    put("CONTROL_TV_POWER")
                    put("CONTROL_WOL")
                })
            })
        }

        val registerMsg = JSONObject().apply {
            put("type", "register")
            put("id", "register_0")
            put("payload", payload)
        }

        Log.d(TAG, "Sending registration message")
        webSocket?.send(registerMsg.toString())
    }

    /**
     * Handle incoming messages from the TV.
     */
    private fun handleMessage(text: String) {
        try {
            val json = JSONObject(text)
            val type = json.optString("type")
            val id = json.optString("id")

            when (type) {
                "registered" -> {
                    Log.d(TAG, "Successfully registered with LG TV")
                    isConnected = true
                    val clientKey = json.optJSONObject("payload")?.optString("client-key")
                    if (!clientKey.isNullOrEmpty()) {
                        saveClientKey(clientKey)
                        Log.d(TAG, "Saved client-key for future connections")
                    }
                }
                "response" -> {
                    Log.d(TAG, "Response for $id")
                    val callback = pendingCallbacks.remove(id)
                    callback?.invoke(json)
                }
                "error" -> {
                    Log.e(TAG, "Error from TV: ${json.optString("error")}")
                    pendingCallbacks.remove(id)
                }
                else -> {
                    Log.d(TAG, "Received: $text")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing message: ${e.message}")
        }
    }

    /**
     * Send a key press command to the LG TV.
     */
    fun sendKey(keyName: String) {
        if (!isConnected || webSocket == null) {
            Log.w(TAG, "Not connected to LG TV, cannot send key: $keyName")
            return
        }

        val id = "input_${requestIdCounter.getAndIncrement()}"
        val msg = JSONObject().apply {
            put("type", "request")
            put("id", id)
            put("uri", "ssap://com.webos.service.networkinput/generateKey")
            put("payload", JSONObject().apply {
                put("name", keyName)
            })
        }

        Log.d(TAG, "Sending key: $keyName")
        webSocket?.send(msg.toString())
    }

    /**
     * Launch an app on the LG TV by its app ID.
     */
    fun launchApp(appId: String, callback: ((Boolean) -> Unit)? = null) {
        if (!isConnected || webSocket == null) {
            Log.w(TAG, "Not connected to LG TV, cannot launch app: $appId")
            callback?.invoke(false)
            return
        }

        val id = "launch_${requestIdCounter.getAndIncrement()}"
        val msg = JSONObject().apply {
            put("type", "request")
            put("id", id)
            put("uri", "ssap://system.launcher/launch")
            put("payload", JSONObject().apply {
                put("id", appId)
            })
        }

        if (callback != null) {
            pendingCallbacks[id] = { response ->
                val returnValue = response.optInt("returnValue", 0)
                callback(returnValue != 0 || response.optString("type") == "response")
            }
        }

        Log.d(TAG, "Launching app: $appId")
        webSocket?.send(msg.toString())
    }

    /**
     * Fetch the list of installed apps from the LG TV.
     * Returns a list of pairs (appId, appName) via callback.
     */
    fun fetchAppList(callback: (List<AppEntry>) -> Unit) {
        if (!isConnected || webSocket == null) {
            Log.w(TAG, "Not connected to LG TV, cannot fetch app list")
            callback(emptyList())
            return
        }

        val id = "applist_${requestIdCounter.getAndIncrement()}"
        val msg = JSONObject().apply {
            put("type", "request")
            put("id", id)
            put("uri", "ssap://com.webos.applicationManager/listApps")
        }

        pendingCallbacks[id] = { response ->
            try {
                val payload = response.optJSONObject("payload")
                val apps = payload?.optJSONArray("apps") ?: JSONArray()
                val result = mutableListOf<AppEntry>()
                for (i in 0 until apps.length()) {
                    val app = apps.getJSONObject(i)
                    val appId = app.optString("id", "")
                    val title = app.optString("title", "")
                    val icon = app.optString("icon", "")
                    if (appId.isNotEmpty() && title.isNotEmpty()) {
                        result.add(AppEntry(appId, title, icon))
                    }
                }
                Log.d(TAG, "Fetched ${result.size} apps from LG TV")
                callback(result)
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing app list: ${e.message}")
                callback(emptyList())
            }
        }

        Log.d(TAG, "Fetching app list from LG TV")
        webSocket?.send(msg.toString())
    }

    /**
     * Disconnect from the LG TV.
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
        pendingCallbacks.clear()
    }

    fun isConnected(): Boolean = isConnected

    // --- SharedPreferences helpers for client-key persistence ---

    private fun getSavedClientKey(): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CLIENT_KEY, null)
    }

    private fun saveClientKey(key: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_CLIENT_KEY, key) }
    }

    /**
     * Data class representing an app entry from the TV.
     */
    data class AppEntry(val id: String, val title: String, val iconUrl: String)
}
