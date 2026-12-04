package me.weishu.kernelsu.data.home

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import me.weishu.kernelsu.R

/**
 * Size variants for Home dashboard cards on a 2-column Bento grid.
 */
enum class HomeCardSize(val wire: String, val cols: Int, val rows: Int) {
    /** Half-width 1x1 compact card; two consecutive compact cards sit side-by-side. */
    COMPACT("c", cols = 1, rows = 1),

    /** Half-width 1x2 tall square card; up to two following compact cards stack on its right. */
    TALL_SQUARE("t", cols = 1, rows = 2),

    /** Full-width 2x1 card spanning both columns. */
    WIDE("w", cols = 2, rows = 1),

    /** Full-width 2x2 large hero card spanning both columns and double height. */
    LARGE("l", cols = 2, rows = 2);

    val badgeLabel: String get() = "${cols}×${rows}"

    companion object {
        fun fromWire(raw: String?): HomeCardSize? = entries.firstOrNull { it.wire == raw }
    }
}

/**
 * Every card that can appear on the Home dashboard.
 *
 * [id] is persisted in SharedPreferences and config backups; never rename an existing value.
 */
enum class HomeCardType(
    val id: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val summaryRes: Int,
    val defaultSize: HomeCardSize,
    val supportedSizes: List<HomeCardSize>,
) {
    STATUS(
        id = "status",
        titleRes = R.string.home_card_status,
        summaryRes = R.string.home_card_status_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(
            HomeCardSize.WIDE,
            HomeCardSize.TALL_SQUARE,
            HomeCardSize.COMPACT,
            HomeCardSize.LARGE,
        ),
    ),
    SUPERUSER_COUNT(
        id = "superuser_count",
        titleRes = R.string.home_card_superuser,
        summaryRes = R.string.home_card_superuser_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    MODULE_COUNT(
        id = "module_count",
        titleRes = R.string.home_card_module,
        summaryRes = R.string.home_card_module_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    DEVICE_INFO(
        id = "device_info",
        titleRes = R.string.home_card_device_info,
        summaryRes = R.string.home_card_device_info_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.WIDE),
    ),
    SECURITY_INFO(
        id = "security_info",
        titleRes = R.string.home_card_security_info,
        summaryRes = R.string.home_card_security_info_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.WIDE),
    ),
    SUPPORT_LINKS(
        id = "support_links",
        titleRes = R.string.home_card_support_links,
        summaryRes = R.string.home_card_support_links_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.WIDE),
    ),
    QUICK_TOOLS(
        id = "quick_tools",
        titleRes = R.string.home_card_quick_tools,
        summaryRes = R.string.home_card_quick_tools_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.WIDE),
    ),
    KERNEL_FEATURES(
        id = "kernel_features",
        titleRes = R.string.home_card_kernel_features,
        summaryRes = R.string.home_card_kernel_features_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    STORAGE_MEMORY(
        id = "storage_memory",
        titleRes = R.string.home_card_storage_memory,
        summaryRes = R.string.home_card_storage_memory_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    BATTERY_THERMAL(
        id = "battery_thermal",
        titleRes = R.string.home_card_battery_thermal,
        summaryRes = R.string.home_card_battery_thermal_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    MODULE_OVERVIEW(
        id = "module_overview",
        titleRes = R.string.home_card_module_overview,
        summaryRes = R.string.home_card_module_overview_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.WIDE),
    ),
    BOOT_SLOT_INFO(
        id = "boot_slot_info",
        titleRes = R.string.home_card_boot_slot_info,
        summaryRes = R.string.home_card_boot_slot_info_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    QUICK_REBOOT(
        id = "quick_reboot",
        titleRes = R.string.home_card_quick_reboot,
        summaryRes = R.string.home_card_quick_reboot_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.WIDE),
    ),
    UPTIME_LOAD(
        id = "uptime_load",
        titleRes = R.string.home_card_uptime_load,
        summaryRes = R.string.home_card_uptime_load_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    NETWORK_STATUS(
        id = "network_status",
        titleRes = R.string.home_card_network_status,
        summaryRes = R.string.home_card_network_status_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    PROFILE_SHORTCUTS(
        id = "profile_shortcuts",
        titleRes = R.string.home_card_profile_shortcuts,
        summaryRes = R.string.home_card_profile_shortcuts_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE),
    ),
    SYSTEM_BUILD(
        id = "system_build",
        titleRes = R.string.home_card_system_build,
        summaryRes = R.string.home_card_system_build_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.WIDE),
    ),
    CUSTOM_1(
        id = "custom_1",
        titleRes = R.string.home_card_custom,
        summaryRes = R.string.home_card_custom_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE, HomeCardSize.TALL_SQUARE, HomeCardSize.LARGE),
    ),
    CUSTOM_2(
        id = "custom_2",
        titleRes = R.string.home_card_custom,
        summaryRes = R.string.home_card_custom_summary,
        defaultSize = HomeCardSize.COMPACT,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE, HomeCardSize.TALL_SQUARE, HomeCardSize.LARGE),
    ),
    CUSTOM_3(
        id = "custom_3",
        titleRes = R.string.home_card_custom,
        summaryRes = R.string.home_card_custom_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE, HomeCardSize.TALL_SQUARE, HomeCardSize.LARGE),
    ),
    CUSTOM_4(
        id = "custom_4",
        titleRes = R.string.home_card_custom,
        summaryRes = R.string.home_card_custom_summary,
        defaultSize = HomeCardSize.WIDE,
        supportedSizes = listOf(HomeCardSize.COMPACT, HomeCardSize.WIDE, HomeCardSize.TALL_SQUARE, HomeCardSize.LARGE),
    );

    val isCustom: Boolean get() = id.startsWith("custom_")

    val isResizable: Boolean get() = supportedSizes.size > 1

    fun normalizeSize(size: HomeCardSize?): HomeCardSize =
        if (size != null && size in supportedSizes) size else defaultSize

    fun nextSize(current: HomeCardSize): HomeCardSize {
        if (supportedSizes.size <= 1) return defaultSize
        val idx = supportedSizes.indexOf(current)
        return supportedSizes[(idx + 1) % supportedSizes.size]
    }

    companion object {
        fun fromId(id: String): HomeCardType? = entries.firstOrNull { it.id == id }
    }
}

