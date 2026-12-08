package com.example.cattleinsurance.model

enum class DocumentType {
    IMAGE, PDF, OTHER
}

data class DocumentItem(
    val id: String,
    val name: String,
    val type: DocumentType,
    val uriOrUrl: String? = null
)
