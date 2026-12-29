package com.example.data.catalog

import com.example.domain.model.BookLanguage
import com.example.domain.model.EducationCategory
import com.example.domain.model.Textbook

/**
 * Structured 2027 Bangladesh Curriculum Catalog for Classes 1-10.
 * Strictly separates General Education (NCTB) and Madrasa Education (Ebtedayee 1-5 & Dakhil 6-10).
 * Uses relative API paths (no fabricated external URLs).
 */
object BangladeshCurriculumCatalog {

    private const val YEAR = 2027
    private const val BOARD_GENERAL_BN = "জাতীয় শিক্ষাক্রম ও পাঠ্যপুস্তক বোর্ড (NCTB)"
    private const val BOARD_GENERAL_EN = "National Curriculum and Textbook Board (NCTB)"
    private const val BOARD_MADRASA_BN = "বাংলাদেশ মাদ্রাসা শিক্ষা বোর্ড"
    private const val BOARD_MADRASA_EN = "Bangladesh Madrasa Education Board"

    val allBooks: List<Textbook> by lazy {
        buildGeneralBooks() + buildMadrasaBooks()
    }

    private fun buildGeneralBooks(): List<Textbook> {
        val list = mutableListOf<Textbook>()
        for (cls in 1..10) {
            // Bangla
            list += generalBook(
                id = "gen_${cls}_bn",
                titleBn = if (cls <= 5) "আমার বাংলা বই" else if (cls <= 8) "সাহিত্য কণিকা" else "বাংলা সাহিত্য",
                titleEn = if (cls <= 5) "Amar Bangla Boi (Class $cls)" else "Bangla Sahitya (Class $cls)",
                subjectBn = "বাংলা",
                subjectEn = "Bengali",
                cls = cls,
                lang = BookLanguage.BENGALI,
                sizeMb = 9.4 + cls * 0.6,
                pages = 96 + cls * 8,
                primary = 0xFF0B6E4F,
                secondary = 0xFF14453D,
                popular = cls in listOf(5, 8, 9, 10),
                recent = cls in listOf(1, 6, 9),
                chaptersBn = listOf("প্রথম অধ্যায়: ভাষা ও সংস্কৃতি", "দ্বিতীয় অধ্যায়: মুক্তিযুদ্ধের চেতনা", "তৃতীয় অধ্যায়: কবিতা ও ছন্দ", "চতুর্থ অধ্যায়: গদ্য ও প্রবন্ধ", "পঞ্চম অধ্যায়: ব্যাকরণ ও নির্মিতি"),
                chaptersEn = listOf("Chapter 1: Language & Heritage", "Chapter 2: Liberation Spirit", "Chapter 3: Poetry & Rhythm", "Chapter 4: Prose & Essays", "Chapter 5: Grammar & Composition"),
            )

            // English
            list += generalBook(
                id = "gen_${cls}_en",
                titleBn = "English for Today (শ্রেণি $cls)",
                titleEn = "English for Today (Class $cls)",
                subjectBn = "ইংরেজি",
                subjectEn = "English",
                cls = cls,
                lang = BookLanguage.ENGLISH,
                sizeMb = 8.6 + cls * 0.5,
                pages = 88 + cls * 7,
                primary = 0xFF1D4ED8,
                secondary = 0xFF1E3A8A,
                popular = cls in listOf(4, 7, 8, 10),
                recent = cls in listOf(2, 7, 10),
                chaptersBn = listOf("Unit 1: Greetings & Daily Life", "Unit 2: Our School & Community", "Unit 3: Reading Comprehension", "Unit 4: Grammar in Context", "Unit 5: Guided Writing"),
                chaptersEn = listOf("Unit 1: Greetings & Daily Life", "Unit 2: Our School & Community", "Unit 3: Reading Comprehension", "Unit 4: Grammar in Context", "Unit 5: Guided Writing"),
            )

            // Mathematics
            list += generalBook(
                id = "gen_${cls}_math",
                titleBn = if (cls <= 5) "প্রাথমিক গণিত" else "গণিত",
                titleEn = if (cls <= 5) "Elementary Mathematics (Class $cls)" else "Mathematics (Class $cls)",
                subjectBn = "গণিত",
                subjectEn = "Mathematics",
                cls = cls,
                lang = BookLanguage.BENGALI,
                sizeMb = 10.2 + cls * 0.4,
                pages = 104 + cls * 9,
                primary = 0xFF0E7490,
                secondary = 0xFF164E63,
                popular = cls in listOf(5, 8, 9, 10),
                recent = cls in listOf(3, 8),
                chaptersBn = listOf("অধ্যায় ১: সংখ্যা ও স্থানীয় মান", "অধ্যায় ২: চার প্রক্রিয়া ও ভগ্নাংশ", "অধ্যায় ৩: পরিমাপ ও জ্যামিতি", "অধ্যায় ৪: বীজগাণিতিক রাশি", "অধ্যায় ৫: উপাত্ত ও পরিসংখ্যান"),
                chaptersEn = listOf("Chapter 1: Numbers & Place Value", "Chapter 2: Operations & Fractions", "Chapter 3: Measurement & Geometry", "Chapter 4: Algebraic Expressions", "Chapter 5: Data & Statistics"),
            )

            // Science (Class 3-8)
            if (cls in 3..8) {
                list += generalBook(
                    id = "gen_${cls}_sci",
                    titleBn = if (cls <= 5) "প্রাথমিক বিজ্ঞান" else "বিজ্ঞান",
                    titleEn = if (cls <= 5) "Elementary Science (Class $cls)" else "General Science (Class $cls)",
                    subjectBn = "বিজ্ঞান",
                    subjectEn = "Science",
                    cls = cls,
                    lang = BookLanguage.BENGALI,
                    sizeMb = 9.8 + cls * 0.5,
                    pages = 92 + cls * 6,
                    primary = 0xFF4338CA,
                    secondary = 0xFF312E81,
                    popular = cls in listOf(6, 8),
                    recent = cls == 8,
                    chaptersBn = listOf("অধ্যায় ১: আমাদের পরিবেশ", "অধ্যায় ২: উদ্ভিদ ও প্রাণী", "অধ্যায় ৩: পদার্থ ও শক্তি", "অধ্যায় ৪: স্বাস্থ্যবিধি ও পুষ্টি", "অধ্যায় ৫: মহাবিশ্ব ও প্রযুক্তি"),
                    chaptersEn = listOf("Chapter 1: Our Environment", "Chapter 2: Plants & Animals", "Chapter 3: Matter & Energy", "Chapter 4: Health & Nutrition", "Chapter 5: Universe & Technology"),
                )
            }

            // Bangladesh & Global Studies (Class 3-10)
            if (cls in 3..10) {
                list += generalBook(
                    id = "gen_${cls}_bgs",
                    titleBn = "বাংলাদেশ ও বিশ্বপরিচয়",
                    titleEn = "Bangladesh & Global Studies (Class $cls)",
                    subjectBn = "বাংলাদেশ ও বিশ্বপরিচয়",
                    subjectEn = "Social Studies",
                    cls = cls,
                    lang = BookLanguage.BENGALI,
                    sizeMb = 10.5 + cls * 0.4,
                    pages = 98 + cls * 5,
                    primary = 0xFF9A3412,
                    secondary = 0xFF7C2D12,
                    popular = false,
                    recent = cls == 9,
                    chaptersBn = listOf("অধ্যায় ১: বাংলাদেশের ইতিহাস ও ঐতিহ্য", "অধ্যায় ২: সমাজ ও নাগরিকত্ব", "অধ্যায় ৩: ভূগোল ও জলবায়ু", "অধ্যায় ৪: অর্থনীতি ও উন্নয়ন"),
                    chaptersEn = listOf("Chapter 1: History & Heritage", "Chapter 2: Society & Citizenship", "Chapter 3: Geography & Climate", "Chapter 4: Economy & Development"),
                )
            }

            // ICT (Class 6-10)
            if (cls in 6..10) {
                list += generalBook(
                    id = "gen_${cls}_ict",
                    titleBn = "তথ্য ও যোগাযোগ প্রযুক্তি",
                    titleEn = "Information & Communication Tech (Class $cls)",
                    subjectBn = "তথ্য ও যোগাযোগ প্রযুক্তি",
                    subjectEn = "ICT",
                    cls = cls,
                    lang = BookLanguage.BENGALI,
                    sizeMb = 7.8 + cls * 0.3,
                    pages = 76 + cls * 4,
                    primary = 0xFF047857,
                    secondary = 0xFF064E3B,
                    popular = cls == 9,
                    recent = cls == 6,
                    chaptersBn = listOf("অধ্যায় ১: ডিজিটাল প্রযুক্তির পরিচিতি", "অধ্যায় ২: কম্পিউটার নেটওয়ার্ক ও ইন্টারনেট", "অধ্যায় ৩: নিরাপদ ডিজিটাল নাগরিকত্ব", "অধ্যায় ৪: প্রোগ্রামিং ও স্প্রেডশিট"),
                    chaptersEn = listOf("Chapter 1: Intro to Digital Tech", "Chapter 2: Networks & Internet", "Chapter 3: Safe Digital Citizenship", "Chapter 4: Programming & Spreadsheets"),
                )
            }

            // Class 9-10 specialized science & humanities subjects
            if (cls in 9..10) {
                list += generalBook(
                    id = "gen_${cls}_phy",
                    titleBn = "পদার্থবিজ্ঞান",
                    titleEn = "Physics (Class $cls)",
                    subjectBn = "পদার্থবিজ্ঞান",
                    subjectEn = "Physics",
                    cls = cls,
                    lang = BookLanguage.BENGALI,
                    sizeMb = 14.2,
                    pages = 184,
                    primary = 0xFF1E40AF,
                    secondary = 0xFF0F172A,
                    popular = cls == 10,
                    recent = cls == 9,
                    chaptersBn = listOf("অধ্যায় ১: ভৌত রাশি ও পরিমাপ", "অধ্যায় ২: গতি ও বল", "অধ্যায় ৩: কাজ, ক্ষমতা ও শক্তি", "অধ্যায় ৪: আলোর প্রতিফলন ও প্রতিসরণ"),
                    chaptersEn = listOf("Chapter 1: Physical Quantities", "Chapter 2: Motion & Force", "Chapter 3: Work, Power & Energy", "Chapter 4: Optics & Waves"),
                )
                list += generalBook(
                    id = "gen_${cls}_chem",
                    titleBn = "রসায়ন",
                    titleEn = "Chemistry (Class $cls)",
                    subjectBn = "রসায়ন",
                    subjectEn = "Chemistry",
                    cls = cls,
                    lang = BookLanguage.BENGALI,
                    sizeMb = 13.5,
                    pages = 172,
                    primary = 0xFF6D28D9,
                    secondary = 0xFF4C1D95,
                    popular = cls == 10,
                    recent = false,
                    chaptersBn = listOf("অধ্যায় ১: রসায়নের ধারণা", "অধ্যায় ২: পদার্থের অবস্থা", "অধ্যায় ৩: পদার্থের গঠন ও পর্যায় সারণি", "অধ্যায় ৪: রাসায়নিক বন্ধন ও বিক্রিয়া"),
                    chaptersEn = listOf("Chapter 1: Concepts of Chemistry", "Chapter 2: States of Matter", "Chapter 3: Atomic Structure & Periodic Table", "Chapter 4: Chemical Bonding"),
                )
                list += generalBook(
                    id = "gen_${cls}_bio",
                    titleBn = "জীববিজ্ঞান",
                    titleEn = "Biology (Class $cls)",
                    subjectBn = "জীববিজ্ঞান",
                    subjectEn = "Biology",
                    cls = cls,
                    lang = BookLanguage.BENGALI,
                    sizeMb = 15.1,
                    pages = 192,
                    primary = 0xFF15803D,
                    secondary = 0xFF14532D,
                    popular = false,
                    recent = cls == 10,
                    chaptersBn = listOf("অধ্যায় ১: জীবন পাঠ", "অধ্যায় ২: জীবকোষ ও টিস্যু", "অধ্যায় ৩: জীবনীশক্তি", "অধ্যায় ৪: মানবদেহ ও বংশগতি"),
                    chaptersEn = listOf("Chapter 1: Study of Life", "Chapter 2: Cells & Tissues", "Chapter 3: Bioenergetics", "Chapter 4: Human Physiology & Genetics"),
                )
                list += generalBook(
                    id = "gen_${cls}_acc",
                    titleBn = "হিসাববিজ্ঞান",
                    titleEn = "Accounting (Class $cls)",
                    subjectBn = "হিসাববিজ্ঞান",
                    subjectEn = "Accounting",
                    cls = cls,
                    lang = BookLanguage.BENGALI,
                    sizeMb = 11.8,
                    pages = 160,
                    primary = 0xFFB45309,
                    secondary = 0xFF78350F,
                    popular = false,
                    recent = false,
                    chaptersBn = listOf("অধ্যায় ১: হিসাববিজ্ঞান পরিচিতি", "অধ্যায় ২: লেনদেন ও দুতরফা দাখিলা", "অধ্যায় ৩: জাবেদা ও খতিয়ান", "অধ্যায় ৪: রেওয়ামিল ও আর্থিক বিবরণী"),
                    chaptersEn = listOf("Chapter 1: Intro to Accounting", "Chapter 2: Double-Entry System", "Chapter 3: Journal & Ledger", "Chapter 4: Financial Statements"),
                )
            }
        }
        return list
    }

