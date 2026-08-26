package com.screenmirror.remotetv.smartremotecontrol.presentation.remote





import androidx.lifecycle.ViewModel

import com.connectsdk.core.AppInfo
import com.connectsdk.device.ConnectableDevice

import com.screenmirror.remotetv.smartremotecontrol.data.repository.DeviceRepository
import com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController


import kotlinx.coroutines.flow.MutableStateFlow


data class RemoteUiState(
    val isConnected: Boolean = false,
    val isSamsung: Boolean = false,
    val isLG: Boolean = false,
    val device: ConnectableDevice? = null,
    val lgAppEntries: List<LGRemoteController.AppEntry> = emptyList(),
    val appsList: List<AppInfo> = emptyList(),
    val appsLoading: Boolean = false,
    val launchingAppText: String? = null,
    val isMuted: Boolean = false,
    val showNoDeviceDialog: Boolean = false
)

class RemoteViewModel(
    private val deviceRepository: DeviceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemoteUiState())
//    val uiState: StateFlow<RemoteUiState> = _uiState.asStateFlow()

    init {
        updateState()
    }

    fun updateState() {
        val connected = deviceRepository.isFullyConnected()
        val isSamsung = deviceRepository.isSamsungTV()
        val isLG = deviceRepository.isLGTV()
        
        _uiState.value = _uiState.value.copy(
            isConnected = connected,
            isSamsung = isSamsung,
            isLG = isLG,
            device = if (connected) deviceRepository.getCurrentDevice() else null
        )
    }

//    fun setNoDeviceDialog(show: Boolean) {
//        _uiState.value = _uiState.value.copy(showNoDeviceDialog = show)
//    }

//    fun fetchLgApps(lgRemote: LGRemoteController?) {
//        if (_uiState.value.isConnected && _uiState.value.isLG) {
//            lgRemote?.fetchAppList { entries ->
//                _uiState.value = _uiState.value.copy(lgAppEntries = entries)
//            }
//        }
//    }

//    fun fetchConnectSdkApps() {
//        if (_uiState.value.isConnected) {
//            _uiState.value = _uiState.value.copy(appsLoading = true)
//            val launcher = _uiState.value.device?.getCapability(Launcher::class.java)
//            launcher?.getAppList(object : Launcher.AppListListener {
//                override fun onSuccess(list: MutableList<AppInfo>?) {
//                    _uiState.value = _uiState.value.copy(appsList = list ?: emptyList(), appsLoading = false)
//                }
//                override fun onError(error: com.connectsdk.service.command.ServiceCommandError?) {
//                    _uiState.value = _uiState.value.copy(appsLoading = false)
//                }
//            })
//        }
//    }
//
//    fun launchApp(appName: String, appInfo: AppInfo?, samsungRemote: SamsungRemoteController, lgRemote: LGRemoteController?) {
//        if (!_uiState.value.isConnected) {
//            setNoDeviceDialog(true)
//            return
//        }
//
//        _uiState.value = _uiState.value.copy(launchingAppText = "Launching $appName...")
//        viewModelScope.launch {
//            delay(3000)
//            _uiState.value = _uiState.value.copy(launchingAppText = null)
//        }
//
//        if (_uiState.value.isSamsung) {
//            if (appInfo?.id != null) {
//                samsungRemote.launchApp(appInfo.id) { }
//            } else {
//                val ids = RemoteAppMapper.getSamsungAppIds(appName)
//                if (ids.isNotEmpty()) {
//                    fun tryLaunch(index: Int) {
//                        if (index >= ids.size) return
//                        samsungRemote.launchApp(ids[index]) { success ->
//                            if (!success) tryLaunch(index + 1)
//                        }
//                    }
//                    tryLaunch(0)
//                }
//            }
//        } else if (_uiState.value.isLG) {
//            val lgEntry = _uiState.value.lgAppEntries.find { RemoteAppMapper.isSameApp(it.title, appName) }
//            val appId = appInfo?.id ?: lgEntry?.id ?: RemoteAppMapper.getLgAppId(appName)
//            if (appId != null) {
//                lgRemote?.launchApp(appId) { }
//            }
//        } else {
//            val launcher = _uiState.value.device?.getCapability(Launcher::class.java)
//            if (launcher != null) {
//                if (appInfo != null) {
//                    launcher.launchAppWithInfo(appInfo, null)
//                } else {
//                    val appId = RemoteAppMapper.getLgAppId(appName) ?: appName
//                    launcher.launchApp(appId, null)
//                }
//            }
//        }
//    }
//
//    fun toggleMute(volumeControl: com.connectsdk.service.capability.VolumeControl?) {
//        val newMuted = !_uiState.value.isMuted
//        _uiState.value = _uiState.value.copy(isMuted = newMuted)
//        volumeControl?.setMute(newMuted, null)
//    }
}



