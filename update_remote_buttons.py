filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/RemoteActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

import re

# Power button
content = content.replace(
    'onClick = { if (isConnected) { powerControl?.powerOff(null) } else { showNoDeviceDialog = true } }',
    'onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_POWER) else powerControl?.powerOff(null) } else { showNoDeviceDialog = true } }'
)

# Volume Up
content = content.replace(
    'onClick = { if (isConnected) { volumeControl?.volumeUp(null) } else { showNoDeviceDialog = true } }',
    'onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_VOLUP) else volumeControl?.volumeUp(null) } else { showNoDeviceDialog = true } }'
)

# Volume Down
content = content.replace(
    'onClick = { if (isConnected) { volumeControl?.volumeDown(null) } else { showNoDeviceDialog = true } }',
    'onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_VOLDOWN) else volumeControl?.volumeDown(null) } else { showNoDeviceDialog = true } }'
)

# D-pad Up
content = content.replace(
    '.clickable { if (isConnected) { keyControl?.up(null) } else { showNoDeviceDialog = true } }',
    '.clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_UP) else keyControl?.up(null) } else { showNoDeviceDialog = true } }'
)

# D-pad Down
content = content.replace(
    '.clickable { if (isConnected) { keyControl?.down(null) } else { showNoDeviceDialog = true } }',
    '.clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_DOWN) else keyControl?.down(null) } else { showNoDeviceDialog = true } }'
)

# D-pad Left
content = content.replace(
    '.clickable { if (isConnected) { keyControl?.left(null) } else { showNoDeviceDialog = true } }',
    '.clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_LEFT) else keyControl?.left(null) } else { showNoDeviceDialog = true } }'
)

# D-pad Right
content = content.replace(
    '.clickable { if (isConnected) { keyControl?.right(null) } else { showNoDeviceDialog = true } }',
    '.clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_RIGHT) else keyControl?.right(null) } else { showNoDeviceDialog = true } }'
)

# OK button
content = content.replace(
    '.clickable { if (isConnected) { keyControl?.ok(null) } else { showNoDeviceDialog = true } }',
    '.clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_ENTER) else keyControl?.ok(null) } else { showNoDeviceDialog = true } }'
)

# Channel Up
content = content.replace(
    'onClick = { if (isConnected) { tvControl?.channelUp(null) } else { showNoDeviceDialog = true } }',
    'onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_CHUP) else tvControl?.channelUp(null) } else { showNoDeviceDialog = true } }'
)

# Channel Down
content = content.replace(
    'onClick = { if (isConnected) { tvControl?.channelDown(null) } else { showNoDeviceDialog = true } }',
    'onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_CHDOWN) else tvControl?.channelDown(null) } else { showNoDeviceDialog = true } }'
)

# Back button
content = content.replace(
    'onClick = { if (isConnected) { keyControl?.back(null) } else { showNoDeviceDialog = true } }',
    'onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_RETURN) else keyControl?.back(null) } else { showNoDeviceDialog = true } }'
)

# Home button
content = content.replace(
    'onClick = { if (isConnected) { keyControl?.home(null) } else { showNoDeviceDialog = true } }',
    'onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_HOME) else keyControl?.home(null) } else { showNoDeviceDialog = true } }'
)

# Mute button
content = content.replace(
    '''if (isConnected) {
                                isMuted = !isMuted
                                volumeControl?.setMute(isMuted, null)
                            } else {
                                showNoDeviceDialog = true
                            }''',
    '''if (isConnected) {
                                if (isSamsung) {
                                    samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_MUTE)
                                } else {
                                    isMuted = !isMuted
                                    volumeControl?.setMute(isMuted, null)
                                }
                            } else {
                                showNoDeviceDialog = true
                            }'''
)

# Source button (was empty, now add KEY_SOURCE for Samsung)
content = content.replace(
    '"file:///android_asset/svg/ic_source.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, \n                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }',
    '"file:///android_asset/svg/ic_source.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, \n                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_SOURCE) } else { showNoDeviceDialog = true } }'
)

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated all RemoteActivity button handlers for Samsung support")
