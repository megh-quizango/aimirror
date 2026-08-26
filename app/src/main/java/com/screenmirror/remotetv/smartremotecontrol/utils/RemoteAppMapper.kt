package com.screenmirror.remotetv.smartremotecontrol.utils

object RemoteAppMapper {

    // Common app IDs for Samsung Tizen TVs — ordered by newest firmware first
    private val samsungAppIds = mapOf(
        "Netflix" to listOf("3201907018807", "11101200001"),
        "YouTube" to listOf("111299001912"),
        "Prime Video" to listOf("3201512006785"),
        "Amazon Prime Video" to listOf("3201512006785"),
        "Disney+" to listOf("3201901017640", "3202009021709", "3202204027038"),
        "Hulu" to listOf("3201601007625"),
        "HBO Max" to listOf("3201907018807"),
        "Spotify" to listOf("3201606009684"),
        "Apple TV" to listOf("3201807016597"),
        "Peacock" to listOf("3201910019365")
    )

    // Common app IDs for LG WebOS TVs
    private val lgAppIds = mapOf(
        "Netflix" to "netflix",
        "YouTube" to "youtube.leanback.v4",
        "Prime Video" to "amazon",
        "Amazon Prime Video" to "amazon",
        "Disney+" to "com.disney.disneyplus-prod",
        "Hulu" to "hulu",
        "HBO Max" to "hbo.max",
        "Spotify" to "spotify-beehive",
        "Apple TV" to "com.apple.appletv",
        "Peacock" to "peacock"
    )

    /**
     * Known aliases mapping TV-reported names to our canonical pre-filled names.
     * Key = name as reported by the TV, Value = canonical name in preFilledApps.
     */
    private val nameAliases = mapOf(
        "prime video" to "Amazon Prime Video",
        "amazon" to "Amazon Prime Video",
        "amazon prime video" to "Amazon Prime Video",
        "amazon video" to "Amazon Prime Video",
        "disney+" to "Disney+",
        "disneyplus" to "Disney+",
        "disney plus" to "Disney+",
        "hbo max" to "HBO Max",
        "max" to "HBO Max",
        "apple tv+" to "Apple TV",
        "apple tv" to "Apple TV",
        "youtube" to "YouTube",
        "netflix" to "Netflix",
        "hulu" to "Hulu",
        "spotify" to "Spotify",
        "peacock" to "Peacock",
        "plex" to "Plex",
        "paramount+" to "Paramount+",
        "paramount plus" to "Paramount+",
        "pluto tv" to "Pluto",
        "pluto" to "Pluto",
        "tubi" to "Tubi",
        "tubi tv" to "Tubi",
        "discovery+" to "Discovery",
        "discovery" to "Discovery",
        "apple music" to "Apple Music",
        "sling tv" to "Sling",
        "sling" to "Sling"
    )

    /**
     * Returns a list of Samsung App IDs to try, ordered by most likely to succeed first.
     */
    fun getSamsungAppIds(appName: String): List<String> {
        return samsungAppIds[appName]
            ?: samsungAppIds[resolveCanonicalName(appName)]
            ?: emptyList()
    }

    /**
     * Returns a single Samsung App ID (first/best match) for backward compatibility.
     */
//    fun getSamsungAppId(appName: String): String? {
//        return getSamsungAppIds(appName).firstOrNull()
//    }

    fun getLgAppId(appName: String): String? {
        return lgAppIds[appName]
            ?: lgAppIds[resolveCanonicalName(appName)]
    }

    /**
     * Resolves a TV-reported app name to our canonical pre-filled name.
     * Returns the canonical name if found, otherwise the original name.
     */
    fun resolveCanonicalName(tvName: String): String {
        return nameAliases[tvName.lowercase().trim()] ?: tvName
    }

    /**
     * Checks if two app names refer to the same application.
     */
    fun isSameApp(name1: String, name2: String): Boolean {
        if (name1.equals(name2, ignoreCase = true)) return true
        val canonical1 = resolveCanonicalName(name1)
        val canonical2 = resolveCanonicalName(name2)
        return canonical1.equals(canonical2, ignoreCase = true)
    }
}
