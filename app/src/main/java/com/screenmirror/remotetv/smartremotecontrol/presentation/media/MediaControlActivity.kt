package com.screenmirror.remotetv.smartremotecontrol.presentation.media


import com.screenmirror.remotetv.smartremotecontrol.R
import com.screenmirror.remotetv.smartremotecontrol.BaseActivity

import com.screenmirror.remotetv.smartremotecontrol.presentation.remote.RemoteActivity

import android.content.Intent
import android.os.Bundle
import kotlinx.coroutines.isActive
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import com.connectsdk.core.MediaInfo
import com.connectsdk.service.capability.MediaControl
import com.connectsdk.service.capability.MediaPlayer
import com.connectsdk.device.ConnectableDevice
import com.screenmirror.remotetv.smartremotecontrol.manager.DeviceManager
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import kotlinx.coroutines.delay
import android.provider.MediaStore
import android.content.ContentUris
import androidx.compose.ui.text.intl.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

suspend fun getAllImagesFromDevice(context: android.content.Context): List<String> = withContext(Dispatchers.IO) {
    val imageList = mutableListOf<String>()
    val projection = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.DATE_ADDED
    )
    val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

    
    val queryArgs = android.os.Bundle().apply {
        putStringArray(android.content.ContentResolver.QUERY_ARG_SORT_COLUMNS, arrayOf(MediaStore.Images.Media.DATE_ADDED))
        putInt(android.content.ContentResolver.QUERY_ARG_SORT_DIRECTION, android.content.ContentResolver.QUERY_SORT_DIRECTION_DESCENDING)
        putInt(android.content.ContentResolver.QUERY_ARG_LIMIT, 150)
    }
    
    val cursor = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            queryArgs,
            null
        )
    } else {
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder + " LIMIT 150"
        )
    }
    
    cursor?.use { c ->
        val idColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
        while (c.moveToNext()) {
            val id = c.getLong(idColumn)
            val contentUri = ContentUris.withAppendedId(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                id
            )
            imageList.add(contentUri.toString())
        }
    }
    return@withContext imageList
}

private object MediaServerHolder {
    @Volatile
    private var server: com.screenmirror.remotetv.smartremotecontrol.service.LocalMediaServer? = null

    fun ensureStarted(context: android.content.Context) {
        if (server == null) {
            synchronized(this) {
                if (server == null) {
                    try {
                        val s = com.screenmirror.remotetv.smartremotecontrol.service.LocalMediaServer(context.applicationContext, 8081)
                        s.start()
                        server = s
                    } catch (_: Exception) {
                        // Port may already be in use
                    }
                }
            }
        }
    }
}

class MediaControlActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        
        val initialMediaUrl = intent.getStringExtra("media_url") ?: ""
        val mediaThumb = intent.getStringExtra("media_thumb")
        val mimeType = intent.getStringExtra("mime_type") ?: ""
        val mediaTitle = intent.getStringExtra("media_title") ?: "Unknown Media"
        val mediaType = intent.getStringExtra("media_type") ?: "video"

        setContent {
            CastToTVTheme {
                MediaControlScreen(
                    device = DeviceManager.currentDevice,
                    initialMediaUrl = initialMediaUrl,
                    mediaThumb = mediaThumb,
                    mimeType = mimeType,
                    mediaTitle = mediaTitle,
                    mediaType = mediaType
                )
            }
        }
    }
}