/** One placed card instance in the user's ordered Home layout. */
@Immutable
data class HomeCardEntry(
    val type: HomeCardType,
    val size: HomeCardSize = type.defaultSize,
)

/** One visual row/block produced by [HomeGridSolver.pack]. */
@Immutable
sealed interface HomeGridBlock {
    val key: String

    /** One full-width card spanning both columns. */
    @Immutable
    data class FullRow(val card: HomeCardEntry) : HomeGridBlock {
        override val key: String get() = "full_${card.type.id}"
    }

    /**
     * Classic KernelSU / Bento asymmetric block: a 1x2 tall-square card on the left paired with
     * up to two stacked 1x1 compact cards on the right.
     */
    @Immutable
    data class BentoTallLeft(
        val tall: HomeCardEntry,
        val rightTop: HomeCardEntry?,
        val rightBottom: HomeCardEntry?,
    ) : HomeGridBlock {
        override val key: String
            get() = "bento_${tall.type.id}_${rightTop?.type?.id.orEmpty()}_${rightBottom?.type?.id.orEmpty()}"
    }

    /** Two side-by-side 1x1 compact cards (or one compact card on the left when unpaired). */
    @Immutable
    data class HalfRow(
        val left: HomeCardEntry,
        val right: HomeCardEntry?,
    ) : HomeGridBlock {
        override val key: String
            get() = "half_${left.type.id}_${right?.type?.id.orEmpty()}"
    }
}

