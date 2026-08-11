package com.mandazo.kryptonx.util

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

/**
 * Basic local PIN protection for the Vault module.
 * NOTE: This is a lightweight local protection (SHA-256 hash + XOR obfuscation),
 * not a full cryptographic security solution. Do not store highly sensitive
 * data such as banking credentials here.
 */
object PinUtil {
    private const val PREFS = "kryptonx_vault_prefs"
    private const val KEY_PIN_HASH = "pin_hash"

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun hasPin(context: Context): Boolean = prefs(context).contains(KEY_PIN_HASH)

    fun setPin(context: Context, pin: String) {
        prefs(context).edit().putString(KEY_PIN_HASH, sha256(pin)).apply()
    }

    fun verifyPin(context: Context, pin: String): Boolean {
        return prefs(context).getString(KEY_PIN_HASH, null) == sha256(pin)
    }

    fun xorObfuscate(text: String, key: String): String {
        val out = StringBuilder()
        for (i in text.indices) {
            out.append((text[i].code xor key[i % key.length].code).toChar())
        }
        return android.util.Base64.encodeToString(out.toString().toByteArray(Charsets.ISO_8859_1), android.util.Base64.NO_WRAP)
    }

    fun xorDeobfuscate(cipher: String, key: String): String {
        return try {
            val raw = String(android.util.Base64.decode(cipher, android.util.Base64.NO_WRAP), Charsets.ISO_8859_1)
            val out = StringBuilder()
            for (i in raw.indices) {
                out.append((raw[i].code xor key[i % key.length].code).toChar())
            }
            out.toString()
        } catch (e: Exception) { "" }
    }
}
