package com.screenmirror.remotetv.smartremotecontrol.data.repository

import com.connectsdk.device.ConnectableDevice
import com.screenmirror.remotetv.smartremotecontrol.manager.DeviceManager

class DeviceRepository {

//    fun initLGRemote(context: Context) {
//        DeviceManager.initLGRemote(context)
//    }

    fun getCurrentDevice(): ConnectableDevice? {
        return DeviceManager.currentDevice
    }
    
    fun setCurrentDevice(device: ConnectableDevice?) {
        DeviceManager.currentDevice = device
    }

    fun isFullyConnected(): Boolean {
        return DeviceManager.isFullyConnected()
    }
    
    fun isSamsungTV(): Boolean {
        return DeviceManager.isSamsungTV()
    }
    
    fun isLGTV(): Boolean {
        return DeviceManager.isLGTV()
    }
    
    fun connectRemote() {
        DeviceManager.connectRemote()
    }
    
//    fun disconnectRemote() {
//        DeviceManager.disconnectRemote()
//    }
}
