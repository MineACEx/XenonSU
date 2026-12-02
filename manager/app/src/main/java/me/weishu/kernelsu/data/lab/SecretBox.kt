package me.weishu.kernelsu.data.lab

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts API keys at rest with a key held in the Android Keystore.
 *
 * Root can read anything on this device, and nothing here changes that: a root process can ask
 * the Keystore daemon to decrypt just as this app does. What it does change is the case that
 * actually happens in practice — a backup, a shared preferences dump or a file manager showing
 * the key in plain sight. Without this, `cat` on the prefs XML prints the key verbatim.
 *
 * The Keystore key itself is generated on first use and never leaves the daemon: the app holds a
 * handle, not the material. If it is ever lost (factory reset, Keystore reset), decryption fails
 * and the caller treats that as "no key" rather than crashing.
 */
object SecretBox {

    private const val TAG = "SecretBox"
    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "xenonsu_lab_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128

    /** Prefix so an encrypted value is recognisable, and a plaintext one is not mistaken for it. */
    private const val PREFIX = "enc1:"

    private fun keyStore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

    private fun secretKey(): SecretKey {
        val store = keyStore()
        (store.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                // No user authentication requirement: the key is used while the app runs in the
                // background too, and a prompt for a preference read would be worse than useless.
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    /** Encrypts, returning a self-describing string. Empty input is stored as-is. */
    fun encrypt(plain: String): String {
        if (plain.isEmpty()) return ""
        return runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val iv = cipher.iv
            val body = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            val packed = ByteArray(iv.size + body.size)
            iv.copyInto(packed)
            body.copyInto(packed, iv.size)
            PREFIX + Base64.encodeToString(packed, Base64.NO_WRAP)
        }.getOrElse {
            // Storing the key in the clear is worse than storing nothing: the caller then sees an
            // empty key and asks the user to re-enter it, instead of silently weakening the app.
            Log.e(TAG, "encrypt failed, key not stored", it)
            ""
        }
    }

    /**
     * Decrypts a stored value.
     *
     * Returns null when the value cannot be read: a rotated Keystore key, a different device, or a
     * value that was never encrypted. Callers treat null as "the user must enter it again".
     */
    fun decrypt(stored: String): String? {
        if (stored.isEmpty()) return ""
        if (!stored.startsWith(PREFIX)) {
            // Written before this existed. Readable, and re-encrypted on the next write.
            return stored
        }
        return runCatching {
            val packed = Base64.decode(stored.removePrefix(PREFIX), Base64.NO_WRAP)
            if (packed.size <= IV_BYTES) return null
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey(),
                GCMParameterSpec(TAG_BITS, packed, 0, IV_BYTES),
            )
            val body = cipher.doFinal(packed, IV_BYTES, packed.size - IV_BYTES)
            String(body, Charsets.UTF_8)
        }.getOrElse {
            Log.e(TAG, "decrypt failed", it)
            null
        }
    }
}
