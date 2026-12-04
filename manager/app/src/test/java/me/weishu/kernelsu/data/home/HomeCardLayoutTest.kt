package me.weishu.kernelsu.data.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeCardLayoutTest {

    @Test
    fun nullOrBlankDecodesToDefaultCards() {
        assertEquals(HomeCardLayout.DEFAULT_CARDS, HomeCardLayout.decode(null))
        assertEquals(HomeCardLayout.DEFAULT_CARDS, HomeCardLayout.decode("   "))
    }

    @Test
    fun emptyListRoundTripsThroughSentinelWithoutResettingToDefault() {
        val encoded = HomeCardLayout.encode(emptyList())
        assertEquals(HomeCardLayout.EMPTY_SENTINEL, encoded)
        assertTrue(HomeCardLayout.decode(encoded).isEmpty())
    }

    @Test
    fun deduplicatesMigratesLegacyStatsAndIgnoresUnknownIds() {
        val decoded = HomeCardLayout.decode(
            "status:t,stats,unknown_id,quick_tools,status:w,kernel_features:c"
        )
        assertEquals(
            listOf(
                HomeCardEntry(HomeCardType.STATUS, HomeCardSize.TALL_SQUARE),
                HomeCardEntry(HomeCardType.SUPERUSER_COUNT, HomeCardSize.COMPACT),
                HomeCardEntry(HomeCardType.MODULE_COUNT, HomeCardSize.COMPACT),
                HomeCardEntry(HomeCardType.QUICK_TOOLS, HomeCardSize.WIDE),
                HomeCardEntry(HomeCardType.KERNEL_FEATURES, HomeCardSize.COMPACT),
            ),
            decoded,
        )
    }

    @Test
    fun removeAddMoveResizeAndToggleWorkSafely() {
        var cards = HomeCardLayout.DEFAULT_CARDS
        assertEquals(21, HomeCardType.entries.size)
        assertEquals(listOf(HomeCardSize.WIDE), HomeCardType.SECURITY_INFO.supportedSizes)

        cards = HomeCardLayout.remove(cards, HomeCardType.STATUS)
        assertTrue(cards.none { it.type == HomeCardType.STATUS })

        val available = HomeCardLayout.availableToAdd(cards)
        assertTrue(HomeCardType.STATUS in available)
        assertTrue(HomeCardType.QUICK_TOOLS in available)
        assertTrue(HomeCardType.KERNEL_FEATURES in available)
        assertTrue(HomeCardType.STORAGE_MEMORY in available)
        assertTrue(HomeCardType.BATTERY_THERMAL in available)
        assertTrue(HomeCardType.MODULE_OVERVIEW in available)
        assertTrue(HomeCardType.BOOT_SLOT_INFO in available)
        assertTrue(HomeCardType.QUICK_REBOOT in available)

        cards = HomeCardLayout.add(cards, HomeCardType.STATUS)
        assertEquals(HomeCardEntry(HomeCardType.STATUS, HomeCardSize.WIDE), cards.last())

        // Toggle STATUS across all 4 freeform sizes (WIDE -> TALL_SQUARE -> COMPACT -> LARGE -> WIDE)
        // and verify encode/decode round-trip at every step.
        cards = HomeCardLayout.toggleSize(cards, HomeCardType.STATUS)
        assertEquals(HomeCardSize.TALL_SQUARE, cards.first { it.type == HomeCardType.STATUS }.size)
        assertEquals(cards, HomeCardLayout.decode(HomeCardLayout.encode(cards)))

        cards = HomeCardLayout.toggleSize(cards, HomeCardType.STATUS)
        assertEquals(HomeCardSize.COMPACT, cards.first { it.type == HomeCardType.STATUS }.size)
        assertEquals(cards, HomeCardLayout.decode(HomeCardLayout.encode(cards)))

        cards = HomeCardLayout.toggleSize(cards, HomeCardType.STATUS)
        assertEquals(HomeCardSize.LARGE, cards.first { it.type == HomeCardType.STATUS }.size)
        assertEquals(cards, HomeCardLayout.decode(HomeCardLayout.encode(cards)))

        cards = HomeCardLayout.resize(cards, HomeCardType.STATUS, HomeCardSize.TALL_SQUARE)
        assertEquals(HomeCardSize.TALL_SQUARE, cards.first { it.type == HomeCardType.STATUS }.size)

        // Unsupported size normalizes back to defaultSize.
        cards = HomeCardLayout.resize(cards, HomeCardType.DEVICE_INFO, HomeCardSize.COMPACT)
        assertEquals(HomeCardSize.WIDE, cards.first { it.type == HomeCardType.DEVICE_INFO }.size)

        val moved = HomeCardLayout.move(cards, cards.lastIndex, 0)
        assertEquals(HomeCardType.STATUS, moved.first().type)

        // Out-of-bounds move is a safe no-op.
        assertEquals(moved, HomeCardLayout.move(moved, -1, 2))
        assertEquals(moved, HomeCardLayout.move(moved, 0, 99))
    }

    @Test
    fun gridSolverPacksClassicKsuBentoAndCompactPairs() {
        val classic = listOf(
            HomeCardEntry(HomeCardType.STATUS, HomeCardSize.TALL_SQUARE),
            HomeCardEntry(HomeCardType.SUPERUSER_COUNT, HomeCardSize.COMPACT),
            HomeCardEntry(HomeCardType.MODULE_COUNT, HomeCardSize.COMPACT),
            HomeCardEntry(HomeCardType.STORAGE_MEMORY, HomeCardSize.COMPACT),
            HomeCardEntry(HomeCardType.BATTERY_THERMAL, HomeCardSize.COMPACT),
            HomeCardEntry(HomeCardType.DEVICE_INFO, HomeCardSize.WIDE),
        )
        val blocks = HomeGridSolver.pack(classic)
        assertEquals(3, blocks.size)
        assertEquals(
            HomeGridBlock.BentoTallLeft(
                tall = classic[0],
                rightTop = classic[1],
                rightBottom = classic[2],
            ),
            blocks[0],
        )
        assertEquals(
            HomeGridBlock.HalfRow(left = classic[3], right = classic[4]),
            blocks[1],
        )
        assertEquals(HomeGridBlock.FullRow(classic[5]), blocks[2])

        // 2x2 LARGE card occupies a full row cleanly.
        val largeBlocks = HomeGridSolver.pack(
            listOf(
                HomeCardEntry(HomeCardType.STATUS, HomeCardSize.LARGE),
                HomeCardEntry(HomeCardType.SUPERUSER_COUNT, HomeCardSize.COMPACT),
            )
        )
        assertEquals(2, largeBlocks.size)
        assertEquals(HomeGridBlock.FullRow(HomeCardEntry(HomeCardType.STATUS, HomeCardSize.LARGE)), largeBlocks[0])
        assertEquals(
            HomeGridBlock.HalfRow(HomeCardEntry(HomeCardType.SUPERUSER_COUNT, HomeCardSize.COMPACT), null),
            largeBlocks[1],
        )
    }

    @Test
    fun customCardsCodecRoundTripsAndAllocatesFreeSlots() {
        val spec = CustomHomeCardSpec(
            slotId = HomeCardType.CUSTOM_1.id,
            title = "Kernel Release",
            subtitle = "Tap to check",
            style = CustomCardStyle.ACCENT_HERO,
            iconId = "shield",
            action = CustomCardAction.RUN_SHELL,
            shellCommand = "uname -r",
        )
        val encoded = CustomHomeCardsCodec.encode(mapOf(spec.slotId to spec))
        val decoded = CustomHomeCardsCodec.decode(encoded)
        assertEquals(spec, decoded[spec.slotId])

        assertEquals(HomeCardType.CUSTOM_1, HomeCardLayout.nextFreeCustomSlot(HomeCardLayout.DEFAULT_CARDS))
        val withFirst = HomeCardLayout.addWithSize(HomeCardLayout.DEFAULT_CARDS, HomeCardType.CUSTOM_1, HomeCardSize.LARGE)
        assertEquals(HomeCardType.CUSTOM_2, HomeCardLayout.nextFreeCustomSlot(withFirst))
        assertTrue(HomeCardLayout.availableToAdd(HomeCardLayout.DEFAULT_CARDS).none { it.isCustom })
    }
}
