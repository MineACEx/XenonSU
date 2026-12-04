package me.weishu.kernelsu.data.stealth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StealthModelsTest {
    @Test
    fun parseRadarEvent_validLine() {
        val line = "42\t1733320000000000000\t10245\t8891\t56\t1\tcom.bank.app\t/data/adb/ksu"
        val ev = StealthRadarEvent.parse(line)
        assertNotNull(ev)
        assertEquals(42L, ev!!.seq)
        assertEquals(10245, ev.uid)
        assertEquals(8891, ev.pid)
        assertEquals("openat", ev.syscallName)
        assertEquals(StealthAction.PATH_BLOCKED, ev.action)
        assertEquals("com.bank.app", ev.comm)
        assertEquals("/data/adb/ksu", ev.path)
    }

    @Test
    fun parseRadarEvent_malformedReturnsNull() {
        assertNull(StealthRadarEvent.parse("bad-line"))
    }

    @Test
    fun pathValidator_rejectsDangerousRootsAndAcceptsSpecificPaths() {
        assertFalse(StealthPathValidator.isValid("/"))
        assertFalse(StealthPathValidator.isValid("/system"))
        assertFalse(StealthPathValidator.isValid("/data/data/"))
        assertFalse(StealthPathValidator.isValid("relative/path"))
        assertTrue(StealthPathValidator.isValid("/data/local/tmp/my_tool"))
        assertTrue(StealthPathValidator.isValid("/data/adb/modules/foo/"))
        assertEquals("/data/adb/modules/foo", StealthPathValidator.normalize("/data/adb/modules/foo/"))
    }

    @Test
    fun propShadowSanitizer_rewritesTargetPropertyAndSerialLength() {
        // Minimal synthetic Bionic prop_area with root -> "ro.boot.verifiedbootstate" = "orange"
        val buf = ByteArray(512)
        fun putU32(off: Int, v: Int) {
            buf[off] = (v and 0xFF).toByte()
            buf[off + 1] = ((v ushr 8) and 0xFF).toByte()
            buf[off + 2] = ((v ushr 16) and 0xFF).toByte()
            buf[off + 3] = ((v ushr 24) and 0xFF).toByte()
        }
        // Header magic at offset 8
        putU32(8, 0x504f5250)
        // Root prop_bt at data offset 0 (file offset 128)
        val name = "ro.boot.verifiedbootstate".toByteArray(Charsets.UTF_8)
        val propRel = 64
        putU32(128 + 0, name.size)
        putU32(128 + 4, propRel)
        name.copyInto(buf, 128 + 20)
        // prop_info at data offset 64 (file offset 192): serial = (6 << 24) | 2, value = "orange"
        putU32(128 + propRel, (6 shl 24) or 2)
        "orange".toByteArray(Charsets.UTF_8).copyInto(buf, 128 + propRel + 4)

        val patched = StealthPropShadowSanitizer.sanitizeInPlace(buf)
        assertEquals(1, patched)
        // New serial must have length 5 ("green") in top byte and preserve lower 24 bits (2)
        val newSerial = (buf[192].toInt() and 0xFF) or
            ((buf[193].toInt() and 0xFF) shl 8) or
            ((buf[194].toInt() and 0xFF) shl 16) or
            ((buf[195].toInt() and 0xFF) shl 24)
        assertEquals((5 shl 24) or 2, newSerial)
        assertEquals("green", String(buf, 196, 5, Charsets.UTF_8))
        assertEquals(0, buf[201].toInt())
    }
}
