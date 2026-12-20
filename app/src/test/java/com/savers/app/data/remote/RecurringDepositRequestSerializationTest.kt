package com.savers.app.data.remote

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class RecurringDepositRequestSerializationTest {

    @Test
    fun confirmRecurringDepositSerializesExplicitDepositTypeAndRequiredFieldsWithEncodeDefaultsFalse() {
        val json = ApiClientFactory.createJson()
        val request = ConfirmRecurringDepositRequest(
            id = "e2222222-2222-4222-8222-222222220010",
            type = "DEPOSIT",
            targetId = "d2222222-2222-4222-8222-222222220002",
            categoryId = "c2222222-2222-4222-8222-222222220004",
            recurringPlanId = "f2222222-2222-4222-8222-222222220001",
            amount = "500000.00",
            transactionDate = "2026-12-20T01:00:00Z",
            note = "Setoran berkala: RutinBulanan",
        )

        val encoded = json.encodeToString(request)
        val obj = json.parseToJsonElement(encoded).jsonObject

        assertEquals("e2222222-2222-4222-8222-222222220010", obj["id"]?.jsonPrimitive?.content)
        assertEquals("DEPOSIT", obj["type"]?.jsonPrimitive?.content)
        assertEquals("d2222222-2222-4222-8222-222222220002", obj["target_id"]?.jsonPrimitive?.content)
        assertEquals("c2222222-2222-4222-8222-222222220004", obj["category_id"]?.jsonPrimitive?.content)
        assertEquals("f2222222-2222-4222-8222-222222220001", obj["recurring_plan_id"]?.jsonPrimitive?.content)
        assertEquals("500000.00", obj["amount"]?.jsonPrimitive?.content)
        assertEquals("2026-12-20T01:00:00Z", obj["transaction_date"]?.jsonPrimitive?.content)
        assertEquals("Setoran berkala: RutinBulanan", obj["note"]?.jsonPrimitive?.content)
    }
}
