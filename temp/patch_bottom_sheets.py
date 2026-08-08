import sys

filepath = 'c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/ui/components/BottomSheets.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add PreFilledApp data class and list to BottomSheets.kt
pre_filled_apps_code = """
data class PreFilledApp(val name: String, val iconRes: Int)

val preFilledApps = listOf(
    PreFilledApp("Netflix", R.drawable.app_netflix),
    PreFilledApp("YouTube", R.drawable.app_youtube),
    PreFilledApp("Amazon Prime Video", R.drawable.app_prime_video),
    PreFilledApp("Disney+", R.drawable.app_disney),
    PreFilledApp("Hulu", R.drawable.app_hulu),
    PreFilledApp("Spotify", R.drawable.app_spotify),
    PreFilledApp("HBO Max", R.drawable.app_hbo_max),
    PreFilledApp("Paramount+", R.drawable.app_paramount),
    PreFilledApp("Peacock", R.drawable.app_peacock),
    PreFilledApp("Plex", R.drawable.app_plex),
    PreFilledApp("Pluto", R.drawable.app_pluto),
    PreFilledApp("Tubi", R.drawable.app_tubi),
    PreFilledApp("Apple TV", R.drawable.app_apple_tv),
    PreFilledApp("Apple Music", R.drawable.app_apple_music),
    PreFilledApp("Discovery", R.drawable.app_discovery),
    PreFilledApp("Roku", R.drawable.app_roku),
    PreFilledApp("Sling", R.drawable.app_sling),
    PreFilledApp("Star", R.drawable.app_star),
    PreFilledApp("Browser", R.drawable.app_browser)
)

"""

if "data class PreFilledApp" not in content:
    content = content.replace("@OptIn(ExperimentalMaterial3Api::class)\n@Composable\nfun ApplicationsBottomSheet", pre_filled_apps_code + "@OptIn(ExperimentalMaterial3Api::class)\n@Composable\nfun ApplicationsBottomSheet")

# 2. Update ApplicationsBottomSheet signature and body
old_apps_sheet_sig = """fun ApplicationsBottomSheet(
    apps: List<AppInfo>,
    isLoading: Boolean,
    onDismissRequest: () -> Unit,
    onAppClick: (AppInfo) -> Unit
)"""
new_apps_sheet_sig = """fun ApplicationsBottomSheet(
    apps: List<AppInfo>,
    isLoading: Boolean,
    onDismissRequest: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppNameClick: (String) -> Unit
)"""
content = content.replace(old_apps_sheet_sig, new_apps_sheet_sig)

old_apps_sheet_body = """            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1E85FF))
                }
            } else if (apps.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("No applications found.", color = Color.White.copy(alpha = 0.7f), fontSize = 16.ssp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(apps) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .bounceClick { onAppClick(app) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2C2C35)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.name.take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 24.ssp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = app.name,
                                color = Color.White,
                                fontSize = 12.ssp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }"""

new_apps_sheet_body = """            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (apps.isNotEmpty()) {
                    items(apps) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .bounceClick { onAppClick(app) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2C2C35)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.name.take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 24.ssp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = app.name,
                                color = Color.White,
                                fontSize = 12.ssp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(preFilledApps) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .bounceClick { onAppNameClick(app.name) }
                        ) {
                            Image(
                                painter = painterResource(id = app.iconRes),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = app.name,
                                color = Color.White,
                                fontSize = 12.ssp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }"""

content = content.replace(old_apps_sheet_body, new_apps_sheet_body)

# 3. Add KeyboardBottomSheet
keyboard_sheet_code = """
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyboardBottomSheet(
    onDismissRequest: () -> Unit,
    onTextSubmit: (String) -> Unit
) {
    var text by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = Color(0xFF1E1F29),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Gray) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.sdp, vertical = 10.sdp)
                .padding(bottom = 30.sdp)
        ) {
            Text(
                text = stringResource(id = R.string.type ?: R.string.app_name).uppercase(),
                color = Color.White,
                fontSize = 18.ssp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(20.sdp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2C2C35))
                    .padding(8.sdp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        textColor = Color.White
                    ),
                    singleLine = true
                )
                
                Button(
                    onClick = { onTextSubmit(text) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E85FF)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("DONE", color = Color.White)
                }
            }
        }
    }
}
"""

if "fun KeyboardBottomSheet" not in content:
    content += keyboard_sheet_code

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print('Done BottomSheets.kt')
