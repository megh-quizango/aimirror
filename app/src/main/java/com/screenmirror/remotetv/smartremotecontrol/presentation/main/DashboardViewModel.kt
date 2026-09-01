package com.screenmirror.remotetv.smartremotecontrol.presentation.dashboard


import com.screenmirror.remotetv.smartremotecontrol.R
import com.screenmirror.remotetv.smartremotecontrol.BaseActivity

import com.screenmirror.remotetv.smartremotecontrol.presentation.main.MainActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.media.MediaControlActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.connect.ConnectActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.remote.RemoteActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.settings.SettingsActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.settings.LanguageActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.settings.HowToUseActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.splash.SplashActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.splash.IntroActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.premium.PremiumActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.browser.YoutubeBrowserActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.browser.ScreenMirroringActivity
import com.screenmirror.remotetv.smartremotecontrol.PermissionActivity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.connectsdk.device.ConnectableDevice
import com.screenmirror.remotetv.smartremotecontrol.data.repository.DeviceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

data class DashboardUiState(
    val connectedDevice: ConnectableDevice? = null,
    val isConnected: Boolean = false
)

class DashboardViewModel(private val deviceRepository: DeviceRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        updateState()
        
        viewModelScope.launch {
            while (isActive) {
                delay(2.seconds)
                updateState()
            }
        }
    }

    fun updateState() {
        _uiState.value = _uiState.value.copy(
            connectedDevice = deviceRepository.getCurrentDevice(),
            isConnected = deviceRepository.isFullyConnected()
        )
    }
}