@Composable
fun MediaControlScreen(device: ConnectableDevice?, initialMediaUrl: String, mediaThumb: String?, mediaTitle: String, mimeType: String, mediaType: String) {
    val context = LocalContext.current
    var mediaControl by remember { mutableStateOf(device?.mediaControl) }
    
    // Playback state
    var isPlaying by remember { mutableStateOf(true) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    
    // Photos state
    var imageList by remember { mutableStateOf<List<String>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(-1) }
    var isSlideshowActive by remember { mutableStateOf(false) }
    var slideshowCountdown by remember { mutableIntStateOf(7) }
    var currentMediaUrl by remember { mutableStateOf(initialMediaUrl) }
    
//    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
//    val imageLoader = remember {
//        ImageLoader.Builder(context)
//            .components { add(SvgDecoder.Factory()) }
//            .build()
//    }

    // Fetch images if it's a photo
    LaunchedEffect(Unit) {
        if (mediaType == "image") {
            val images = getAllImagesFromDevice(context)
            imageList = images
            val idx = images.indexOf(initialMediaUrl)
            currentIndex = if (idx != -1) idx else 0
        }
    }

    // Launch media when screen starts or url changes
    LaunchedEffect(currentMediaUrl) {
        MediaServerHolder.ensureStarted(context)
        
        if (device != null) {
            val player = device.mediaPlayer
            if (player != null) {
                if (mediaType == "image") {
                    player.displayImage(currentMediaUrl, mimeType, mediaTitle, "CastToTV", null, object : MediaPlayer.LaunchListener {
                        override fun onSuccess(result: MediaPlayer.MediaLaunchObject?) {
                            mediaControl = result?.mediaControl ?: device.mediaControl
                        }
                        override fun onError(error: com.connectsdk.service.command.ServiceCommandError?) {
                            Log.e("MediaControl", "Error casting image: ${error?.message}")
                        }
                    })
                } else {
                    val mediaInfo = MediaInfo.Builder(currentMediaUrl, mimeType)
                        .setTitle(mediaTitle)
                        .setDescription("CastToTV")
                        .build()
                    player.playMedia(mediaInfo, false, object : MediaPlayer.LaunchListener {
                        override fun onSuccess(result: MediaPlayer.MediaLaunchObject?) {
                            mediaControl = result?.mediaControl ?: device.mediaControl
                            mediaControl?.play(null)
                            isPlaying = true
                        }
                        override fun onError(error: com.connectsdk.service.command.ServiceCommandError?) {
                            Log.e("MediaControl", "Error casting media: ${error?.message}")
                        }
                    })
                }
            }
        }
    }
    
    // Slideshow Logic
    LaunchedEffect(isSlideshowActive, currentIndex) {
        if (isSlideshowActive && imageList.isNotEmpty()) {
            for (i in 7 downTo 1) {
                slideshowCountdown = i
                delay(1000.milliseconds)
            }
            // Move to next image
            currentIndex = if (currentIndex < imageList.size - 1) currentIndex + 1 else 0
            currentMediaUrl = imageList[currentIndex]
        }
    }
    
    // Auto scroll carousel to selected item
    LaunchedEffect(currentIndex) {
        if (currentIndex >= 0 && imageList.isNotEmpty()) {
            listState.animateScrollToItem(currentIndex)
        }
    }

    // Periodically update position and duration
    LaunchedEffect(mediaControl) {
        while (isActive && mediaControl != null) {
            mediaControl?.getPosition(object : MediaControl.PositionListener {
                override fun onSuccess(position: Long) {
                    currentPosition = position
                }
                override fun onError(error: com.connectsdk.service.command.ServiceCommandError?) {}
            })
            mediaControl?.getDuration(object : MediaControl.DurationListener {
                override fun onSuccess(dur: Long) {
                    duration = dur
                }
                override fun onError(error: com.connectsdk.service.command.ServiceCommandError?) {}
            })
            delay(1000.milliseconds)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D1B32), Color(0xFF080D16))
                )
            )
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Back",
                    modifier = Modifier.clickable{ (context as BaseActivity).performBackPress() }
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (mediaType == "image") androidx.compose.ui.res.stringResource(R.string.dashboard_cast_photos) else if (mediaType == "youtube") androidx.compose.ui.res.stringResource(R.string.dashboard_cast_youtube) else androidx.compose.ui.res.stringResource(R.string.media_cast_video),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_cast),
                    contentDescription = "Connected",
                    tint = Color(0xFF1E85FF)
                )
            }

            // Preview Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (mediaType == "image") 0.6f else 1f)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (mediaType == "image") {
                    AsyncImage(
                        model = currentMediaUrl,
                        contentDescription = "Image Preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (!mediaThumb.isNullOrEmpty()) {
                    val imageLoader = remember {
                        ImageLoader.Builder(context)
                            .components { add(VideoFrameDecoder.Factory()) }
                            .build()
                    }
                    AsyncImage(
                        model = mediaThumb,
                        imageLoader = imageLoader,
                        contentDescription = "Media Thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    val previewRes = if (mediaType == "youtube") R.drawable.youtube else R.drawable.video
                    Image(
                        painter = painterResource(id = previewRes),
                        contentDescription = "Video Preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }

            // Carousel for Images
            if (mediaType == "image" && imageList.isNotEmpty()) {
                LazyRow(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.2f)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(imageList, key = { index, imgUrl -> imgUrl + index }) { index, imgUrl ->
                        val isSelected = index == currentIndex
                        AsyncImage(
                            model = imgUrl,
                            contentDescription = "Thumbnail",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) Color(0xFF1E85FF) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    currentIndex = index
                                    currentMediaUrl = imgUrl
                                }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Controls Area
            if (mediaType == "image") {
                ImageControls(
                    mediaControl = mediaControl,
                    isSlideshowActive = isSlideshowActive,
                    countdown = slideshowCountdown,
                    onPlayPause = { isSlideshowActive = !isSlideshowActive },
                    onPrev = {
                        if (imageList.isNotEmpty()) {
                            currentIndex = if (currentIndex > 0) currentIndex - 1 else imageList.size - 1
                            currentMediaUrl = imageList[currentIndex]
                        }
                    },
                    onNext = {
                        if (imageList.isNotEmpty()) {
                            currentIndex = if (currentIndex < imageList.size - 1) currentIndex + 1 else 0
                            currentMediaUrl = imageList[currentIndex]
                        }
                    }
                )
            } else {
                VideoControls(
                    mediaTitle = mediaTitle,
                    mediaControl = mediaControl,
                    isPlaying = isPlaying,
                    currentPosition = currentPosition,
                    duration = duration,
                    onPlayPause = {
                        if (isPlaying) {
                            mediaControl?.pause(null)
                            isPlaying = false
                        } else {
                            mediaControl?.play(null)
                            isPlaying = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ImageControls(
    mediaControl: MediaControl?,
    isSlideshowActive: Boolean,
    countdown: Int,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left side
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ControlButton(onClick = { mediaControl?.stop(null) }) {
                Image(painterResource(id = R.drawable.stop), contentDescription = "Stop", modifier = Modifier.size(32.dp))
            }
            ControlButton(onClick = onPrev) {
                Image(painterResource(id = R.drawable.previous), contentDescription = "Previous", modifier = Modifier.size(32.dp))
            }
        }
        
        // Play/Pause (Slideshow Toggle)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .clickable { onPlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painterResource(id = if (isSlideshowActive) R.drawable.pause else R.drawable.play), 
                    contentDescription = "Play", 
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("${countdown}s", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        
        // Right side
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ControlButton(onClick = onNext) {
                Image(painterResource(id = R.drawable.forward), contentDescription = "Next", modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.size(32.dp)) // Balances the Stop button on the left
        }
    }
}

@Composable
fun VideoControls(
    mediaTitle: String,
    mediaControl: MediaControl?,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    onPlayPause: () -> Unit
) {
    val context = LocalContext.current
    val volumeControl = DeviceManager.currentDevice?.volumeControl
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        // Stop, Add Queue, Remote
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TopControlButton(androidx.compose.ui.res.stringResource(R.string.media_stop), onClick = { mediaControl?.stop(null) }) { Image(painterResource(id = R.drawable.stop), contentDescription = "Stop", modifier = Modifier.size(28.dp)) }
            Spacer(modifier = Modifier.width(32.dp))
            TopControlButton(androidx.compose.ui.res.stringResource(R.string.media_add_queue), onClick = { }) { Image(painterResource(id = R.drawable.queue), contentDescription = "Add Queue", modifier = Modifier.size(28.dp)) }
            Spacer(modifier = Modifier.width(32.dp))
            TopControlButton(androidx.compose.ui.res.stringResource(R.string.dashboard_remote), onClick = {
                context.startActivity(Intent(context, RemoteActivity::class.java))
            }) {
                Image(painterResource(id = R.drawable.remotecontrol), contentDescription = "Remote", modifier = Modifier.size(28.dp))
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Volume Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E2838))
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.volumedown),
                contentDescription = "Volume Down",
                modifier = Modifier
                    .size(28.dp)
                    .clickable { volumeControl?.volumeDown(null) }
            )
            Spacer(modifier = Modifier.width(48.dp))
            Image(painterResource(id = R.drawable.mute), contentDescription = "Mute", modifier = Modifier.size(28.dp).clickable { volumeControl?.setMute(true, null) })
            Spacer(modifier = Modifier.width(48.dp))
            Image(
                painter = painterResource(id = R.drawable.volumeup),
                contentDescription = "Volume Up",
                modifier = Modifier
                    .size(28.dp)
                    .clickable { volumeControl?.volumeUp(null) }
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Playback Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E2838))
                .padding(16.dp)
        ) {
            Text(
                text = mediaTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                maxLines = 1
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Progress Bar (Simplified as Slider)
            val progress = if (duration > 0) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
            Slider(
                value = progress,
                onValueChange = { newProg -> 
                    val seekTo = (newProg * duration).toLong()
                    mediaControl?.seek(seekTo, null)
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF1E85FF),
                    activeTrackColor = Color(0xFF1E85FF)
                )
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatTime(currentPosition), fontSize = 12.sp, color = Color.LightGray)
                Text(formatTime(duration), fontSize = 12.sp, color = Color.LightGray)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Media Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(id = R.drawable.previous), contentDescription = "Previous", modifier = Modifier.size(28.dp).clickable { mediaControl?.previous(null) })
                Spacer(modifier = Modifier.width(24.dp))
                Image(painterResource(id = R.drawable.rewind), contentDescription = "Rewind", modifier = Modifier.size(28.dp).clickable { 
                    mediaControl?.seek(currentPosition - 15000, null)
                })
                Spacer(modifier = Modifier.width(24.dp))
                
                // Play/Pause
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.Transparent)
                        .clickable { onPlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painterResource(id = if (isPlaying) R.drawable.pause else R.drawable.play), 
                        contentDescription = "Play/Pause", 
                        modifier = Modifier.size(56.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(24.dp))
                Image(painterResource(id = R.drawable.fastforward), contentDescription = "Forward 15s", modifier = Modifier.size(28.dp).clickable { 
                    mediaControl?.seek(currentPosition + 15000, null)
                })
                Spacer(modifier = Modifier.width(24.dp))
                Image(painterResource(id = R.drawable.forward), contentDescription = "Next", modifier = Modifier.size(28.dp).clickable { mediaControl?.next(null) })
            }
        }
    }
}

@Composable
fun TopControlButton(label: String, onClick: () -> Unit, iconContent: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E2838)),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, color = Color.LightGray)
    }
}

@Composable
fun ControlButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

fun formatTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(locale = null,"%d:%02d", minutes, seconds)
}



