package com.savers.app.data.remote

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetApiSerializationTest {
    private val json = ApiClientFactory.createJson()

    @Test
    fun `BudgetMutationRequest serializes snake_case fields and alert_rules`() {
        val request = BudgetMutationRequest(
            categoryId = "c0000000-0000-4000-8000-000000000002",
            periodMonth = 12,
            periodYear = 2026,
            limitAmount = "500000.00",
            alertRules = BudgetAlertRulesInputDto(warningPercent = 80.0, criticalPercent = 100.0),
        )
        val encoded = json.encodeToString(request)
        assertTrue(encoded.contains("\"category_id\":\"c0000000-0000-4000-8000-000000000002\""))
        assertTrue(encoded.contains("\"period_month\":12"))
        assertTrue(encoded.contains("\"period_year\":2026"))
        assertTrue(encoded.contains("\"limit_amount\":\"500000.00\""))
        assertTrue(encoded.contains("\"warning_percent\":80.0"))
        assertTrue(encoded.contains("\"critical_percent\":100.0"))
    }

    @Test
    fun `DashboardDto decodes PRO budget_summary and STANDARD null budget_summary`() {
        val proJson = """
            {
              "data": {
                "as_of": "2026-12-20",
                "timezone": "Asia/Jakarta",
                "savings_total": "1000000.00",
                "monthly_deposit_total": "200000.00",
                "monthly_income_total": "5000000.00",
                "monthly_expense_total": "550000.00",
                "monthly_net_cash_flow": "4450000.00",
                "priority_target": null,
                "budget_summary": {
                  "period_month": 12,
                  "period_year": 2026,
                  "budget_count": 1,
                  "total_limit": "500000.00",
                  "total_spent": "550000.00",
                  "total_remaining": "-50000.00",
                  "usage_percent": 110.0,
                  "warning_count": 0,
                  "critical_count": 1,
                  "items": [
                    {
                      "id": "b1111111-1111-4111-8111-111111110001",
                      "category_id": "c0000000-0000-4000-8000-000000000002",
                      "category_name": "Makanan",
                      "category_color_hex": "#DC2626",
                      "limit_amount": "500000.00",
                      "spent_amount": "550000.00",
                      "remaining_amount": "-50000.00",
                      "usage_percent": 110.0,
                      "alert_status": "CRITICAL"
                    }
                  ]
                }
              }
            }
        """.trimIndent()

        val decodedPro = json.decodeFromString<ApiEnvelope<DashboardDto>>(proJson).data
        assertNotNull(decodedPro.budgetSummary)
        assertEquals(1, decodedPro.budgetSummary?.criticalCount)
        assertEquals("-50000.00", decodedPro.budgetSummary?.totalRemaining)
        assertEquals("CRITICAL", decodedPro.budgetSummary?.items?.first()?.alertStatus)

        val stdJson = """
            {
              "data": {
                "as_of": "2026-12-20",
                "timezone": "Asia/Jakarta",
                "savings_total": "0.00",
                "monthly_deposit_total": "0.00",
                "monthly_income_total": "0.00",
                "monthly_expense_total": "0.00",
                "monthly_net_cash_flow": "0.00",
                "priority_target": null,
                "budget_summary": null
              }
            }
        """.trimIndent()
        val decodedStd = json.decodeFromString<ApiEnvelope<DashboardDto>>(stdJson).data
        assertNull(decodedStd.budgetSummary)
    }
}
