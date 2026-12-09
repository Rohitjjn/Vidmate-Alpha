package com.vidmatealpha.core.common.util

object FileNameSanitizer {

    private val illegalCharacters = Regex("[\\\\/:*?\"<>|\\u0000-\\u001F]")
    private val whitespaceRun = Regex("\\s+")

    private val reservedWindowsNames = setOf(
        "CON", "PRN", "AUX", "NUL",
        "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
        "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9",
    )

    fun sanitize(input: String, fallback: String = "download"): String {
        var name = input
            .replace(whitespaceRun, " ")
            .replace(illegalCharacters, "_")
            .trim()
            .trimEnd('.')

        if (name.isEmpty() || name.all { it == '_' }) return fallback

        if (name.substringBefore('.').uppercase() in reservedWindowsNames) {
            name = "_$name"
        }

        if (name.length > MAX_LENGTH) {
            name = name.take(MAX_LENGTH).trimEnd('.')
        }

        return name.ifEmpty { fallback }
    }

    private const val MAX_LENGTH = 120
}
