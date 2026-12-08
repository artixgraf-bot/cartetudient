package com.local.carteetu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.local.carteetu.data.LocalRepository
import com.local.carteetu.model.Note

@Composable
fun NotesScreen(repository: LocalRepository) {
    var notes by remember { mutableStateOf(repository.getNotes()) }
    var editing by remember { mutableStateOf<Note?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    fun refresh() { notes = repository.getNotes() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter une note")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Notes", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))

            if (notes.isEmpty()) {
                Text("Aucune note enregistrée. Appuyez sur + pour en ajouter.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(notes, key = { it.id }) { note ->
                        ElevatedCard {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(note.matiere, fontWeight = FontWeight.Bold)
                                    Row {
                                        IconButton(onClick = { editing = note; showDialog = true }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                                        }
                                        IconButton(onClick = { repository.deleteNote(note.id); refresh() }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                                        }
                                    }
                                }
                                Text("Semestre : ${note.semestre}")
                                Text("TD : ${note.noteTd}   TP : ${note.noteTp}   Examen : ${note.noteExamen}")
                                Text("Moyenne : ${note.moyenne}", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        NoteDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { note ->
                repository.upsertNote(note)
                refresh()
                showDialog = false
            }
        )
    }
}

@Composable
private fun NoteDialog(initial: Note?, onDismiss: () -> Unit, onSave: (Note) -> Unit) {
    var matiere by remember { mutableStateOf(initial?.matiere ?: "") }
    var semestre by remember { mutableStateOf(initial?.semestre ?: "") }
    var td by remember { mutableStateOf(initial?.noteTd ?: "") }
    var tp by remember { mutableStateOf(initial?.noteTp ?: "") }
    var examen by remember { mutableStateOf(initial?.noteExamen ?: "") }
    var moyenne by remember { mutableStateOf(initial?.moyenne ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Ajouter une note" else "Modifier la note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = matiere, onValueChange = { matiere = it }, label = { Text("Matière") })
                OutlinedTextField(value = semestre, onValueChange = { semestre = it }, label = { Text("Semestre") })
                OutlinedTextField(value = td, onValueChange = { td = it }, label = { Text("Note TD") })
                OutlinedTextField(value = tp, onValueChange = { tp = it }, label = { Text("Note TP") })
                OutlinedTextField(value = examen, onValueChange = { examen = it }, label = { Text("Note Examen") })
                OutlinedTextField(value = moyenne, onValueChange = { moyenne = it }, label = { Text("Moyenne") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    Note(
                        id = initial?.id ?: LocalRepository.newId(),
                        matiere = matiere,
                        semestre = semestre,
                        noteTd = td,
                        noteTp = tp,
                        noteExamen = examen,
                        moyenne = moyenne
                    )
                )
            }) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
