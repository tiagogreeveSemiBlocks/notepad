# Notepad

A simple, fast notepad app for Android. Built with Kotlin and Jetpack Compose.

## Features

- Multiple notes with titles, stored on your device (Room database)
- Tags: add any number of tags to a note, filter the list by tag
- Sorting: by title (A-Z / Z-A), creation date, or last-updated date
- Search across titles, content, and tags
- Open notes from files: tap the folder icon in the top bar and pick a `.txt`/`.md`/text file — it becomes a note (title comes from the filename)
- Export: in the editor, tap the save icon to write the note back to a `.txt` file
- Autosave in the editor, delete with confirmation
- Material 3 UI with dynamic color on Android 12+

Runs on Android 7.0+ (API 24), including LineageOS.

## Building the APK

Requirements: JDK 17+ and Android Studio (or the Android SDK with `compileSdk 34`).

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Debug APKs are
signed automatically and can be installed directly on any device ("Install unknown
apps" permission may be needed from your file manager).

For a smaller, optimized release APK:

```bash
./gradlew assembleRelease
```

Note that release APKs need signing (Android Studio: Build > Generate Signed App
Bundle/APK) before they can be installed.

## Installing on your phone

1. Build the APK (or grab one from the releases page, if available)
2. Copy `app-debug.apk` to your phone (USB, cloud, etc.)
3. Open it from your file manager and allow installing from unknown sources when prompted

## Project layout

```
app/src/main/java/com/tiagogreevesemiblocks/notepad/
├── MainActivity.kt              # entry point, file import
├── data/                        # Room: Note entity, DAO, database
└── ui/
    ├── NotesViewModel.kt        # state, filtering, sorting, persistence
    ├── list/NoteListScreen.kt   # list, search, tag chips, sort menu
    ├── editor/NoteEditorScreen.kt
    └── theme/
```
