package com.tiagogreevesemiblocks.notepad.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.tiagogreevesemiblocks.notepad.ui.editor.NoteEditorScreen
import com.tiagogreevesemiblocks.notepad.ui.list.NoteListScreen

@Composable
fun AppNavigation(
    viewModel: NotesViewModel,
    onImportFile: () -> Unit
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "notes") {
        composable("notes") {
            NoteListScreen(
                viewModel = viewModel,
                onOpenNote = { id -> navController.navigate("editor/$id") },
                onNewNote = { navController.navigate("editor/0") },
                onImportFile = onImportFile
            )
        }
        composable(
            route = "editor/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { entry ->
            val noteId = entry.arguments?.getLong("noteId") ?: 0L
            NoteEditorScreen(
                noteId = noteId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
