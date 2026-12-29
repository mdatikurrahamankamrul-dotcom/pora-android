package com.example.data.local

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.core.design.toBengaliDigits
import com.example.domain.model.EducationCategory
import com.example.domain.model.Textbook
import java.io.File
import java.io.FileOutputStream

/**
 * Generates clean multi-page curriculum preview PDF documents using Android's PdfDocument
 * when an external NCTB/Madrasa CDN server is not yet connected.
 * Renders real Bengali, English, and Arabic glyphs via bundled local fonts.
 */
object LocalSamplePdfGenerator {

    private const val PAGE_WIDTH = 595 // A4 points at 72 dpi
    private const val PAGE_HEIGHT = 842

    /**
     * Builds the deterministic searchable text index for a textbook's generated preview pages
     * so "Search Inside PDF" works cleanly across every page.
     */
    fun buildSearchablePageTexts(book: Textbook): List<String> {
        val pages = mutableListOf<String>()
        // Page 1: Cover & Official Metadata
        pages += buildString {
            appendLine(book.titleBn)
            appendLine(book.titleEn)
            book.titleAr?.let { appendLine(it) }
            appendLine(book.boardNameBn)
            appendLine(book.boardNameEn)
            appendLine("শিক্ষাবর্ষ ${toBengaliDigits(book.academicYear)} Academic Year ${book.academicYear}")
            appendLine(book.subjectBn)
            appendLine(book.subjectEn)
            appendLine("Class ${book.classLevel} ${toBengaliDigits(book.classLevel)}ম শ্রেণি")
        }

        // Page 2: Table of Contents / সূচিপত্র
        pages += buildString {
            appendLine("সূচিপত্র Table of Contents")
            book.sampleChaptersBn.forEachIndexed { idx, ch ->
                appendLine("${toBengaliDigits(idx + 1)}. $ch")
            }
            book.sampleChaptersEn.forEachIndexed { idx, ch ->
                appendLine("${idx + 1}. $ch")
            }
        }

        // Chapter pages
        book.sampleChaptersBn.forEachIndexed { idx, chapterBn ->
            val chapterEn = book.sampleChaptersEn.getOrElse(idx) { "" }
            pages += buildString {
                appendLine(chapterBn)
                appendLine(chapterEn)
                appendLine(book.titleBn)
                appendLine(book.titleEn)
                appendLine(
                    if (book.category == EducationCategory.MADRASA) {
                        "বাংলাদেশ মাদ্রাসা শিক্ষা বোর্ড ২০২৭ পাঠ্যক্রম। অনুশীলন ও মূল্যায়ন।"
                    } else {
                        "জাতীয় শিক্ষাক্রম ও পাঠ্যপুস্তক বোর্ড (NCTB) ২০২৭ পাঠ্যক্রম। পাঠ পরিচিতি ও অনুশীলনী।"
                    },
                )
            }
        }

        // Final Page: Summary & Offline/Server Note
        pages += buildString {
            appendLine("PORA — Learn. Read. Grow. পড়ার জন্য, শেখার জন্য।")
            appendLine("2027 Curriculum Preview Edition")
            appendLine(book.remotePdfEndpointPath)
        }
        return pages
    }

