package com.savers.app.data.local

import com.savers.app.data.remote.ApiClientFactory
import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.ReportSummaryDto
import com.savers.app.data.remote.ReportSummaryMetricsDto
import com.savers.app.data.remote.ReportTargetBalanceDto
import com.savers.app.data.remote.ReportTransactionDto
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportLocalFormatTest {
    private val json = ApiClientFactory.createJson()

    @Test
    fun `ReportCsvFormatter neutralizes formula injection and escapes commas and quotes`() {
        assertEquals("'=SUM(A1:A2)", ReportCsvFormatter.sanitizeCell("=SUM(A1:A2)"))
        assertEquals("'+1+1", ReportCsvFormatter.sanitizeCell("+1+1"))
        assertEquals("'-cmd", ReportCsvFormatter.sanitizeCell("-cmd"))
        assertEquals("'@IMPORT", ReportCsvFormatter.sanitizeCell("@IMPORT"))
        assertEquals("\"Makan, \"\"Enak\"\"\"", ReportCsvFormatter.sanitizeCell("Makan, \"Enak\""))
        assertEquals("-50000.00", ReportCsvFormatter.sanitizeCell("-50000.00", isNumeric = true))
    }

    @Test
    fun `ReportCsvFormatter outputs summary, historical target balances, and sanitized transactions`() {
        val report = ReportSummaryDto(
            from = "2026-12-01",
            to = "2026-12-20",
            timezone = "Asia/Jakarta",
            summary = ReportSummaryMetricsDto(
                incomeTotal = "2000000.00",
                expenseTotal = "500000.00",
                netCashFlow = "1500000.00",
                depositTotal = "300000.00",
            ),
            transactions = listOf(
                ReportTransactionDto(
                    id = "tx-1",
                    type = "EXPENSE",
                    amount = "50000.00",
                    categoryId = "cat-1",
                    categoryName = "Makanan",
                    note = "=HYPERLINK(\"http://evil\")",
                    transactionDate = "2026-12-19T05:00:00Z",
                    createdAt = "2026-12-19T05:00:00Z",
                ),
            ),
            targetBalancesAsOfTo = listOf(
                ReportTargetBalanceDto(
                    targetId = "tgt-1",
                    title = "Dana Darurat",
                    balance = "300000.00",
                    targetAmount = "1000000.00",
                    status = "ACTIVE",
                ),
            ),
        )

        val csv = ReportCsvFormatter.format(report)
        assertTrue(csv.contains("Total Pemasukan,2000000.00"))
        assertTrue(csv.contains("Dana Darurat,300000.00,1000000.00,ACTIVE"))
        assertTrue(csv.contains("\"'=HYPERLINK(\"\"http://evil\"\")\""))
    }

    @Test
    fun `SafeReportFileName builds safe names and rejects path traversal`() {
        val name = SafeReportFileName.build("2026-12-01", "2026-12-20", "pdf")
        assertTrue(SafeReportFileName.isValid(name))
        assertTrue(name.endsWith(".pdf"))
        assertFalse(SafeReportFileName.isValid("../secret.csv"))
        assertFalse(SafeReportFileName.isValid("dir/report.pdf"))
        assertFalse(SafeReportFileName.isValid("report.exe"))
    }

    @Test
    fun `ReportSummaryDto decodes contract JSON envelope`() {
        val payload = """
            {
              "data": {
                "from": "2026-12-01",
                "to": "2026-12-20",
                "timezone": "Asia/Jakarta",
                "summary": {
                  "income_total": "1000.00",
                  "expense_total": "250.00",
                  "net_cash_flow": "750.00",
                  "deposit_total": "100.00"
                },
                "transactions": [],
                "target_balances_as_of_to": []
              }
            }
        """.trimIndent()
        val decoded = json.decodeFromString<ApiEnvelope<ReportSummaryDto>>(payload).data
        assertEquals("750.00", decoded.summary.netCashFlow)
        assertEquals("Asia/Jakarta", decoded.timezone)
    }
}
