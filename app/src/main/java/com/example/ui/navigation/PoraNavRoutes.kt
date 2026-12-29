package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class ClassSelectionRoute(val categoryId: String)

@Serializable
data class BooksRoute(
    val categoryId: String? = null,
    val classLevel: Int? = null,
)

@Serializable
object DownloadsRoute

@Serializable
object InfoRoute

@Serializable
object ProfileRoute

@Serializable
data class PdfReaderRoute(val bookId: String)
