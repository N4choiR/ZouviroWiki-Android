package com.zouviro.games.dota2.content

import android.content.Context
import com.zouviro.core.common.content.GameContentJsonParser
import com.zouviro.core.common.model.GameContent
import com.zouviro.core.common.repository.ContentRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class Dota2ContentRepository(
    private val context: Context
) : ContentRepository {

    private val mutex = Mutex()

    @Volatile
    private var cachedContent: List<GameContent>? = null

    private val assetFiles = listOf(
        "content/heroes.json",
        "content/items.json",
        "content/abilities.json",
        "content/guides.json"
    )

    private suspend fun loadContent(): List<GameContent> {
        cachedContent?.let { return it }

        return mutex.withLock {
            cachedContent?.let { return@withLock it }

            val content = assetFiles.flatMap { file ->
                val json = context.assets.open(file)
                    .bufferedReader()
                    .use { it.readText() }

                GameContentJsonParser.parse(json)
            }

            cachedContent = content
            content
        }
    }

    override suspend fun getAll(): List<GameContent> = loadContent()

    override suspend fun getByCategory(category: String): List<GameContent> {
        return loadContent().filter {
            it.category.equals(category, ignoreCase = true)
        }
    }

    override suspend fun getById(id: String): GameContent? {
        return loadContent().firstOrNull { it.id == id }
    }

    private fun normalize(value: String): String {
        return value
            .lowercase()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .trim()
    }

    override suspend fun search(query: String): List<GameContent> {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isBlank()) return emptyList()

        val queryWords = normalizedQuery
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        return loadContent().filter { item ->
            val searchableText = normalize(
                listOf(
                    item.title.en,
                    item.title.fa,
                    item.description.en,
                    item.description.fa,
                    item.category,
                    item.tags.joinToString(" "),
                    item.fields.values.joinToString(" ")
                ).joinToString(" ")
            )

            queryWords.all { word ->
                searchableText.contains(word)
            }
        }
    }
}
