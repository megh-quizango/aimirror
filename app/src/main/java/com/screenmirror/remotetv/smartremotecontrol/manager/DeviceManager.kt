package com.screenmirror.remotetv.smartremotecontrol.manager

import android.content.Context
import com.connectsdk.device.ConnectableDevice

object DeviceManager {
    var currentDevice: ConnectableDevice? = null
    val samsungRemote: SamsungRemoteController = SamsungRemoteController()
    var lgRemote: LGRemoteController? = null
        private set

    /**
     * Initialize the LG remote controller with a context.
     * Must be called once from an Activity or Application context.
     */
    fun initLGRemote(context: Context) {
        if (lgRemote == null) {
            lgRemote = LGRemoteController(context.applicationContext)
        }
    }

    /**
     * Checks if the currently connected device is a Samsung TV.
     */
    fun isSamsungTV(): Boolean {
        val device = currentDevice ?: return false
        val name = (device.friendlyName ?: "").lowercase()
        val model = (device.modelName ?: "").lowercase()

        // Check device properties for Samsung indicators
        if (name.contains("samsung") || model.contains("samsung") ||
            name.contains("tizen") || model.contains("tizen")) {
            return true
        }

        // Check connected services - Samsung TVs typically have DLNA but no KeyControl
        val hasKeyControl = device.hasCapability(com.connectsdk.service.capability.KeyControl.Up)
        val hasDLNA = device.services?.any { 
            it.serviceName?.lowercase()?.contains("dlna") == true 
        } == true
        
        // If it has DLNA but no KeyControl, it's likely a Samsung/non-LG smart TV
        // that needs WebSocket remote
        if (hasDLNA && !hasKeyControl) {
            return true
        }

        return false
    }

    /**
     * Checks if the currently connected device is an LG WebOS TV.
     */
    fun isLGTV(): Boolean {
        val device = currentDevice ?: return false
        val name = (device.friendlyName ?: "").lowercase()
        val model = (device.modelName ?: "").lowercase()

        // Check device properties for LG indicators
        if (name.contains("lg") || model.contains("lg") ||
            name.contains("webos") || model.contains("webos")) {
            return true
        }

        // LG WebOS TVs expose WebOSTVService through ConnectSDK
        val hasWebOS = device.services?.any {
            it.serviceName?.lowercase()?.contains("webos") == true
        } == true
        if (hasWebOS) return true

        // If it has KeyControl, it's likely an LG TV (ConnectSDK's WebOS service provides this)
        val hasKeyControl = device.hasCapability(com.connectsdk.service.capability.KeyControl.Up)
        if (hasKeyControl) return true

        return false
    }

    /**
     * Returns the IP address of the currently connected device.
     */
    fun getDeviceIpAddress(): String? {
        return currentDevice?.ipAddress
    }

    /**
     * Connect the appropriate remote controller based on TV type.
     */
    fun connectRemote() {
        val ip = getDeviceIpAddress() ?: return
        if (isSamsungTV()) {
            samsungRemote.connect(ip)
        } else if (isLGTV()) {
            lgRemote?.connect(ip)
        }
    }

    /**
     * Disconnect all remote controllers.
     */
    fun disconnectRemote() {
        samsungRemote.disconnect()
        lgRemote?.disconnect()
    }

    /**
     * Connect the Samsung remote WebSocket when a Samsung TV is selected.
     */
    fun connectSamsungRemote() {
        val ip = getDeviceIpAddress() ?: return
        if (isSamsungTV()) {
            samsungRemote.connect(ip)
        }
    }

    /**
     * Disconnect Samsung remote when device is disconnected.
     */
    fun disconnectSamsungRemote() {
        samsungRemote.disconnect()
    }

    /**
     * Returns true if the device is fully connected.
     * For Samsung TVs, this checks if the WebSocket remote is connected.
     * For LG TVs, this checks if the LG WebSocket remote is connected.
     * For other TVs, it uses ConnectSDK's isConnected property.
     */
    fun isFullyConnected(): Boolean {
        val device = currentDevice ?: return false
        return when {
            isSamsungTV() -> samsungRemote.isConnected()
            isLGTV() -> lgRemote?.isConnected() == true
            else -> device.isConnected == true
        }
    }
}
