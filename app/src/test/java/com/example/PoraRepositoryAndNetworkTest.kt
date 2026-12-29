package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.BangladeshCurriculumCatalog
import com.example.data.local.LocalSamplePdfGenerator
import com.example.data.remote.BackendNetworkFactory
import com.example.domain.model.EducationCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PoraRepositoryAndNetworkTest {

    @Test
    fun backendHttpsValidationEnforcesHttps() {
        assertFalse(BackendNetworkFactory.isValidHttpsUrl(""))
        assertFalse(BackendNetworkFactory.isValidHttpsUrl("http://pora.edu.bd"))
        assertFalse(BackendNetworkFactory.isValidHttpsUrl("ftp://pora.edu.bd"))
        assertTrue(BackendNetworkFactory.isValidHttpsUrl("https://api.pora.edu.bd"))
    }

    @Test
    fun onlinePdfResolutionUsesTemporaryCacheOnlyAndPersistsProgressAndBookmarks() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = AppContainer(context)
        val repo = container.textbookRepository
        val book = BangladeshCurriculumCatalog.allBooks.first {
            it.category == EducationCategory.MADRASA && it.classLevel == 6
        }

        val resolved = repo.resolvePdfForReading(book)
        assertFalse(resolved.isOfflineCopy)
        assertTrue(resolved.file.exists())
        assertTrue(resolved.file.length() > 100L)
        assertTrue(resolved.file.absolutePath.contains("online_pdfs"))

        // Verify valid PDF header bytes
        val header = resolved.file.inputStream().use { stream ->
            val buf = ByteArray(5)
            stream.read(buf)
            String(buf)
        }
        assertEquals("%PDF-", header)

        // Progress save & read
        repo.saveReadingProgress(book.id, page = 2, totalPages = 7)
        val progress = repo.getReadingProgress(book.id)
        assertNotNull(progress)
        assertEquals(2, progress?.lastReadPage)

        // Bookmark toggle add & remove
        val added = repo.toggleBookmark(book.id, pageNumber = 2, note = book.titleBn)
        assertTrue(added)
        assertEquals(1, repo.observeBookmarksForBook(book.id).first().size)

        val removed = repo.toggleBookmark(book.id, pageNumber = 2, note = book.titleBn)
        assertFalse(removed)
        assertTrue(repo.observeBookmarksForBook(book.id).first().isEmpty())

        // Temp cache clear removes cached online PDF
        repo.clearOnlineTempCache()
        assertFalse(resolved.file.exists())
    }

    @Test
    fun samplePdfGeneratorWritesValidFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val book = BangladeshCurriculumCatalog.allBooks.first()
        val outFile = File(context.cacheDir, "test_gen_${book.id}.pdf")
        if (outFile.exists()) outFile.delete()

        LocalSamplePdfGenerator.generatePdfFile(context, book, outFile)
        assertTrue(outFile.exists())
        assertTrue(outFile.length() > 500L)
        outFile.delete()
    }
}