    fun generatePdfFile(
        context: Context,
        book: Textbook,
        targetFile: File,
        onProgress: ((Int) -> Unit)? = null,
    ): File {
        targetFile.parentFile?.mkdirs()
        val bengaliTypeface = ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
        val arabicTypeface = ResourcesCompat.getFont(context, R.font.noto_naskh_arabic) ?: Typeface.DEFAULT
        val latinTypeface = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.DEFAULT_BOLD

        val document = PdfDocument()
        val totalPages = 3 + book.sampleChaptersBn.size

        try {
            // Page 1: Cover Page
            run {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                val page = try {
                    document.startPage(pageInfo)
                } catch (_: IllegalStateException) {
                    document.close()
                    writeFallbackValidPdf(book, targetFile, onProgress)
                    return targetFile
                }
                val canvas = page.canvas

                val bgPaint = Paint().apply {
                    color = (book.coverPrimaryHex and 0xFFFFFFFFL).toInt()
                    style = Paint.Style.FILL
                }
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

                val goldBannerPaint = Paint().apply {
                    color = Color.parseColor("#D9B65D")
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(RectF(48f, 56f, PAGE_WIDTH - 48f, 118f), 16f, 16f, goldBannerPaint)

                val bannerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#1D1600")
                    textSize = 18f
                    typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
                }
                drawWrappedText(
                    canvas,
                    "PORA ২০২৭ পাঠ্যবই • ${book.displayEdition(com.example.domain.model.AppLanguage.BENGALI)}",
                    bannerTextPaint,
                    68f,
                    75f,
                    PAGE_WIDTH - 136,
                )

                val whiteCardPaint = Paint().apply {
                    color = Color.WHITE
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(RectF(48f, 150f, PAGE_WIDTH - 48f, 670f), 24f, 24f, whiteCardPaint)

                if (book.titleAr != null) {
                    val arPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#087C55")
                        textSize = 26f
                        typeface = arabicTypeface
                    }
                    drawWrappedText(canvas, book.titleAr, arPaint, 80f, 210f, PAGE_WIDTH - 160)
                }

                val titleBnPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#111C16")
                    textSize = 32f
                    typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
                }
                drawWrappedText(canvas, book.titleBn, titleBnPaint, 80f, 270f, PAGE_WIDTH - 160)

                val titleEnPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#4A5D52")
                    textSize = 20f
                    typeface = latinTypeface
                }
                drawWrappedText(canvas, book.titleEn, titleEnPaint, 80f, 365f, PAGE_WIDTH - 160)

                val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#087C55")
                    textSize = 16f
                    typeface = bengaliTypeface
                }
                val streamName = if (book.category == EducationCategory.MADRASA) {
                    "মাদ্রাসা শিক্ষা (Madrasa Education)"
                } else {
                    "সাধারণ শিক্ষা (General Education)"
                }
                drawWrappedText(
                    canvas,
                    "ধারা: $streamName\nশ্রেণি: ${toBengaliDigits(book.classLevel)}ম (Class ${book.classLevel})\nবিষয়: ${book.subjectBn} (${book.subjectEn})\nবোর্ড: ${book.boardNameBn}",
                    metaPaint,
                    80f,
                    445f,
                    PAGE_WIDTH - 160,
                )

