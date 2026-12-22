package com.local.tamiltv.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class EpgSlot(
    val time: String,
    val title: String,
    val status: String // "past" | "live" | "upcoming"
)

data class Channel(
    val id: String,
    val channelNumber: Int,
    val name: String,
    val logoUrl: String,
    val streamUrl: String,
    val country: String,
    val countryCode: String,
    val language: String,
    val category: String,
    val resolution: String,
    val currentProgram: String,
    val nextProgram: String,
    val programProgressPercent: Int,
    val isGeoBlocked: Boolean = false
)

data class PlaylistSource(
    val id: String,
    val label: String,
    val kind: String, // "country" | "language"
    val code: String,
    val url: String
)

object PlaylistCatalog {
    val countrySources = listOf(
        PlaylistSource("country_in", "India (IN)", "country", "IN", "https://iptv-org.github.io/iptv/countries/in.m3u"),
        PlaylistSource("country_us", "United States (US)", "country", "US", "https://iptv-org.github.io/iptv/countries/us.m3u"),
        PlaylistSource("country_gb", "United Kingdom (UK)", "country", "GB", "https://iptv-org.github.io/iptv/countries/gb.m3u"),
        PlaylistSource("country_ae", "UAE (AE)", "country", "AE", "https://iptv-org.github.io/iptv/countries/ae.m3u"),
        PlaylistSource("country_de", "Germany (DE)", "country", "DE", "https://iptv-org.github.io/iptv/countries/de.m3u"),
        PlaylistSource("country_sg", "Singapore (SG)", "country", "SG", "https://iptv-org.github.io/iptv/countries/sg.m3u"),
        PlaylistSource("country_my", "Malaysia (MY)", "country", "MY", "https://iptv-org.github.io/iptv/countries/my.m3u"),
        PlaylistSource("country_lk", "Sri Lanka (LK)", "country", "LK", "https://iptv-org.github.io/iptv/countries/lk.m3u"),
        PlaylistSource("country_ca", "Canada (CA)", "country", "CA", "https://iptv-org.github.io/iptv/countries/ca.m3u"),
        PlaylistSource("country_au", "Australia (AU)", "country", "AU", "https://iptv-org.github.io/iptv/countries/au.m3u")
    )

    val languageSources = listOf(
        PlaylistSource("lang_tam", "Tamil", "language", "TAM", "https://iptv-org.github.io/iptv/languages/tam.m3u"),
        PlaylistSource("lang_hin", "Hindi", "language", "HIN", "https://iptv-org.github.io/iptv/languages/hin.m3u"),
        PlaylistSource("lang_eng", "English", "language", "ENG", "https://iptv-org.github.io/iptv/languages/eng.m3u"),
        PlaylistSource("lang_mal", "Malayalam", "language", "MAL", "https://iptv-org.github.io/iptv/languages/mal.m3u"),
        PlaylistSource("lang_tel", "Telugu", "language", "TEL", "https://iptv-org.github.io/iptv/languages/tel.m3u"),
        PlaylistSource("lang_kan", "Kannada", "language", "KAN", "https://iptv-org.github.io/iptv/languages/kan.m3u")
    )

    val allSources = countrySources + languageSources

    val categories = listOf(
        "All Channels",
        "Entertainment",
        "News",
        "Sports",
        "Movies",
        "Music",
        "Kids",
        "Favorites"
    )
}

