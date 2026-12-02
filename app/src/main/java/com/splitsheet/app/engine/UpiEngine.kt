package com.splitsheet.app.engine

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.TransferSuggestion
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.math.abs

data class QrMatrix(val width: Int, val height: Int, val bits: BooleanArray) {
    operator fun get(x: Int, y: Int): Boolean = bits[y * width + x]
    override fun equals(other: Any?) = other is QrMatrix && width == other.width && height == other.height && bits.contentEquals(other.bits)
    override fun hashCode() = (31 * width + height) * 31 + bits.contentHashCode()
}

object UpiEngine {
    fun buildUpiUri(upiId: String, payeeName: String, amountMinor: Long, note: String = ""): String {
        val pa = upiId.trim()
        val pn = payeeName.trim()
        require(pa.isNotBlank() && '@' in pa) { "Invalid UPI ID" }
        require(pn.isNotBlank()) { "Payee name cannot be blank" }
        require(amountMinor > 0L) { "Amount must be positive" }

        val params = buildList {
            add("pa=${encode(pa)}")
            add("pn=${encode(pn)}")
            add("am=${formatPlain(amountMinor)}")
            add("cu=INR")
            if (note.isNotBlank()) add("tn=${encode(note.trim().take(50))}")
        }
        return "upi://pay?${params.joinToString("&")}"
    }

    fun formatWhatsAppSummary(
        ledgerName: String,
        transfers: List<TransferSuggestion>,
        members: Map<String, Member>,
        currency: CurrencyCode
    ): String = buildString {
        appendLine("*SplitSheet — $ledgerName*")
        if (transfers.isEmpty()) {
            append("All settled up!")
            return@buildString
        }
        appendLine()
        transfers.forEachIndexed { idx, t ->
            val from = members[t.fromMemberId]?.name ?: t.fromMemberId
            val payee = members[t.toMemberId]
            val to = payee?.name ?: t.toMemberId
            val upi = payee?.upiId?.takeIf { it.isNotBlank() }?.let { " (UPI: $it)" }.orEmpty()
            append("• $from → $to: *${currency.formatMinor(t.amountMinor)}*$upi")
            if (idx < transfers.lastIndex) appendLine()
        }
    }

    fun generateQrMatrix(content: String, sizePx: Int = 512): QrMatrix? {
        if (content.isBlank() || sizePx <= 0) return null
        return runCatching {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to StandardCharsets.UTF_8.name(),
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
                EncodeHintType.MARGIN to 1
            )
            val m = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bits = BooleanArray(m.width * m.height)
            for (y in 0 until m.height) {
                val off = y * m.width
                for (x in 0 until m.width) bits[off + x] = m[x, y]
            }
            QrMatrix(m.width, m.height, bits)
        }.getOrNull()
    }

    private fun encode(v: String): String = URLEncoder.encode(v, StandardCharsets.UTF_8.name()).replace("+", "%20")

    private fun formatPlain(minor: Long): String {
        val absVal = abs(minor)
        return "${absVal / 100}.${(absVal % 100).toString().padStart(2, '0')}"
    }
}
