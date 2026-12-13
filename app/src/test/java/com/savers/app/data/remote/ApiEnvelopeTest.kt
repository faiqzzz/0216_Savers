package com.savers.app.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class ApiEnvelopeTest {

    @Test
    fun decodeErrorEnvelope_matchesContractV04Structure() {
        val json = ApiClientFactory.createJson()
        val raw = """
            {
              "error": {
                "code": "VALIDATION_ERROR",
                "message": "Periksa kembali data yang dimasukkan.",
                "fields": {
                  "amount": "Nominal harus lebih besar dari 0."
                }
              }
            }
        """.trimIndent()

        val parsed = json.decodeFromString(ApiErrorPayload.serializer(), raw)

        assertEquals("VALIDATION_ERROR", parsed.error.code)
        assertEquals("Periksa kembali data yang dimasukkan.", parsed.error.message)
        assertEquals("Nominal harus lebih besar dari 0.", parsed.error.fields["amount"])
    }
}
