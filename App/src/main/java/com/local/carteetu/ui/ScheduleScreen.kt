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
import com.local.carteetu.model.CoursSeance

private val JOURS = listOf("Samedi", "Dimanche", "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi")

@Composable
fun ScheduleScreen(repository: LocalRepository) {
    var items by remember { mutableStateOf(repository.getSchedule()) }
    var editing by remember { mutableStateOf<CoursSeance?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    fun refresh() { items = repository.getSchedule() }

    val grouped = remember(items) {
        items.groupBy { it.jour }.toSortedMap(compareBy { JOURS.indexOf(it).let { i -> if (i < 0) 99 else i } })
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter une séance")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Emploi du temps", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))

            if (items.isEmpty()) {
                Text("Aucune séance enregistrée. Appuyez sur + pour en ajouter.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    grouped.forEach { (jour, seances) ->
                        item {
                            Text(jour, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(seances.sortedBy { it.heureDebut }, key = { it.id }) { c ->
                            ElevatedCard {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${c.heureDebut} - ${c.heureFin}", fontWeight = FontWeight.SemiBold)
                                        Row {
                                            IconButton(onClick = { editing = c; showDialog = true }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                                            }
                                            IconButton(onClick = { repository.deleteSchedule(c.id); refresh() }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                                            }
                                        }
                                    }
                                    Text(c.matiere)
                                    Text("${c.type} · Salle ${c.salle}")
                                    if (c.enseignant.isNotBlank()) Text(c.enseignant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        ScheduleDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { c ->
                repository.upsertSchedule(c)
                refresh()
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleDialog(initial: CoursSeance?, onDismiss: () -> Unit, onSave: (CoursSeance) -> Unit) {
    var jour by remember { mutableStateOf(initial?.jour ?: JOURS.first()) }
    var debut by remember { mutableStateOf(initial?.heureDebut ?: "") }
    var fin by remember { mutableStateOf(initial?.heureFin ?: "") }
    var matiere by remember { mutableStateOf(initial?.matiere ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: "Cours") }
    var salle by remember { mutableStateOf(initial?.salle ?: "") }
    var enseignant by remember { mutableStateOf(initial?.enseignant ?: "") }
    var jourMenuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Ajouter une séance" else "Modifier la séance") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = jourMenuOpen, onExpandedChange = { jourMenuOpen = it }) {
                    OutlinedTextField(
                        value = jour,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jour") },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = jourMenuOpen, onDismissRequest = { jourMenuOpen = false }) {
                        JOURS.forEach { j ->
                            DropdownMenuItem(text = { Text(j) }, onClick = { jour = j; jourMenuOpen = false })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = debut, onValueChange = { debut = it }, label = { Text("Heure début") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fin, onValueChange = { fin = it }, label = { Text("Heure fin") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = matiere, onValueChange = { matiere = it }, label = { Text("Matière") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type (Cours/TD/TP)") })
                OutlinedTextField(value = salle, onValueChange = { salle = it }, label = { Text("Salle") })
                OutlinedTextField(value = enseignant, onValueChange = { enseignant = it }, label = { Text("Enseignant (optionnel)") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    CoursSeance(
                        id = initial?.id ?: LocalRepository.newId(),
                        jour = jour,
                        heureDebut = debut,
                        heureFin = fin,
                        matiere = matiere,
                        type = type,
                        salle = salle,
                        enseignant = enseignant
                    )
                )
            }) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
