package com.tiagogreevesemiblocks.notepad

import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.tiagogreevesemiblocks.notepad.ui.AppNavigation
import com.tiagogreevesemiblocks.notepad.ui.NotesViewModel
import com.tiagogreevesemiblocks.notepad.ui.theme.NotepadTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val viewModel: NotesViewModel by viewModels()

    private val openFileLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) importFromUri(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NotepadTheme {
                AppNavigation(
                    viewModel = viewModel,
                    onImportFile = {
                        openFileLauncher.launch(arrayOf("text/*", "application/json", "application/octet-stream"))
                    }
                )
            }
        }
    }

    private fun importFromUri(uri: Uri) {
        val resolver = contentResolver
        lifecycleScope.launch(Dispatchers.IO) {
            val displayName = queryDisplayName(resolver, uri)
            val text = runCatching {
                resolver.openInputStream(uri)?.use { stream ->
                    stream.readBytes().toString(Charsets.UTF_8)
                }
            }.getOrNull() ?: ""
            val title = displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
                ?: text.lineSequence().firstOrNull { it.isNotBlank() }?.take(60)?.trim()
                ?: getString(R.string.imported_note)
            withContext(Dispatchers.Main) {
                viewModel.importNote(title, text)
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.imported_toast, title),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun queryDisplayName(resolver: android.content.ContentResolver, uri: Uri): String? =
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor: Cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
                }
        }.getOrNull()
}
