package com.splitsheet.app.engine

import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.TransferSuggestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UpiEngineTest {
    @Test
    fun buildsProperlyEncodedUpiUri() {
        val uri = UpiEngine.buildUpiUri("riya@okaxis", "Riya Sharma", 62_050L, "Goa Trip")
        assertEquals("upi://pay?pa=riya%40okaxis&pn=Riya%20Sharma&am=620.50&cu=INR&tn=Goa%20Trip", uri)
    }

    @Test
    fun formatsWhatsAppAndGeneratesQr() {
        val m = mapOf("m1" to Member("m1", "l1", "Alex"), "m2" to Member("m2", "l1", "Riya", 1, "riya@okaxis"))
        val msg = UpiEngine.formatWhatsAppSummary("Goa Trip", listOf(TransferSuggestion("m1", "m2", 62_050L)), m, CurrencyCode.INR)
        assertEquals("*SplitSheet — Goa Trip*\n\n• Alex → Riya: *₹620.50* (UPI: riya@okaxis)", msg)
        assertNotNull(UpiEngine.generateQrMatrix("upi://pay?pa=riya@okaxis&pn=Riya&am=10.00&cu=INR", 128))
        assertNull(UpiEngine.generateQrMatrix("", 128))
    }
}
