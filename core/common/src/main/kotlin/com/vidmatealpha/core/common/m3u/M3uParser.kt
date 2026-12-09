package com.vidmatealpha.core.common.m3u

data class M3uChannel(
    val name: String,
    val group: String?,
    val url: String,
    val logoUrl: String? = null,
)

object M3uParser {

    fun parse(content: String): List<M3uChannel> {
        val channels = mutableListOf<M3uChannel>()
        var pendingName: String? = null
        var pendingGroup: String? = null
        var pendingLogo: String? = null

        content.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXTM3U", ignoreCase = true) -> Unit
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    pendingGroup = attribute(line, "group-title")
                    pendingLogo = attribute(line, "tvg-logo")
                    pendingName = line.substringAfterLast(',', "")
                        .trim()
                        .ifEmpty { null }
                }
                line.startsWith("#") -> Unit
                else -> {
                    channels += M3uChannel(
                        name = pendingName
                            ?: line.substringAfterLast('/').ifEmpty { "Channel ${channels.size + 1}" },
                        group = pendingGroup,
                        url = line,
                        logoUrl = pendingLogo,
                    )
                    pendingName = null
                    pendingGroup = null
                    pendingLogo = null
                }
            }
        }

        return channels
    }

    private fun attribute(line: String, key: String): String? {
        val regex = Regex("$key\\s*=\\s*\"([^\"]*)\"", RegexOption.IGNORE_CASE)
        return regex.find(line)?.groupValues?.getOrNull(1)
    }
}
