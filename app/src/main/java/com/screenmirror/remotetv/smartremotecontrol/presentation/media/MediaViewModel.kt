package com.screenmirror.remotetv.smartremotecontrol.presentation.media




import androidx.lifecycle.ViewModel

import com.connectsdk.service.capability.MediaControl
import com.screenmirror.remotetv.smartremotecontrol.data.repository.DeviceRepository


//data class MediaUiState(
//    val imageList: List<String> = emptyList(),
//    val currentIndex: Int = -1,
//    val isSlideshowActive: Boolean = false,
//    val slideshowCountdown: Int = 7,
//    val currentMediaUrl: String = "",
//    val mediaControl: MediaControl? = null,
//    val isPlaying: Boolean = true,
//    val currentPosition: Long = 0L,
//    val duration: Long = 0L
//)

class MediaViewModel(
//    private val mediaRepository: MediaRepository,
    deviceRepository: DeviceRepository
) : ViewModel() {

//    private val _uiState = MutableStateFlow(MediaUiState())
//    val uiState: StateFlow<MediaUiState> = _uiState.asStateFlow()
//
    val device = deviceRepository.getCurrentDevice()

//    fun initMedia(mediaType: String, initialMediaUrl: String) {
//        _uiState.value = _uiState.value.copy(currentMediaUrl = initialMediaUrl)
//        if (mediaType == "image") {
//            viewModelScope.launch {
//                val images = mediaRepository.getAllImagesFromDevice()
//                val idx = images.indexOf(initialMediaUrl)
//                _uiState.value = _uiState.value.copy(
//                    imageList = images,
//                    currentIndex = if (idx != -1) idx else 0
//                )
//            }
//        }
//    }
//
//    fun setMediaControl(mediaControl: MediaControl?) {
//        _uiState.value = _uiState.value.copy(mediaControl = mediaControl)
//    }
//
//    fun setPlaying(isPlaying: Boolean) {
//        _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
//    }
//
//    fun setSlideshowActive(active: Boolean) {
//        _uiState.value = _uiState.value.copy(isSlideshowActive = active)
//    }
//
//    fun prevImage() {
//        val state = _uiState.value
//        if (state.imageList.isNotEmpty()) {
//            val nextIdx = if (state.currentIndex > 0) state.currentIndex - 1 else state.imageList.size - 1
//            _uiState.value = state.copy(
//                currentIndex = nextIdx,
//                currentMediaUrl = state.imageList[nextIdx]
//            )
//        }
//    }
//
//    fun nextImage() {
//        val state = _uiState.value
//        if (state.imageList.isNotEmpty()) {
//            val nextIdx = if (state.currentIndex < state.imageList.size - 1) state.currentIndex + 1 else 0
//            _uiState.value = state.copy(
//                currentIndex = nextIdx,
//                currentMediaUrl = state.imageList[nextIdx]
//            )
//        }
//    }
//
//    fun selectImage(index: Int, url: String) {
//        _uiState.value = _uiState.value.copy(currentIndex = index, currentMediaUrl = url)
//    }
//
//    fun setSlideshowCountdown(countdown: Int) {
//        _uiState.value = _uiState.value.copy(slideshowCountdown = countdown)
//    }
//
//    fun updatePlaybackState(position: Long, duration: Long) {
//        _uiState.value = _uiState.value.copy(currentPosition = position, duration = duration)
//    }
}



