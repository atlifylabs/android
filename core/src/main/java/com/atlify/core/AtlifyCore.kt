package com.atlify.core

import android.content.Context
import android.graphics.Bitmap
import android.os.VibrationEffect
import android.os.VibratorManager
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

/** User-selectable appearance mode shared across all Atlify E-Ink and Android apps. */
enum class AtlifyAppearance(val key: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    fun resolveDark(systemIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemIsDark
        LIGHT -> false
        DARK -> true
    }

    fun next(): AtlifyAppearance = when (this) {
        SYSTEM -> LIGHT
        LIGHT -> DARK
        DARK -> SYSTEM
    }

    companion object {
        fun fromKey(raw: String?): AtlifyAppearance = when (raw?.trim()?.lowercase()) {
            "light" -> LIGHT
            "dark" -> DARK
            else -> SYSTEM
        }
    }
}

/** SharedPreferences persistence for [AtlifyAppearance]. */
object AtlifyAppearancePrefs {
    private const val PREFS = "atlify_appearance"
    private const val KEY = "mode"

    fun load(context: Context): AtlifyAppearance {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return AtlifyAppearance.fromKey(sp.getString(KEY, null))
    }

    fun save(context: Context, mode: AtlifyAppearance) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, mode.key)
            .apply()
    }
}

/** Semantic Atlify color palette tokens shared across E-Ink and standard Android UIs. */
object AtlifyColors {
    val InkBlack = Color(0xFF000000)
    val PaperWhite = Color(0xFFFFFFFF)

    // High-contrast E-Ink dark mode tokens
    val EinkDarkCanvas = Color(0xFF000000)
    val EinkDarkSurface = Color(0xFF141414)
    val EinkDarkInk = Color(0xFFFFFFFF)
    val EinkDarkMuted = Color(0xFFD4D4D8)

    // Quiet monochrome standard Android tokens matching atlify-gpui
    val DarkCanvas = Color(0xFF0A0A0A)
    val DarkSurface = Color(0xFF131313)
    val DarkBorder = Color(0xFF222222)
    val DarkForeground = Color(0xFFEDEDED)
    val DarkMuted = Color(0xFF8A8A8A)

    val LightCanvas = Color(0xFFFFFFFF)
    val LightSurface = Color(0xFFF3F3F6)
    val LightBorder = Color(0xFFE4E4E7)
    val LightForeground = Color(0xFF111111)
    val LightMuted = Color(0xFF71717A)

    val AccentBlue = Color(0xFF0070F3)
    val AccentGreen = Color(0xFF30A46C)
    val AccentAmber = Color(0xFFF5A623)
    val AccentRed = Color(0xFFE5484D)
}

/** Deterministic, zero-border high-contrast monochrome QR code generator for Iroh tickets. */
object QrCodeGenerator {
    fun encodeBitmap(content: String, sizePx: Int = 512): ImageBitmap? {
        if (content.isBlank() || sizePx <= 0) return null
        return runCatching {
            val hints = mapOf(EncodeHintType.MARGIN to 1)
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bmp = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
            for (y in 0 until matrix.height) {
                for (x in 0 until matrix.width) {
                    bmp.setPixel(x, y, if (matrix[x, y]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt())
                }
            }
            bmp.asImageBitmap()
        }.getOrNull()
    }
}

/**
 * Tactile haptic confirmations safe on Android 12 (API 31+) without using API 33+ VibrationAttributes.
 * One short buzz = confirmed; two short buzzes = rejected/error.
 */
object AtlifyHaptics {
    fun confirm(context: Context) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager ?: return
        vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(28L, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun error(context: Context) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager ?: return
        vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 35L, 70L, 35L), -1))
    }
}

/** PII-safe diagnostic logger that redacts Atlify relay tokens and pairing tickets before logcat. */
object AtlifyLog {
    private val secretRegex = Regex("""(?:atlify1?_|ab1_|skriv-pair:)[A-Za-z0-9_-]+""")

    fun redact(message: String): String = secretRegex.replace(message, "[REDACTED]")

    // Passing a Throwable directly to Log would print unredacted causes and suppressed errors.
    internal fun diagnostic(message: String, tr: Throwable?): String =
        redact(if (tr == null) message else message + "\n" + tr.stackTraceToString())

    fun i(tag: String, message: String) {
        Log.i(tag, redact(message))
    }

    fun w(tag: String, message: String, tr: Throwable? = null) {
        Log.w(tag, diagnostic(message, tr))
    }

    fun e(tag: String, message: String, tr: Throwable? = null) {
        Log.e(tag, diagnostic(message, tr))
    }
}
