package com.example

import com.example.core.design.BengaliStrings
import com.example.core.design.EnglishStrings
import com.example.core.design.toBengaliDigits
import com.example.data.catalog.BangladeshCurriculumCatalog
import com.example.data.local.LocalSamplePdfGenerator
import com.example.domain.model.EducationCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoraCatalogAndLocalizationTest {

    @Test
    fun catalogCoversAllClassesOneToTenForBothStreamsWithoutMixing() {
        val books = BangladeshCurriculumCatalog.allBooks
        assertTrue(books.isNotEmpty())
        assertEquals(books.size, books.map { it.id }.distinct().size)

        for (cls in 1..10) {
            val generalBooks = books.filter { it.category == EducationCategory.GENERAL && it.classLevel == cls }
            val madrasaBooks = books.filter { it.category == EducationCategory.MADRASA && it.classLevel == cls }
            assertTrue("Expected General books for Class $cls", generalBooks.isNotEmpty())
            assertTrue("Expected Madrasa books for Class $cls", madrasaBooks.isNotEmpty())
            assertTrue(generalBooks.all { it.academicYear == 2027 })
            assertTrue(madrasaBooks.all { it.academicYear == 2027 })
        }

        // Verify no fabricated external HTTP/HTTPS URLs are hardcoded in catalog endpoints
        assertTrue(books.none { it.remotePdfEndpointPath.startsWith("http") })
    }

    @Test
    fun localizationFormatsBengaliAndEnglishProperly() {
        assertEquals("২০২৭", toBengaliDigits(2027))
        assertEquals("১ম শ্রেণি", BengaliStrings.classShortLabel(1))
        assertEquals("Class 1", EnglishStrings.classShortLabel(1))
        assertTrue(BengaliStrings.classTitle(6, EducationCategory.MADRASA).contains("দাখিল"))
        assertTrue(EnglishStrings.classTitle(5, EducationCategory.MADRASA).contains("Ebtedayee"))
    }

    @Test
    fun pdfSearchIndexCoversTitleAndChapters() {
        val sampleBook = BangladeshCurriculumCatalog.allBooks.first()
        val pages = LocalSamplePdfGenerator.buildSearchablePageTexts(sampleBook)
        assertTrue(pages.size >= 3)
        assertTrue(pages.first().contains(sampleBook.titleBn))
        assertFalse(pages[1].isBlank())
    }
}