/** Packs an ordered list of [HomeCardEntry] into 2-column Bento rows cleanly. */
object HomeGridSolver {
    fun pack(entries: List<HomeCardEntry>): List<HomeGridBlock> {
        val out = mutableListOf<HomeGridBlock>()
        var i = 0
        while (i < entries.size) {
            val current = entries[i]
            when (current.size) {
                HomeCardSize.WIDE, HomeCardSize.LARGE -> {
                    out += HomeGridBlock.FullRow(current)
                    i++
                }

                HomeCardSize.TALL_SQUARE -> {
                    val rightTop = entries.getOrNull(i + 1)?.takeIf { it.size == HomeCardSize.COMPACT }
                    val rightBottom = if (rightTop != null) {
                        entries.getOrNull(i + 2)?.takeIf { it.size == HomeCardSize.COMPACT }
                    } else {
                        null
                    }
                    out += HomeGridBlock.BentoTallLeft(
                        tall = current,
                        rightTop = rightTop,
                        rightBottom = rightBottom,
                    )
                    i += 1 + (if (rightTop != null) 1 else 0) + (if (rightBottom != null) 1 else 0)
                }

                HomeCardSize.COMPACT -> {
                    val next = entries.getOrNull(i + 1)?.takeIf { it.size == HomeCardSize.COMPACT }
                    out += HomeGridBlock.HalfRow(left = current, right = next)
                    i += if (next != null) 2 else 1
                }
            }
        }
        return out
    }
}

/**
 * Serialization and list transforms for the user's editable Home card layout.
 */
object HomeCardLayout {
    const val PREF_KEY = "home_cards_layout"
    const val EMPTY_SENTINEL = "__empty__"

    val DEFAULT_CARDS: List<HomeCardEntry> = listOf(
        HomeCardEntry(HomeCardType.STATUS, HomeCardSize.WIDE),
        HomeCardEntry(HomeCardType.SUPERUSER_COUNT, HomeCardSize.COMPACT),
        HomeCardEntry(HomeCardType.MODULE_COUNT, HomeCardSize.COMPACT),
        HomeCardEntry(HomeCardType.DEVICE_INFO, HomeCardSize.WIDE),
        HomeCardEntry(HomeCardType.SECURITY_INFO, HomeCardSize.WIDE),
        HomeCardEntry(HomeCardType.SUPPORT_LINKS, HomeCardSize.WIDE),
    )

    fun encode(cards: List<HomeCardEntry>): String {
        val unique = cards.distinctBy { it.type }
        return if (unique.isEmpty()) {
            EMPTY_SENTINEL
        } else {
            unique.joinToString(",") { "${it.type.id}:${it.size.wire}" }
        }
    }

    fun decode(raw: String?): List<HomeCardEntry> {
        if (raw == null) return DEFAULT_CARDS
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return DEFAULT_CARDS
        if (trimmed == EMPTY_SENTINEL) return emptyList()

        val seen = HashSet<HomeCardType>()
        val parsed = mutableListOf<HomeCardEntry>()
        for (token in trimmed.split(',')) {
            val part = token.trim()
            if (part.isEmpty()) continue
            val id = part.substringBefore(':').trim()
            val sizeWire = part.substringAfter(':', "").trim().ifEmpty { null }
            // Migrate legacy combined "stats" token into independent Superuser + Module 1x1 cards.
            if (id == "stats") {
                if (seen.add(HomeCardType.SUPERUSER_COUNT)) {
                    parsed += HomeCardEntry(HomeCardType.SUPERUSER_COUNT, HomeCardSize.COMPACT)
                }
                if (seen.add(HomeCardType.MODULE_COUNT)) {
                    parsed += HomeCardEntry(HomeCardType.MODULE_COUNT, HomeCardSize.COMPACT)
                }
                continue
            }
            val type = HomeCardType.fromId(id) ?: continue
            if (seen.add(type)) {
                parsed += HomeCardEntry(type, type.normalizeSize(HomeCardSize.fromWire(sizeWire)))
            }
        }
        return if (parsed.isEmpty()) DEFAULT_CARDS else parsed
    }

