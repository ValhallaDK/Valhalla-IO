package com.nuvio.app.features.livetv.ui

/** A provider category, keyed by the exact existing visibility preference. */
internal enum class PlaylistContentKind { LIVE, MOVIE, SERIES }

internal data class PlaylistContentCategory(
    val id: String,
    val kind: PlaylistContentKind,
    val title: String,
    val count: Int,
) {
    val key: String get() = "${kind.name}:$id"
    val country: String = playlistCategoryCountry(title)
}

internal const val UnknownPlaylistCountry = "OTHER"

/**
 * Provider labels are not a country database. Recognize conservative country tags, names and
 * the most common flag prefixes; leave unrecognized categories available under Other.
 */
internal val playlistCountryAliases = linkedMapOf(
    "DK" to listOf("DK", "DENMARK", "DANMARK", "DANISH", "🇩🇰"),
    "SE" to listOf("SE", "SWEDEN", "SVERIGE", "SWEDISH", "🇸🇪"),
    "NO" to listOf("NO", "NORWAY", "NORGE", "NORWEGIAN", "🇳🇴"),
    "FI" to listOf("FI", "FINLAND", "SUOMI", "FINNISH", "🇫🇮"),
    "IS" to listOf("IS", "ICELAND", "ISLAND", "🇮🇸"),
    "GB" to listOf("UK", "GB", "UNITED KINGDOM", "BRITAIN", "BRITISH", "🇬🇧"),
    "US" to listOf("US", "USA", "UNITED STATES", "AMERICAN", "🇺🇸"),
    "DE" to listOf("DE", "GERMANY", "DEUTSCHLAND", "TYSKLAND", "GERMAN", "🇩🇪"),
    "FR" to listOf("FR", "FRANCE", "FRANKRIG", "FRENCH", "🇫🇷"),
    "ES" to listOf("ES", "SPAIN", "ESPANA", "ESPAÑA", "SPANIEN", "SPANISH", "🇪🇸"),
    "IT" to listOf("IT", "ITALY", "ITALIA", "ITALIEN", "ITALIAN", "🇮🇹"),
    "NL" to listOf("NL", "NETHERLANDS", "HOLLAND", "DUTCH", "🇳🇱"),
    "BE" to listOf("BE", "BELGIUM", "BELGIEN", "🇧🇪"),
    "IE" to listOf("IE", "IRELAND", "IRLAND", "IRISH", "🇮🇪"),
    "CA" to listOf("CA", "CANADA", "CANADIAN", "🇨🇦"),
    "AU" to listOf("AU", "AUSTRALIA", "AUSTRALIEN", "🇦🇺"),
    "NZ" to listOf("NZ", "NEW ZEALAND", "🇳🇿"),
    "AT" to listOf("AT", "AUSTRIA", "ÖSTERREICH", "ØSTRIG", "🇦🇹"),
    "CH" to listOf("CH", "SWITZERLAND", "SCHWEIZ", "SCHWEIZ TV", "🇨🇭"),
    "PL" to listOf("PL", "POLAND", "POLSKA", "POLEN", "🇵🇱"),
    "PT" to listOf("PT", "PORTUGAL", "PORTUGUESE", "🇵🇹"),
    "GR" to listOf("GR", "GREECE", "GREEK", "GRÆKENLAND", "🇬🇷"),
    "TR" to listOf("TR", "TURKEY", "TÜRKİYE", "TURKIYE", "TYRKIET", "🇹🇷"),
    "RO" to listOf("RO", "ROMANIA", "RUMÆNIEN", "🇷🇴"),
    "BG" to listOf("BG", "BULGARIA", "BULGARIEN", "🇧🇬"),
    "HU" to listOf("HU", "HUNGARY", "UNGARN", "🇭🇺"),
    "CZ" to listOf("CZ", "CZECH", "CZECHIA", "TJEKKIET", "🇨🇿"),
    "SK" to listOf("SK", "SLOVAKIA", "SLOVAKIET", "🇸🇰"),
    "HR" to listOf("HR", "CROATIA", "KROATIEN", "🇭🇷"),
    "RS" to listOf("RS", "SERBIA", "SERBIEN", "🇷🇸"),
    "UA" to listOf("UA", "UKRAINE", "🇺🇦"),
    "RU" to listOf("RU", "RUSSIA", "RUSLAND", "🇷🇺"),
    "BR" to listOf("BR", "BRAZIL", "BRASIL", "BRASILIEN", "🇧🇷"),
    "MX" to listOf("MX", "MEXICO", "🇲🇽"),
    "AR" to listOf("AR", "ARGENTINA", "🇦🇷"),
    "ZA" to listOf("ZA", "SOUTH AFRICA", "SYDAFRIKA", "🇿🇦"),
    "IN" to listOf("IN", "INDIA", "INDIEN", "🇮🇳"),
    "JP" to listOf("JP", "JAPAN", "🇯🇵"),
    "KR" to listOf("KR", "SOUTH KOREA", "SYDKOREA", "🇰🇷"),
    "CN" to listOf("CN", "CHINA", "KINA", "🇨🇳"),
    "PK" to listOf("PK", "PAKISTAN", "🇵🇰"),
    "EG" to listOf("EG", "EGYPT", "EGYPTEN", "🇪🇬"),
    "MA" to listOf("MA", "MOROCCO", "MAROKKO", "🇲🇦"),
    "SA" to listOf("SA", "SAUDI ARABIA", "SAUDI-ARABIEN", "🇸🇦"),
    "AE" to listOf("AE", "UAE", "UNITED ARAB EMIRATES", "🇦🇪"),
    "IL" to listOf("IL", "ISRAEL", "🇮🇱"),
    "TH" to listOf("TH", "THAILAND", "🇹🇭"),
    "PH" to listOf("PH", "PHILIPPINES", "FILIPPINERNE", "🇵🇭"),
    "ID" to listOf("ID", "INDONESIA", "INDONESIEN", "🇮🇩"),
    "VN" to listOf("VN", "VIETNAM", "🇻🇳"),
    "LT" to listOf("LT", "LITHUANIA", "LITAUEN", "🇱🇹"),
    "LV" to listOf("LV", "LATVIA", "LETLAND", "🇱🇻"),
    "EE" to listOf("EE", "ESTONIA", "ESTLAND", "🇪🇪"),
)

