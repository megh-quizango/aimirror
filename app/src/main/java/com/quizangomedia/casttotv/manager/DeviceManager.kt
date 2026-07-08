package com.quizangomedia.casttotv.manager

import com.connectsdk.device.ConnectableDevice

object DeviceManager {
    var currentDevice: ConnectableDevice? = null
    val samsungRemote: SamsungRemoteController = SamsungRemoteController()

    /**
     * Checks if the currently connected device is a Samsung TV.
     * Samsung TVs discovered via ConnectSDK typically have service names
     * containing "DLNA" but lack native KeyControl support. We detect them
     * by checking the model description or manufacturer name.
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
     * Returns the IP address of the currently connected device.
     */
    fun getDeviceIpAddress(): String? {
        return currentDevice?.ipAddress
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
}