    fun availableToAdd(current: List<HomeCardEntry>): List<HomeCardType> {
        val active = current.mapTo(HashSet()) { it.type }
        return HomeCardType.entries.filter { !it.isCustom && it !in active }
    }

    fun nextFreeCustomSlot(current: List<HomeCardEntry>): HomeCardType? {
        val active = current.mapTo(HashSet()) { it.type }
        return HomeCardType.entries.firstOrNull { it.isCustom && it !in active }
    }

    fun addWithSize(
        cards: List<HomeCardEntry>,
        card: HomeCardType,
        size: HomeCardSize,
        insertAtTop: Boolean = false,
    ): List<HomeCardEntry> =
        if (cards.any { it.type == card }) {
            resize(cards, card, size)
        } else {
            val entry = HomeCardEntry(card, card.normalizeSize(size))
            if (insertAtTop) listOf(entry) + cards else cards + entry
        }

    fun remove(cards: List<HomeCardEntry>, card: HomeCardType): List<HomeCardEntry> =
        cards.filterNot { it.type == card }

    fun add(cards: List<HomeCardEntry>, card: HomeCardType): List<HomeCardEntry> =
        if (cards.any { it.type == card }) cards else cards + HomeCardEntry(card, card.defaultSize)

    fun move(cards: List<HomeCardEntry>, fromIndex: Int, toIndex: Int): List<HomeCardEntry> {
        if (fromIndex == toIndex) return cards
        if (fromIndex !in cards.indices || toIndex !in cards.indices) return cards
        val mutable = cards.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        return mutable
    }

    fun resize(cards: List<HomeCardEntry>, card: HomeCardType, targetSize: HomeCardSize): List<HomeCardEntry> =
        cards.map { entry ->
            if (entry.type == card) entry.copy(size = card.normalizeSize(targetSize)) else entry
        }

    fun toggleSize(cards: List<HomeCardEntry>, card: HomeCardType): List<HomeCardEntry> =
        cards.map { entry ->
            if (entry.type == card) entry.copy(size = card.nextSize(entry.size)) else entry
        }
}

@Serializable
enum class CustomCardStyle {
    GLASS,
    ACCENT_HERO,
    METRIC,
    MINIMAL,
}

@Serializable
enum class CustomCardLayout {
    VERTICAL,
    HORIZONTAL,
    CENTERED,
    BADGE_CORNER,
}

@Serializable
enum class CustomCardAlign {
    START,
    CENTER,
    END,
}

@Serializable
enum class CustomCardAction {
    NONE,
    RUN_SHELL,
    OPEN_STEALTH,
    OPEN_LAB,
    OPEN_BACKUP,
    OPEN_SULOG,
}

@Immutable
@Serializable
data class CustomHomeCardSpec(
    val slotId: String,
    val title: String,
    val subtitle: String = "",
    val style: CustomCardStyle = CustomCardStyle.GLASS,
    val layout: CustomCardLayout = CustomCardLayout.VERTICAL,
    val align: CustomCardAlign = CustomCardAlign.START,
    val iconId: String = "terminal",
    val accentArgb: Long? = null,
    val action: CustomCardAction = CustomCardAction.NONE,
    val shellCommand: String = "",
)

object CustomHomeCardsCodec {
    const val PREF_KEY = "home_custom_cards_v1"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(specs: Map<String, CustomHomeCardSpec>): String =
        json.encodeToString(specs.values.toList())

    fun decode(raw: String?): Map<String, CustomHomeCardSpec> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            json.decodeFromString<List<CustomHomeCardSpec>>(raw)
                .associateBy { it.slotId }
        }.getOrDefault(emptyMap())
    }
}