/** Match prefixes only; short codes need a tag separator or an explicit country name. */
internal fun playlistCategoryCountry(title: String): String {
    val normalized = title.trim().trimStart(' ', '[', '(', '{', '|', '•', '*', '#').uppercase()
    for ((country, aliases) in playlistCountryAliases) {
        for (alias in aliases) {
            if (!normalized.startsWith(alias)) continue
            val tail = normalized.substring(alias.length)
            if (alias.length == 4 && alias[0].code in 0xD800..0xDBFF) return country
            if (tail.isEmpty()) return country
            val remaining = tail.trimStart()
            if (remaining.firstOrNull() in listOf('|', ':', '/', '-', '–', '—', ']', ')', '}', '•')) return country
            if (tail.firstOrNull()?.isWhitespace() == true && (alias.length > 3 ||
                    aliases.any { it.length > 3 && remaining.startsWith(it) })) return country
            // Common provider format "DK HD", "UK SPORT", "US MOVIES". Avoid ambiguous
            // short ordinary words (NO, IN, IT, IS, ID, BE) without an explicit separator.
            if (alias.length in 2..3 && alias !in setOf("NO", "IN", "IT", "IS", "ID", "BE", "AT") &&
                tail.firstOrNull()?.isWhitespace() == true) return country
        }
    }
    return UnknownPlaylistCountry
}

/** Choices outlive a partially loaded category list: country and global rules apply to later arrivals. */
internal data class PlaylistContentSelection(
    val defaultVisible: Boolean? = null,
    val countries: Map<String, Boolean> = emptyMap(),
    val categories: Map<String, Boolean> = emptyMap(),
) {
    fun isVisible(item: PlaylistContentCategory, originalVisible: Boolean): Boolean =
        categories[item.key] ?: countries[item.country] ?: defaultVisible ?: originalVisible

    fun all(visible: Boolean) = PlaylistContentSelection(defaultVisible = visible)

    fun country(code: String, visible: Boolean, loaded: List<PlaylistContentCategory>) = copy(
        countries = countries + (code to visible),
        categories = categories - loaded.filter { it.country == code }.map { it.key }.toSet(),
    )

    fun category(item: PlaylistContentCategory, visible: Boolean) =
        copy(categories = categories + (item.key to visible))
}

/**
 * Move the chosen groups to the first slots of this playlist/type, without moving any other
 * playlist's groups or disturbing the remaining categories' relative order. Include previously
 * unranked categories so the existing custom sort cannot insert them above a selected group.
 */
internal fun prioritizePlaylistGroups(
    currentOrder: List<String>,
    playlistIds: Set<String>,
    prioritized: List<String>,
): List<String> {
    val full = (currentOrder + playlistIds).distinct()
    val first = prioritized.filter { it in playlistIds }.distinct()
    if (first.isEmpty()) return currentOrder
    val firstSet = first.toHashSet()
    val ordered = (first + full.filter { it in playlistIds && it !in firstSet }).iterator()
    return full.map { if (it in playlistIds) ordered.next() else it }
}

/** Swap two already-picked keys; all other types/items keep their own relative order. */
internal fun swapPlaylistPriority(keys: List<String>, first: String, second: String): List<String> {
    val i = keys.indexOf(first)
    val j = keys.indexOf(second)
    if (i < 0 || j < 0 || i == j) return keys
    return keys.toMutableList().apply { this[i] = second; this[j] = first }
}