                val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 13f
                    typeface = bengaliTypeface
                }
                drawWrappedText(
                    canvas,
                    "PORA Digital Textbook Library • 2027 Curriculum Preview\nEndpoint: ${book.remotePdfEndpointPath}",
                    footerPaint,
                    54f,
                    725f,
                    PAGE_WIDTH - 108,
                )

                document.finishPage(page)
                onProgress?.invoke(100 / totalPages)
            }

            // Page 2: Table of Contents
            run {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.parseColor("#FCFDFB"))
                drawPageHeader(canvas, book, 2, totalPages, bengaliTypeface)

                val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#087C55")
                    textSize = 24f
                    typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
                }
                drawWrappedText(canvas, "সূচিপত্র • Table of Contents", headingPaint, 52f, 92f, PAGE_WIDTH - 104)

                val itemPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#111C16")
                    textSize = 16f
                    typeface = bengaliTypeface
                }
                var y = 152f
                book.sampleChaptersBn.forEachIndexed { idx, chBn ->
                    val chEn = book.sampleChaptersEn.getOrElse(idx) { "" }
                    val boxPaint = Paint().apply {
                        color = Color.parseColor("#EDF3EE")
                        style = Paint.Style.FILL
                    }
                    canvas.drawRoundRect(RectF(48f, y - 10f, PAGE_WIDTH - 48f, y + 66f), 12f, 12f, boxPaint)
                    drawWrappedText(
                        canvas,
                        "${toBengaliDigits(idx + 1)}. $chBn\n    $chEn   (পৃষ্ঠা ${toBengaliDigits(idx + 3)})",
                        itemPaint,
                        64f,
                        y,
                        PAGE_WIDTH - 128,
                    )
                    y += 88f
                }

                document.finishPage(page)
                onProgress?.invoke((2 * 100) / totalPages)
            }

            // Chapter Pages
            book.sampleChaptersBn.forEachIndexed { idx, chapterBn ->
                val pageNumber = idx + 3
                val chapterEn = book.sampleChaptersEn.getOrElse(idx) { "" }
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                drawPageHeader(canvas, book, pageNumber, totalPages, bengaliTypeface)

                val chTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#087C55")
                    textSize = 22f
                    typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
                }
                drawWrappedText(canvas, chapterBn, chTitlePaint, 52f, 96f, PAGE_WIDTH - 104)

                val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#4A5D52")
                    textSize = 15f
                    typeface = latinTypeface
                }
                drawWrappedText(canvas, chapterEn, subPaint, 52f, 146f, PAGE_WIDTH - 104)

                val dividerPaint = Paint().apply {
                    color = Color.parseColor("#D9B65D")
                    strokeWidth = 3f
                }
                canvas.drawLine(52f, 182f, PAGE_WIDTH - 52f, 182f, dividerPaint)

                val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#1D2A22")
                    textSize = 15f
                    typeface = bengaliTypeface
                }
                val bodyText = buildString {
                    appendLine("পাঠ পরিচিতি (Lesson Overview):")
                    appendLine("২০২৭ শিক্ষাবর্ষের পাঠ্যক্রম অনুযায়ী '${book.titleBn}' বইয়ের '${chapterBn}' অংশটি শিক্ষার্থীদের সহজবোধ্য শেখার জন্য বিন্যাস করা হয়েছে।")
                    appendLine()
                    appendLine("মূল শিখনফল (Key Learning Outcomes):")
                    appendLine("• বিষয়বস্তুর মৌলিক ধারণা ও বাস্তব প্রয়োগ বুঝতে পারবে।")
                    appendLine("• শ্রেণিকক্ষের অনুশীলন ও বাড়ির কাজ সমাধান করতে পারবে।")
                    appendLine("• সৃজনশীল প্রশ্ন ও বিশ্লেষণাত্মক দক্ষতা অর্জন করবে।")
                    appendLine()
                    if (book.titleAr != null) {
                        appendLine("আরবি পাঠ (Arabic Curriculum Reference): ${book.titleAr}")
                        appendLine()
                    }
                    appendLine("অনুশীলনী নির্দেশিকা:")
                    appendLine("১. প্রতিটি অনুচ্ছেদ মনোযোগ দিয়ে পড়ো এবং মূল শব্দগুলো চিহ্নিত করো।")
                    appendLine("২. বুকমার্ক ফিচার ব্যবহার করে গুরুত্বপূর্ণ পৃষ্ঠা সংরক্ষণ করে রাখো।")
                    appendLine("৩. অফলাইনে পড়ার জন্য ডাউনলোড ম্যানেজার থেকে বইটি সংরক্ষণ করো।")
                }
                drawWrappedText(canvas, bodyText, bodyPaint, 52f, 206f, PAGE_WIDTH - 104)

                val noteBoxPaint = Paint().apply {
                    color = Color.parseColor("#FFF8E6")
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(RectF(48f, 675f, PAGE_WIDTH - 48f, 770f), 14f, 14f, noteBoxPaint)
                val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#5C4300")
                    textSize = 12.5f
                    typeface = bengaliTypeface
                }
                drawWrappedText(
                    canvas,
                    "দ্রষ্টব্য: এটি PORA অ্যাপের ২০২৭ শিক্ষাবর্ষের প্রিভিউ সংস্করণ। অফিসিয়াল CDN সার্ভার সংযুক্ত হলে সম্পূর্ণ মূল পাঠ্যবই (${toBengaliDigits(book.pageCount)} পৃষ্ঠা) এখান থেকেই প্রদর্শিত হবে।",
                    notePaint,
                    64f,
                    694f,
                    PAGE_WIDTH - 128,
                )

                document.finishPage(page)
                onProgress?.invoke((pageNumber * 100) / totalPages)
            }

            // Final Page: Summary
            run {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, totalPages).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.parseColor("#F8FAF7"))
                drawPageHeader(canvas, book, totalPages, totalPages, bengaliTypeface)

                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#087C55")
                    textSize = 22f
                    typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
                }
                drawWrappedText(
                    canvas,
                    "PORA — পড়ার জন্য, শেখার জন্য।\nLearn. Read. Grow.",
                    titlePaint,
                    52f,
                    120f,
                    PAGE_WIDTH - 104,
                )

                val infoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#2A3B31")
                    textSize = 14.5f
                    typeface = bengaliTypeface
                }
                drawWrappedText(
                    canvas,
                    "বইয়ের নাম: ${book.titleBn} (${book.titleEn})\nবোর্ড: ${book.boardNameBn}\nশিক্ষাবর্ষ: ${toBengaliDigits(book.academicYear)}\nপূর্ণ সংস্করণের আনুমানিক আকার: ${book.fileSizeMb} MB • ${toBengaliDigits(book.pageCount)} পৃষ্ঠা\n\n© অফিসিয়াল পাঠ্যপুস্তক শুধুমাত্র অনুমোদিত সরকারি বোর্ড ও লাইসেন্সপ্রাপ্ত উৎস থেকে সরবরাহযোগ্য।",
                    infoPaint,
                    52f,
                    220f,
                    PAGE_WIDTH - 104,
                )
                document.finishPage(page)
                onProgress?.invoke(100)
            }

            FileOutputStream(targetFile).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
        return targetFile
    }

    private fun drawPageHeader(
        canvas: android.graphics.Canvas,
        book: Textbook,
        pageNumber: Int,
        totalPages: Int,
        typeface: Typeface,
    ) {
        val headerBg = Paint().apply {
            color = Color.parseColor("#087C55")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 58f, headerBg)

        val headerText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 13f
            this.typeface = typeface
        }
        canvas.drawText("${book.titleBn} • ২০২৭", 48f, 35f, headerText)
        canvas.drawText("${toBengaliDigits(pageNumber)} / ${toBengaliDigits(totalPages)}", PAGE_WIDTH - 96f, 35f, headerText)
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Int,
    ) {
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    /**
     * Pure-Kotlin minimal valid multi-page PDF 1.4 generator used only if Android's
     * native Skia PdfDocument is unavailable (for example, in Robolectric JVM tests).
     */
    private fun writeFallbackValidPdf(
        book: Textbook,
        targetFile: File,
        onProgress: ((Int) -> Unit)?,
    ) {
        val pageLines = listOf(
            "PORA 2027 - ${book.titleEn} (Class ${book.classLevel})",
            "Table of Contents - ${book.subjectEn}",
        ) + book.sampleChaptersEn

        val objects = mutableListOf<String>()
        objects += "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n"

        val kidsRefs = (0 until pageLines.size).joinToString(" ") { "${3 + it * 2} 0 R" }
        objects += "2 0 obj << /Type /Pages /Kids [$kidsRefs] /Count ${pageLines.size} >> endobj\n"

        val fontObjNum = 3 + pageLines.size * 2
        pageLines.forEachIndexed { idx, line ->
            val pageObjNum = 3 + idx * 2
            val contentObjNum = pageObjNum + 1
            val safeText = line.replace("(", "[").replace(")", "]").replace("\\", "/")
            val stream = "BT /F1 16 Tf 50 760 Td ($safeText) Tj ET"
            objects += "$pageObjNum 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 $fontObjNum 0 R >> >> /Contents $contentObjNum 0 R >> endobj\n"
            objects += "$contentObjNum 0 obj << /Length ${stream.length} >> stream\n$stream\nendstream endobj\n"
        }
        objects += "$fontObjNum 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n"

        val sb = StringBuilder("%PDF-1.4\n")
        val offsets = mutableListOf<Int>()
        objects.forEach { obj ->
            offsets += sb.length
            sb.append(obj)
        }
        val xrefPos = sb.length
        sb.append("xref\n0 ${objects.size + 1}\n0000000000 65535 f \n")
        offsets.forEach { off ->
            sb.append(String.format(java.util.Locale.US, "%010d 00000 n \n", off))
        }
        sb.append("trailer << /Size ${objects.size + 1} /Root 1 0 R >>\nstartxref\n$xrefPos\n%%EOF\n")

        FileOutputStream(targetFile).use { it.write(sb.toString().toByteArray(Charsets.US_ASCII)) }
        onProgress?.invoke(100)
    }
}
