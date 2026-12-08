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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.local.carteetu.data.LocalRepository
import com.local.carteetu.model.Absence

@Composable
fun AbsencesScreen(repository: LocalRepository) {
    var items by remember { mutableStateOf(repository.getAbsences()) }
    var editing by remember { mutableStateOf<Absence?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    fun refresh() { items = repository.getAbsences() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter une absence")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Absences", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))

            if (items.isEmpty()) {
                Text("Aucune absence enregistrée. Appuyez sur + pour en ajouter.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items.sortedByDescending { it.date }, key = { it.id }) { a ->
                        ElevatedCard {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(a.date, fontWeight = FontWeight.Bold)
                                    Row {
                                        IconButton(onClick = { editing = a; showDialog = true }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                                        }
                                        IconButton(onClick = { repository.deleteAbsence(a.id); refresh() }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                                        }
                                    }
                                }
                                Text(a.matiere)
                                Text(if (a.justifiee) "Justifiée" else "Non justifiée")
                                if (a.remarque.isNotBlank()) Text(a.remarque)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AbsenceDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { a ->
                repository.upsertAbsence(a)
                refresh()
                showDialog = false
            }
        )
    }
}

@Composable
private fun AbsenceDialog(initial: Absence?, onDismiss: () -> Unit, onSave: (Absence) -> Unit) {
    var date by remember { mutableStateOf(initial?.date ?: "") }
    var matiere by remember { mutableStateOf(initial?.matiere ?: "") }
    var justifiee by remember { mutableStateOf(initial?.justifiee ?: false) }
    var remarque by remember { mutableStateOf(initial?.remarque ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Ajouter une absence" else "Modifier l'absence") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (ex: 12/11/2026)") })
                OutlinedTextField(value = matiere, onValueChange = { matiere = it }, label = { Text("Matière") })
                OutlinedTextField(value = remarque, onValueChange = { remarque = it }, label = { Text("Remarque (optionnel)") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = justifiee, onCheckedChange = { justifiee = it })
                    Text("Absence justifiée")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    Absence(
                        id = initial?.id ?: LocalRepository.newId(),
                        date = date,
                        matiere = matiere,
                        justifiee = justifiee,
                        remarque = remarque
                    )
                )
            }) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
