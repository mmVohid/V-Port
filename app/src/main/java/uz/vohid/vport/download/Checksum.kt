package uz.vohid.vport.download

import java.io.File
import java.security.MessageDigest

/** Faylning SHA-256 qiymati (kichik harfli hex). */
internal fun sha256(file: File): String {
    val md = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            md.update(buf, 0, n)
        }
    }
    return md.digest().joinToString("") { "%02x".format(it) }
}

/** `SHA2-256SUMS` matnidan ("<hash>  <nom>" qatorlari) [name] faylining qiymati. */
internal fun checksumFor(sums: String, name: String): String? =
    sums.lineSequence()
        .map { it.trim().split(Regex("\\s+"), limit = 2) }
        .firstOrNull { it.size == 2 && it[1].removePrefix("*") == name }
        ?.first()
