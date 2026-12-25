package com.example

import com.example.data.catalog.DictionaryCatalog
import com.example.data.catalog.ReportCatalog
import com.example.data.catalog.TemplateCatalog
import com.example.data.catalog.YurisprudensiCatalog
import com.example.data.local.LegalReportEntity
import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class LegalAppUnitTest {

    @Test
    fun catalogs_arePopulatedAndUnique() {
        assertTrue(ReportCatalog.all.size >= 10)
        assertEquals(ReportCatalog.all.size, ReportCatalog.all.map { it.id }.distinct().size)
        assertTrue(DictionaryCatalog.entries.isNotEmpty())
        assertTrue(YurisprudensiCatalog.entries.isNotEmpty())
        assertEquals(
            TemplateCatalog.entries.size,
            TemplateCatalog.entries.map { it.id }.distinct().size
        )
        ReportCatalog.praktisiList.forEach { praktisi ->
            assertTrue(
                "Expected reports for ${praktisi.id}",
                ReportCatalog.byPraktisi(praktisi.id).isNotEmpty()
            )
            assertNotNull(ReportCatalog.praktisiName(praktisi.id))
        }
    }

    @Test
    fun reportCitationList_parsesAndTrimsProperly() {
        val report = LegalReportEntity(
            reportTypeId = "legal_opinion",
            judul = "Test",
            praktisi = "advokat",
            konten = "Konten",
            sitasi = "Pasal 1238 KUHPerdata | | Pasal 1243 KUHPerdata|  ",
            createdAt = "2026-12-25 10:00"
        )
        assertEquals(
            listOf("Pasal 1238 KUHPerdata", "Pasal 1243 KUHPerdata"),
            report.citationList()
        )
    }

    @Test
    fun utcDateDisplay_preservesCalendarDay() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 26)
        }
        val formatted = DateUtils.formatDateDisplayUtc(cal.timeInMillis)
        assertTrue("Expected date to contain 26, got $formatted", formatted.contains("26"))
        assertFalse(formatted.isBlank())
    }
}
