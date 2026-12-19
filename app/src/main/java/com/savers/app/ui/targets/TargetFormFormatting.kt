package com.savers.app.ui.targets

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val INDONESIAN_LOCALE: Locale = Locale.forLanguageTag("id-ID")
private val DISPLAY_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", INDONESIAN_LOCALE)

/**
 * Membersihkan input nominal menjadi digit + maksimal satu pemisah desimal (koma)
 * dengan batas 13 digit bulat dan 2 digit desimal (selaras NUMERIC(15,2), tanpa Double).
 */
fun sanitizeRupiahInput(raw: String): String {
    val normalized = raw.replace('.', ',')
    val intBuilder = StringBuilder()
    val fracBuilder = StringBuilder()
    var seenDecimal = false

    for (ch in normalized) {
        when {
            ch.isDigit() -> {
                if (!seenDecimal) {
                    if (intBuilder.length < 13) intBuilder.append(ch)
                } else {
                    if (fracBuilder.length < 2) fracBuilder.append(ch)
                }
            }
            ch == ',' && !seenDecimal -> {
                seenDecimal = true
            }
        }
    }

    val cleanedInt = intBuilder.toString().trimStart('0').ifEmpty {
        if (intBuilder.isNotEmpty()) "0" else ""
    }

    return when {
        seenDecimal && cleanedInt.isEmpty() -> "0,$fracBuilder"
        seenDecimal -> "$cleanedInt,$fracBuilder"
        else -> cleanedInt
    }
}

/**
 * Mengonversi nilai desimal dari API (mis. "4000000.00" atau "4000000.50") menjadi
 * bentuk edit yang nyaman tanpa trailing ".00" (mis. "4000000" atau "4000000,50").
 */
fun apiDecimalToInputText(apiDecimal: String): String {
    val trimmed = apiDecimal.trim()
    val parts = trimmed.split('.')
    val intPart = parts.getOrNull(0)?.filter(Char::isDigit).orEmpty()
    val fracPart = parts.getOrNull(1)?.filter(Char::isDigit).orEmpty().trimEnd('0')
    return if (fracPart.isEmpty()) intPart else "$intPart,$fracPart"
}

/**
 * VisualTransformation untuk menampilkan input nominal sebagai format Rupiah
 * (contoh: "3000000" -> "Rp3.000.000", "3000000,5" -> "Rp3.000.000,5") tanpa Double.
 */
class RupiahInputVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val commaIndex = raw.indexOf(',')
        val intPart = if (commaIndex >= 0) raw.substring(0, commaIndex) else raw
        val fracPart = if (commaIndex >= 0) raw.substring(commaIndex) else ""

        val formattedInt = buildString {
            for (i in intPart.indices) {
                if (i > 0 && (intPart.length - i) % 3 == 0) {
                    append('.')
                }
                append(intPart[i])
            }
        }

        val transformed = "Rp$formattedInt$fracPart"
        val origToTrans = IntArray(raw.length + 1)
        val transToOrig = IntArray(transformed.length + 1)

        var transIdx = 2 // Setelah prefix "Rp"
        for (i in intPart.indices) {
            if (i > 0 && (intPart.length - i) % 3 == 0) {
                transToOrig[transIdx] = i
                transIdx++
            }
            origToTrans[i] = transIdx
            transToOrig[transIdx] = i
            transIdx++
        }
        origToTrans[intPart.length] = transIdx
        transToOrig[transIdx] = intPart.length

        if (commaIndex >= 0) {
            for (j in fracPart.indices) {
                val origPos = commaIndex + j
                origToTrans[origPos] = transIdx
                transToOrig[transIdx] = origPos
                transIdx++
            }
            origToTrans[raw.length] = transformed.length
            transToOrig[transformed.length] = raw.length
        }

        transToOrig[0] = 0
        if (transToOrig.size > 1) transToOrig[1] = 0

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                origToTrans[offset.coerceIn(0, raw.length)]

            override fun transformedToOriginal(offset: Int): Int =
                transToOrig[offset.coerceIn(0, transformed.length)]
        }

        return TransformedText(AnnotatedString(transformed), offsetMapping)
    }
}

fun formatDisplayDateIndonesian(isoDate: String): String {
    val parsed = runCatching { LocalDate.parse(isoDate.trim()) }.getOrNull() ?: return isoDate
    return parsed.format(DISPLAY_DATE_FORMATTER)
}

fun localDateToUtcMillis(date: LocalDate): Long =
    date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun utcMillisToLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
