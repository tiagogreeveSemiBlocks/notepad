package com.tiagogreevesemiblocks.notepad.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tiagogreevesemiblocks.notepad.data.AppDatabase
import com.tiagogreevesemiblocks.notepad.data.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SortMode(val label: String) {
    TITLE_ASC("Title A-Z"),
    TITLE_DESC("Title Z-A"),
    CREATED_NEWEST("Created: newest first"),
    CREATED_OLDEST("Created: oldest first"),
    UPDATED_NEWEST("Updated: newest first"),
    UPDATED_OLDEST("Updated: oldest first");

    companion object {
        fun fromName(name: String?, default: SortMode): SortMode =
            entries.firstOrNull { it.name == name } ?: default
    }
}

data class NoteListUiState(
    val notes: List<Note> = emptyList(),
    val query: String = "",
    val selectedTag: String? = null,
    val availableTags: List<String> = emptyList(),
    val sortMode: SortMode = SortMode.UPDATED_NEWEST
)

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.get(application).noteDao()
    private val prefs = application.getSharedPreferences("notepad_prefs", Application.MODE_PRIVATE)

    private val query = MutableStateFlow("")
    private val selectedTag = MutableStateFlow<String?>(null)
    private val sortMode = MutableStateFlow(SortMode.fromName(prefs.getString(KEY_SORT, null), SortMode.UPDATED_NEWEST))

    val uiState: StateFlow<NoteListUiState> =
        combine(dao.observeAll(), query, selectedTag, sortMode) { notes, q, tag, sort ->
            val allTags = notes.flatMap { it.tagList() }.distinct().sortedBy { it.lowercase() }
            val filtered = notes
                .filter { tag == null || it.tagList().any { t -> t.equals(tag, ignoreCase = true) } }
                .filter {
                    q.isBlank() || it.title.contains(q, ignoreCase = true) ||
                        it.content.contains(q, ignoreCase = true) ||
                        it.tagList().any { t -> t.contains(q, ignoreCase = true) }
                }
                .sortedWith(
                    when (sort) {
                        SortMode.TITLE_ASC -> compareBy { it.title.lowercase() }
                        SortMode.TITLE_DESC -> compareByDescending { it.title.lowercase() }
                        SortMode.CREATED_NEWEST -> compareByDescending { it.createdAt }
                        SortMode.CREATED_OLDEST -> compareBy { it.createdAt }
                        SortMode.UPDATED_NEWEST -> compareByDescending { it.updatedAt }
                        SortMode.UPDATED_OLDEST -> compareBy { it.updatedAt }
                    }
                )
            NoteListUiState(
                notes = filtered,
                query = q,
                selectedTag = tag,
                availableTags = allTags,
                sortMode = sort
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NoteListUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun toggleTag(tag: String?) {
        selectedTag.value = if (selectedTag.value == tag) null else tag
    }

    fun setSortMode(mode: SortMode) {
        sortMode.value = mode
        prefs.edit().putString(KEY_SORT, mode.name).apply()
    }

    suspend fun getNote(id: Long): Note? = withContext(Dispatchers.IO) { dao.getById(id) }

    fun saveNote(id: Long, title: String, content: String, tags: List<String>, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val existing = if (id != 0L) dao.getById(id) else null
            val note = Note(
                id = id,
                title = title.ifBlank { "Untitled" },
                content = content,
                tags = Note.tagsToString(tags),
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
            val savedId = dao.upsert(note)
            withContext(Dispatchers.Main) { onSaved(if (id != 0L) id else savedId) }
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.getById(id)?.let { dao.delete(it) }
        }
    }

    fun importNote(title: String, content: String) {
        saveNote(0L, title, content, emptyList())
    }

    private companion object {
        const val KEY_SORT = "sort_mode"
    }
}
