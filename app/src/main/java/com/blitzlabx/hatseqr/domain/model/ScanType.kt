package com.blitzlabx.hatseqr.domain.model

enum class ScanType {
    URL,
    EMAIL,
    PHONE,
    WIFI,
    GEO,
    TEXT
}

data class ParsedQrPayload(
    val rawValue: String,
    val displayValue: String,
    val scanType: ScanType,
    val launchTarget: String?
)

object QrPayloadParser {

    private val domainRegex = Regex(
        pattern = "^(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(?:[/?#].*)?$"
    )
    private val emailRegex = Regex(
        pattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    fun parse(raw: String): ParsedQrPayload {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> {
                ParsedQrPayload(
                    rawValue = trimmed,
                    displayValue = trimmed,
                    scanType = ScanType.URL,
                    launchTarget = trimmed
                )
            }

            trimmed.startsWith("www.", ignoreCase = true) ||
                looksLikeDomain(trimmed) -> {
                ParsedQrPayload(
                    rawValue = trimmed,
                    displayValue = trimmed,
                    scanType = ScanType.URL,
                    launchTarget = "https://$trimmed"
                )
            }

            trimmed.startsWith("mailto:", ignoreCase = true) -> {
                ParsedQrPayload(
                    rawValue = trimmed,
                    displayValue = trimmed.removePrefix("mailto:").removePrefix("MAILTO:"),
                    scanType = ScanType.EMAIL,
                    launchTarget = trimmed
                )
            }

            emailRegex.matches(trimmed) -> {
                ParsedQrPayload(
                    rawValue = trimmed,
                    displayValue = trimmed,
                    scanType = ScanType.EMAIL,
                    launchTarget = "mailto:$trimmed"
                )
            }

            trimmed.startsWith("tel:", ignoreCase = true) -> {
                ParsedQrPayload(
                    rawValue = trimmed,
                    displayValue = trimmed.removePrefix("tel:").removePrefix("TEL:"),
                    scanType = ScanType.PHONE,
                    launchTarget = trimmed
                )
            }

            trimmed.startsWith("WIFI:", ignoreCase = true) -> {
                val ssid = extractWifiField(trimmed, "S:")
                val pass = extractWifiField(trimmed, "P:")
                val display = buildString {
                    append(if (ssid.isNotBlank()) "Wi-Fi: $ssid" else trimmed)
                    if (pass.isNotBlank()) append(" (Pass: $pass)")
                }
                ParsedQrPayload(
                    rawValue = trimmed,
                    displayValue = display,
                    scanType = ScanType.WIFI,
                    launchTarget = null
                )
            }

            trimmed.startsWith("geo:", ignoreCase = true) -> {
                ParsedQrPayload(
                    rawValue = trimmed,
                    displayValue = trimmed.removePrefix("geo:").removePrefix("GEO:"),
                    scanType = ScanType.GEO,
                    launchTarget = trimmed
                )
            }

            else -> {
                ParsedQrPayload(
                    rawValue = trimmed,
                    displayValue = trimmed,
                    scanType = ScanType.TEXT,
                    launchTarget = null
                )
            }
        }
    }

    private fun looksLikeDomain(value: String): Boolean {
        if (value.contains(' ') || value.contains('\n')) return false
        return domainRegex.matches(value)
    }

    private fun extractWifiField(wifiString: String, prefix: String): String {
        val idx = wifiString.indexOf(prefix, ignoreCase = false)
        if (idx == -1) return ""
        val start = idx + prefix.length
        val end = wifiString.indexOf(';', startIndex = start)
        return if (end == -1) wifiString.substring(start) else wifiString.substring(start, end)
    }
}
