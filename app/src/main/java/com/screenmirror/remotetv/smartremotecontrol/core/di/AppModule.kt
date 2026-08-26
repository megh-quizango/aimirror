package com.screenmirror.remotetv.smartremotecontrol.core.di

import com.screenmirror.remotetv.smartremotecontrol.data.repository.DeviceRepository
import com.screenmirror.remotetv.smartremotecontrol.data.repository.MediaRepository
import com.screenmirror.remotetv.smartremotecontrol.presentation.dashboard.DashboardViewModel
import com.screenmirror.remotetv.smartremotecontrol.presentation.media.MediaViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { DeviceRepository() }
    single { MediaRepository(androidContext()) }
    
    viewModel { DashboardViewModel(get()) }
    viewModel { MediaViewModel(get()) }
    viewModel { com.screenmirror.remotetv.smartremotecontrol.presentation.connect.ConnectViewModel(get(), androidContext()) }
    viewModel { com.screenmirror.remotetv.smartremotecontrol.presentation.remote.RemoteViewModel(get()) }
}


