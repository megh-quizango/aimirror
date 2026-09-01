package com.screenmirror.remotetv.smartremotecontrol.presentation.connect


import android.content.Context
import android.net.wifi.WifiManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.connectsdk.device.ConnectableDevice
import com.connectsdk.discovery.DiscoveryManager
import com.connectsdk.discovery.DiscoveryManagerListener
import com.connectsdk.service.command.ServiceCommandError
import com.screenmirror.remotetv.smartremotecontrol.data.repository.DeviceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class ConnectUiState(
    val isSearching: Boolean = true,
    val hasSearchedOnce: Boolean = false,
    val devices: List<ConnectableDevice> = emptyList(),
    val connectedDevice: ConnectableDevice? = null
)

class ConnectViewModel(
    private val deviceRepository: DeviceRepository,
    context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConnectUiState(
        connectedDevice = deviceRepository.getCurrentDevice()
    ))
    val uiState: StateFlow<ConnectUiState> = _uiState.asStateFlow()

    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private val multicastLock = wifiManager.createMulticastLock("CastToTVMulticastLock")

    private val discoveryListener = object : DiscoveryManagerListener {
        override fun onDeviceAdded(manager: DiscoveryManager, device: ConnectableDevice) {
            val devices = manager.allDevices.values.toList()
            _uiState.update { it.copy(devices = devices) }
        }
        override fun onDeviceUpdated(manager: DiscoveryManager, device: ConnectableDevice) {
            val devices = manager.allDevices.values.toList()
            _uiState.update { it.copy(devices = devices) }
        }
        override fun onDeviceRemoved(manager: DiscoveryManager, device: ConnectableDevice) {
            val devices = manager.allDevices.values.toList()
            _uiState.update { it.copy(devices = devices) }
        }
        override fun onDiscoveryFailed(manager: DiscoveryManager, error: ServiceCommandError) {
            stopSearch()
        }
    }

    init {
        startSearch()
    }

    fun startSearch() {
        if (_uiState.value.isSearching && _uiState.value.hasSearchedOnce) return
        
        _uiState.value = _uiState.value.copy(isSearching = true)
        
        viewModelScope.launch {
            try {
                if (!multicastLock.isHeld) multicastLock.acquire()
                val discoveryManager = DiscoveryManager.getInstance()
                discoveryManager.start()
                discoveryManager.addListener(discoveryListener)
                
                delay(10000.milliseconds) // Search for 10 seconds
                stopSearch()
            } catch (_: Exception) {
                stopSearch()
            }
        }
    }

    private fun stopSearch() {
        _uiState.value = _uiState.value.copy(isSearching = false, hasSearchedOnce = true)
        try {
            DiscoveryManager.getInstance().removeListener(discoveryListener)
            if (multicastLock.isHeld) multicastLock.release()
        } catch (_: Exception) { }
    }

    fun selectDevice(device: ConnectableDevice) {
        deviceRepository.setCurrentDevice(device)
        _uiState.value = _uiState.value.copy(connectedDevice = device)
        device.connect()
        deviceRepository.connectRemote() // Connects Samsung WebSocket if needed
    }

    override fun onCleared() {
//        super.onCleared()
        try {
            if (multicastLock.isHeld) multicastLock.release()
            DiscoveryManager.getInstance().removeListener(discoveryListener)
        } catch (_: Exception) { }
    }
}



