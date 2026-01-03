package com.app.mynote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.mynote.ui.theme.MyNoteTheme

data class Note(val id: Int, var title: String, var content: String)

class NoteViewModel : ViewModel() {
    private val _notes = mutableStateListOf<Note>()
    val notes: List<Note> get() = _notes
    private var nextId = 0

    init {
        // Sample data
        addNote("Welcome to MyNote", "This is your first note! Tap the + button to add a new note.")
    }

    fun addNote(title: String, content: String) {
        _notes.add(Note(nextId++, title, content))
    }

    fun deleteNote(note: Note) {
        _notes.remove(note)
    }

    fun updateNote(note: Note, newTitle: String, newContent: String) {
        val index = _notes.indexOf(note)
        if (index != -1) {
            _notes[index] = _notes[index].copy(title = newTitle, content = newContent)
        }
    }

    fun getNoteById(id: Int): Note? {
        return _notes.find { it.id == id }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyNoteTheme {
                val navController = rememberNavController()
                val noteViewModel: NoteViewModel = viewModel()

                NavHost(navController = navController, startDestination = "noteList") {
                    composable("noteList") {
                        NoteListScreen(navController = navController, noteViewModel = noteViewModel)
                    }
                    composable("addNote") {
                        AddEditNoteScreen(navController = navController, noteViewModel = noteViewModel)
                    }
                    composable("editNote/{noteId}") {
                        val noteId = it.arguments?.getString("noteId")?.toIntOrNull()
                        val noteToEdit = noteId?.let { id -> noteViewModel.getNoteById(id) }
                        AddEditNoteScreen(navController = navController, noteViewModel = noteViewModel, noteToEdit = noteToEdit)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(navController: NavController, noteViewModel: NoteViewModel) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Notes") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("addNote") }) {
                Icon(Icons.Filled.Add, "Add new note")
            }
        }
    ) {\n        paddingValues ->
        if (noteViewModel.notes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No notes yet. Tap the + button to add one!")
            }
        } else {
            androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                items(noteViewModel.notes.size) { index ->
                    val note = noteViewModel.notes[index]
                    NoteCard(note = note, onEdit = { navController.navigate("editNote/${note.id}") }, onDelete = { noteViewModel.deleteNote(note) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditNoteScreen(navController: NavController, noteViewModel: NoteViewModel, noteToEdit: Note? = null) {
    var title by remember { mutableStateOf(noteToEdit?.title ?: "") }
    var content by remember { mutableStateOf(noteToEdit?.content ?: "") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (noteToEdit == null) "Add Note" else "Edit Note") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content") },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                if (noteToEdit == null) {
                    noteViewModel.addNote(title, content)
                } else {
                    noteViewModel.updateNote(noteToEdit, title, content)
                }
                navController.popBackStack()
            }, modifier = Modifier.fillMaxWidth()) {
                Text(if (noteToEdit == null) "Save Note" else "Update Note")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteCard(note: Note, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        onClick = onEdit
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = note.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = note.content, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Text("EDIT") }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDelete) { Text("DELETE") }
            }
        }
    }
}
