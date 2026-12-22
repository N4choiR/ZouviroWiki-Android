package com.zouviro.core.common.content

import com.zouviro.core.common.model.GameContent
import com.zouviro.core.common.model.GuideSection
import com.zouviro.core.common.model.LocalizedText
import org.json.JSONArray

object GameContentJsonParser {

    fun parse(json: String): List<GameContent> {
        val array = JSONArray(json)

        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)

                val title = item.getJSONObject("title")
                val description = item.getJSONObject("description")

                val tagsJson = item.optJSONArray("tags")
                val tags = buildList {
                    if (tagsJson != null) {
                        for (tagIndex in 0 until tagsJson.length()) {
                            add(tagsJson.getString(tagIndex))
                        }
                    }
                }

                val fieldsJson = item.optJSONObject("fields")
                val fields = buildMap {
                    if (fieldsJson != null) {
                        val keys = fieldsJson.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            put(key, fieldsJson.getString(key))
                        }
                    }
                }

                val fieldLabelsJson = item
                    .optJSONObject("field_labels")
                    ?.optJSONObject("fa")

                val fieldLabels = buildMap {
                    if (fieldLabelsJson != null) {
                        val keys = fieldLabelsJson.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            put(key, fieldLabelsJson.getString(key))
                        }
                    }
                }

                val guideSectionsJson = item.optJSONArray("guide_sections")
                val guideSections = buildList {
                    if (guideSectionsJson != null) {
                        for (sectionIndex in 0 until guideSectionsJson.length()) {
                            val section = guideSectionsJson.getJSONObject(sectionIndex)
                            val sectionTitle = section.getJSONObject("title")
                            val content = section.getJSONObject("content")

                            add(
                                GuideSection(
                                    title = LocalizedText(
                                        en = sectionTitle.getString("en"),
                                        fa = sectionTitle.getString("fa")
                                    ),
                                    content = LocalizedText(
                                        en = content.getString("en"),
                                        fa = content.getString("fa")
                                    )
                                )
                            )
                        }
                    }
                }

                add(
                    GameContent(
                        id = item.getString("id"),
                        category = item.getString("category"),
                        title = LocalizedText(
                            en = title.getString("en"),
                            fa = title.getString("fa")
                        ),
                        description = LocalizedText(
                            en = description.getString("en"),
                            fa = description.getString("fa")
                        ),
                        image = item.optString("image").takeIf {
                            it.isNotBlank()
                        },
                        tags = tags,
                        fields = fields,
                        fieldLabels = fieldLabels,
                        loreFa = item.optString("lore_fa").takeIf {
                            it.isNotBlank()
                        },
                        guideSections = guideSections
                    )
                )
            }
        }
    }
}
