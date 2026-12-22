package com.zouviro.core.common.model

data class LocalizedText(
    val en: String,
    val fa: String
)

data class GuideSection(
    val title: LocalizedText,
    val content: LocalizedText
)

data class GameContent(
    val id: String,
    val category: String,
    val title: LocalizedText,
    val description: LocalizedText,
    val image: String? = null,
    val tags: List<String> = emptyList(),
    val fields: Map<String, String> = emptyMap(),
    val fieldLabels: Map<String, String> = emptyMap(),
    val loreFa: String? = null,
    val guideSections: List<GuideSection> = emptyList()
)
