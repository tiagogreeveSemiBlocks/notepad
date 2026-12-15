package com.tiagogreevesemiblocks.notepad.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val tags: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun tagList(): List<String> =
        tags.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    companion object {
        fun tagsToString(tags: List<String>): String =
            tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(",")

        fun newFromText(title: String, content: String): Note =
            Note(title = title.ifBlank { "Untitled" }, content = content)
    }
}
