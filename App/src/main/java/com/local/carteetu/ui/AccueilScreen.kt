package com.local.carteetu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.local.carteetu.data.LocalRepository

private data class AccueilItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun AccueilScreen(
    repository: LocalRepository,
    onOpenSection: (String) -> Unit
) {
    val student = repository.getStudentInfo()
    val items = listOf(
        AccueilItem("Notes", "Consulter et modifier vos notes", Icons.Filled.ListAlt, "notes"),
        AccueilItem("Planning", "Votre emploi du temps", Icons.Filled.CalendarMonth, "edt"),
        AccueilItem("Absences", "Suivi de vos absences", Icons.Filled.EventBusy, "absences")
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Accueil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        if (student.nom.isNotBlank() || student.prenom.isNotBlank()) {
            Text(
                text = "Bonjour ${student.prenom} ${student.nom}".trim(),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items) { item ->
                ElevatedCard(onClick = { onOpenSection(item.route) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(item.icon, contentDescription = null, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(item.title, fontWeight = FontWeight.SemiBold)
                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }
    }
}