    private fun buildMadrasaBooks(): List<Textbook> {
        val list = mutableListOf<Textbook>()
        for (cls in 1..10) {
            // Quran Majid & Tajweed
            list += madrasaBook(
                id = "mad_${cls}_quran",
                titleBn = "কুরআন মাজিদ ও তাজভিদ",
                titleEn = "Quran Majid & Tajweed (Class $cls)",
                titleAr = "القرآن المجيد والتجويد",
                subjectBn = "কুরআন মাজিদ",
                subjectEn = "Quran Majid",
                cls = cls,
                lang = BookLanguage.ARABIC,
                sizeMb = 10.4 + cls * 0.4,
                pages = 96 + cls * 6,
                primary = 0xFF0F766E,
                secondary = 0xFF134E4A,
                popular = cls in listOf(5, 8, 10),
                recent = cls in listOf(1, 6),
                chaptersBn = listOf("অধ্যায় ১: মাখরাজ ও তাজভিদের নিয়ম", "অধ্যায় ২: নির্বাচিত সূরা পাঠ ও অর্থ", "অধ্যায় ৩: হিফজ ও তিলাওয়াত অনুশীলন", "অধ্যায় ৪: কুরআনের নৈতিক শিক্ষা"),
                chaptersEn = listOf("Chapter 1: Makhraj & Tajweed Rules", "Chapter 2: Selected Surahs & Meaning", "Chapter 3: Memorization & Recitation", "Chapter 4: Moral Teachings of Quran"),
            )

            // Al-Lughatul Arabiyyah
            list += madrasaBook(
                id = "mad_${cls}_arabic",
                titleBn = "আল-লুগাতুল আরাবিয়্যাহ",
                titleEn = "Arabic Language (Class $cls)",
                titleAr = "اللغة العربية الاتصالية",
                subjectBn = "আরবি",
                subjectEn = "Arabic",
                cls = cls,
                lang = BookLanguage.ARABIC,
                sizeMb = 9.2 + cls * 0.5,
                pages = 90 + cls * 8,
                primary = 0xFF1565C0,
                secondary = 0xFF0D47A1,
                popular = cls in listOf(4, 7, 9),
                recent = cls in listOf(2, 8),
                chaptersBn = listOf("الدرس الأول: কথোপকথন ও শব্দভাণ্ডার", "الدرس الثاني: আরবি ব্যাকরণ (নাহু ও সরফ)", "الدرس الثالث: পাঠ্য অনুশীলন ও অনুবাদ"),
                chaptersEn = listOf("Lesson 1: Conversational Arabic", "Lesson 2: Arabic Grammar (Nahw & Sarf)", "Lesson 3: Comprehension & Translation"),
            )

            // Aqaid & Fiqh
            list += madrasaBook(
                id = "mad_${cls}_fiqh",
                titleBn = "আকাঈদ ও ফিকহ",
                titleEn = "Aqaid & Fiqh (Class $cls)",
                titleAr = "العقائد والفقه",
                subjectBn = "আকাঈদ ও ফিকহ",
                subjectEn = "Aqaid & Fiqh",
                cls = cls,
                lang = BookLanguage.BENGALI,
                sizeMb = 8.9 + cls * 0.4,
                pages = 86 + cls * 7,
                primary = 0xFF1E3A8A,
                secondary = 0xFF172554,
                popular = cls in listOf(5, 10),
                recent = cls == 6,
                chaptersBn = listOf("অধ্যায় ১: তাওহীদ ও রিসালাত", "অধ্যায় ২: পবিত্রতা ও সালাতের বিধান", "অধ্যায় ৩: যাকাত, সাওম ও আখলাক"),
                chaptersEn = listOf("Chapter 1: Tawhid & Risalah", "Chapter 2: Purification & Salah", "Chapter 3: Zakat, Sawm & Akhlaq"),
            )

            // Bangla (Madrasa stream)
            list += madrasaBook(
                id = "mad_${cls}_bn",
                titleBn = if (cls <= 5) "আমার বাংলা বই (ইবতেদায়ি)" else "দাখিল বাংলা সাহিত্য",
                titleEn = if (cls <= 5) "Bangla (Ebtedayee Class $cls)" else "Dakhil Bangla Sahitya (Class $cls)",
                titleAr = null,
                subjectBn = "বাংলা",
                subjectEn = "Bengali",
                cls = cls,
                lang = BookLanguage.BENGALI,
                sizeMb = 9.0 + cls * 0.4,
                pages = 92 + cls * 6,
                primary = 0xFF047857,
                secondary = 0xFF064E3B,
                popular = false,
                recent = false,
                chaptersBn = listOf("অধ্যায় ১: বাংলা ভাষা ও সাহিত্য পাঠ", "অধ্যায় ২: কবিতা ও গদ্য", "অধ্যায় ৩: ব্যাকরণ ও রচনা"),
                chaptersEn = listOf("Chapter 1: Bangla Literature", "Chapter 2: Poetry & Prose", "Chapter 3: Grammar & Essay"),
            )

            // English (Madrasa stream)
            list += madrasaBook(
                id = "mad_${cls}_en",
                titleBn = "Dakhil / Ebtedayee English (শ্রেণি $cls)",
                titleEn = if (cls <= 5) "Ebtedayee English (Class $cls)" else "Dakhil English (Class $cls)",
                titleAr = null,
                subjectBn = "ইংরেজি",
                subjectEn = "English",
                cls = cls,
                lang = BookLanguage.ENGLISH,
                sizeMb = 8.4 + cls * 0.4,
                pages = 84 + cls * 6,
                primary = 0xFF2563EB,
                secondary = 0xFF1E40AF,
                popular = cls == 8,
                recent = false,
                chaptersBn = listOf("Unit 1: Reading & Everyday English", "Unit 2: Grammar Practice", "Unit 3: Composition & Letters"),
                chaptersEn = listOf("Unit 1: Reading & Everyday English", "Unit 2: Grammar Practice", "Unit 3: Composition & Letters"),
            )

            // Math (Madrasa stream)
            list += madrasaBook(
                id = "mad_${cls}_math",
                titleBn = if (cls <= 5) "ইবতেদায়ি গণিত" else "দাখিল গণিত",
                titleEn = if (cls <= 5) "Ebtedayee Math (Class $cls)" else "Dakhil Mathematics (Class $cls)",
                titleAr = null,
                subjectBn = "গণিত",
                subjectEn = "Mathematics",
                cls = cls,
                lang = BookLanguage.BENGALI,
                sizeMb = 10.0 + cls * 0.4,
                pages = 100 + cls * 8,
                primary = 0xFF0369A1,
                secondary = 0xFF0C4A6E,
                popular = cls == 10,
                recent = false,
                chaptersBn = listOf("অধ্যায় ১: পাটিগণিত ও সংখ্যা", "অধ্যায় ২: বীজগণিত", "অধ্যায় ৩: জ্যামিতি ও পরিমিতি"),
                chaptersEn = listOf("Chapter 1: Arithmetic & Numbers", "Chapter 2: Algebra", "Chapter 3: Geometry & Mensuration"),
            )

            // Hadith Sharif (Classes 6-10 Dakhil)
            if (cls in 6..10) {
                list += madrasaBook(
                    id = "mad_${cls}_hadith",
                    titleBn = "হাদিস শরিফ",
                    titleEn = "Hadith Sharif (Dakhil Class $cls)",
                    titleAr = "الحديث الشريف",
                    subjectBn = "হাদিস শরিফ",
                    subjectEn = "Hadith Sharif",
                    cls = cls,
                    lang = BookLanguage.ARABIC,
                    sizeMb = 11.4,
                    pages = 136,
                    primary = 0xFF0F5132,
                    secondary = 0xFF073B23,
                    popular = cls == 9,
                    recent = cls == 10,
                    chaptersBn = listOf("অধ্যায় ১: ইলমুল হাদিসের পরিচিতি", "অধ্যায় ২: নির্বাচিত হাদিস ও সনদ", "অধ্যায় ৩: আখলাক ও মুআমালাত"),
                    chaptersEn = listOf("Chapter 1: Sciences of Hadith", "Chapter 2: Selected Hadiths", "Chapter 3: Ethics & Social Conduct"),
                )
            }
        }
        return list
    }