object M3uRepository {
    private val logoRegex = Regex("""tvg-logo="([^"]*)"""")
    private val groupRegex = Regex("""group-title="([^"]*)"""")

    private fun normalizeCategory(rawGroup: String, name: String): String {
        val text = "$rawGroup $name".lowercase(Locale.ROOT)
        return when {
            listOf("news", "24/7", "cnn", "bbc", "ndtv", "polimer", "puthiya", "thanthi", "sun news").any { it in text } -> "News"
            listOf("sport", "cricket", "football", "espn", "star sports", "sony ten", "arena").any { it in text } -> "Sports"
            listOf("movie", "cinema", "film", "ktv", "b4u").any { it in text } -> "Movies"
            listOf("music", "mtv", "vh1", "isai", "9xm", "mastiii").any { it in text } -> "Music"
            listOf("kid", "cartoon", "nick", "disney", "pogo", "chutti", "hungama", "sonic").any { it in text } -> "Kids"
            listOf("devotional", "relig", "spiritual", "bhakti", "god", "sankara", "aastha", "peace").any { it in text } -> "Religious"
            listOf("entertain", "general", "tv", "sun ", "vijay", "zee", "colors", "sony", "jaya", "kalaignar", "star").any { it in text } -> "Entertainment"
            else -> "Other"
        }
    }

    suspend fun detectDefaultSourceId(): String = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("https://ipwho.is/").openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
            }
            val body = conn.inputStream.bufferedReader().readText()
            conn.disconnect()
            val code = JSONObject(body).optString("country_code", "IN").lowercase(Locale.ROOT)
            val candidate = "country_$code"
            if (PlaylistCatalog.allSources.any { it.id == candidate }) candidate else "country_in"
        } catch (_: Exception) {
            "country_in"
        }
    }

    suspend fun fetchPlaylist(source: PlaylistSource, customUrl: String = ""): List<Channel> =
        withContext(Dispatchers.IO) {
            val targetUrl = customUrl.ifBlank { source.url }
            val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12000
                readTimeout = 15000
                setRequestProperty("User-Agent", "AlaguCloudTV/8.0")
            }
            val lines = conn.inputStream.bufferedReader().readLines()
            conn.disconnect()

            val result = ArrayList<Channel>(256)
            var pendingMeta: String? = null
            var idx = 101

            for (rawLine in lines) {
                val line = rawLine.trim()
                if (line.isEmpty()) continue
                if (line.startsWith("#EXTINF")) {
                    pendingMeta = line
                } else if (!line.startsWith("#") && pendingMeta != null) {
                    val meta = pendingMeta
                    pendingMeta = null
                    val commaIdx = meta.lastIndexOf(',')
                    val rawTitle = if (commaIdx >= 0 && commaIdx + 1 < meta.length) {
                        meta.substring(commaIdx + 1).trim()
                    } else {
                        "Channel $idx"
                    }
                    val isGeo = "[geo-blocked]" in rawTitle.lowercase(Locale.ROOT)
                    val cleanTitle = rawTitle
                        .replace(Regex("""\[.*?]"""), "")
                        .replace(Regex("""\(1080p\)|\(720p\)|\(576p\)|\(480p\)""", RegexOption.IGNORE_CASE), "")
                        .trim()
                        .ifEmpty { "Channel $idx" }
                    val resolution = when {
                        "4k" in rawTitle.lowercase(Locale.ROOT) -> "4K ULTRA HD"
                        "1080" in rawTitle -> "1080p"
                        "720" in rawTitle -> "720p"
                        else -> "LIVE"
                    }
                    val logo = logoRegex.find(meta)?.groupValues?.getOrNull(1).orEmpty()
                    val group = groupRegex.find(meta)?.groupValues?.getOrNull(1).orEmpty()
                    val cat = normalizeCategory(group, cleanTitle)
                    val progress = 25 + ((idx * 17) % 65)

                    result.add(
                        Channel(
                            id = "${source.id}_${idx}_${cleanTitle.hashCode()}",
                            channelNumber = idx,
                            name = cleanTitle,
                            logoUrl = logo,
                            streamUrl = line,
                            country = source.label,
                            countryCode = source.code,
                            language = if (source.kind == "language") source.label else "Live",
                            category = cat,
                            resolution = resolution,
                            currentProgram = "$cleanTitle Live Broadcast",
                            nextProgram = "$cleanTitle Evening Feature",
                            programProgressPercent = progress,
                            isGeoBlocked = isGeo
                        )
                    )
                    idx++
                }
            }
            result
        }

    fun buildEpgForChannel(ch: Channel): List<EpgSlot> = listOf(
        EpgSlot("06:00 PM", "${ch.category} Primetime Highlights", "past"),
        EpgSlot("07:30 PM", ch.currentProgram, "live"),
        EpgSlot("09:00 PM", ch.nextProgram, "upcoming"),
        EpgSlot("10:30 PM", "${ch.name} Late Night Live", "upcoming")
    )
}