    private fun generalBook(
        id: String,
        titleBn: String,
        titleEn: String,
        subjectBn: String,
        subjectEn: String,
        cls: Int,
        lang: BookLanguage,
        sizeMb: Double,
        pages: Int,
        primary: Long,
        secondary: Long,
        popular: Boolean,
        recent: Boolean,
        chaptersBn: List<String>,
        chaptersEn: List<String>,
    ) = Textbook(
        id = id,
        titleBn = titleBn,
        titleEn = titleEn,
        titleAr = null,
        subjectBn = subjectBn,
        subjectEn = subjectEn,
        category = EducationCategory.GENERAL,
        classLevel = cls,
        academicYear = YEAR,
        language = lang,
        fileSizeMb = sizeMb,
        pageCount = pages,
        coverPrimaryHex = primary,
        coverSecondaryHex = secondary,
        isPopular = popular,
        isRecentlyAdded = recent,
        boardNameBn = BOARD_GENERAL_BN,
        boardNameEn = BOARD_GENERAL_EN,
        remotePdfEndpointPath = "api/v1/textbooks/$YEAR/general/class-$cls/$id.pdf",
        sampleChaptersBn = chaptersBn,
        sampleChaptersEn = chaptersEn,
    )

    private fun madrasaBook(
        id: String,
        titleBn: String,
        titleEn: String,
        titleAr: String?,
        subjectBn: String,
        subjectEn: String,
        cls: Int,
        lang: BookLanguage,
        sizeMb: Double,
        pages: Int,
        primary: Long,
        secondary: Long,
        popular: Boolean,
        recent: Boolean,
        chaptersBn: List<String>,
        chaptersEn: List<String>,
    ) = Textbook(
        id = id,
        titleBn = titleBn,
        titleEn = titleEn,
        titleAr = titleAr,
        subjectBn = subjectBn,
        subjectEn = subjectEn,
        category = EducationCategory.MADRASA,
        classLevel = cls,
        academicYear = YEAR,
        language = lang,
        fileSizeMb = sizeMb,
        pageCount = pages,
        coverPrimaryHex = primary,
        coverSecondaryHex = secondary,
        isPopular = popular,
        isRecentlyAdded = recent,
        boardNameBn = BOARD_MADRASA_BN,
        boardNameEn = BOARD_MADRASA_EN,
        remotePdfEndpointPath = "api/v1/textbooks/$YEAR/madrasa/class-$cls/$id.pdf",
        sampleChaptersBn = chaptersBn,
        sampleChaptersEn = chaptersEn,
    )
}
