package com.local.carteetu.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.local.carteetu.data.ImageStorage
import com.local.carteetu.data.LocalRepository
import com.local.carteetu.model.StudentInfo

@Composable
fun ProfileFormScreen(repository: LocalRepository, onSaved: () -> Unit) {
    val context = LocalContext.current
    var info by remember { mutableStateOf(repository.getStudentInfo()) }

    val frontPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val path = ImageStorage.copyToInternal(context, it, "front_${System.currentTimeMillis()}.jpg")
            if (path != null) info = info.copy(frontPhotoPath = path)
        }
    }
    val backPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val path = ImageStorage.copyToInternal(context, it, "back_${System.currentTimeMillis()}.jpg")
            if (path != null) info = info.copy(backPhotoPath = path)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Profil étudiant", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(value = info.nom, onValueChange = { info = info.copy(nom = it) }, label = { Text("Nom") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = info.prenom, onValueChange = { info = info.copy(prenom = it) }, label = { Text("Prénom") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = info.matricule, onValueChange = { info = info.copy(matricule = it) }, label = { Text("Matricule") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = info.specialite, onValueChange = { info = info.copy(specialite = it) }, label = { Text("Spécialité") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = info.niveau, onValueChange = { info = info.copy(niveau = it) }, label = { Text("Niveau / Année") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = info.section, onValueChange = { info = info.copy(section = it) }, label = { Text("Section") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = info.groupe, onValueChange = { info = info.copy(groupe = it) }, label = { Text("Groupe") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = info.anneeUniversitaire, onValueChange = { info = info.copy(anneeUniversitaire = it) }, label = { Text("Année universitaire") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(8.dp))
        Text("Photos de la carte", style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { frontPicker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                Text(if (info.frontPhotoPath == null) "Choisir recto" else "Changer recto")
            }
            OutlinedButton(onClick = { backPicker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                Text(if (info.backPhotoPath == null) "Choisir verso" else "Changer verso")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                repository.saveStudentInfo(info)
                onSaved()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enregistrer")
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
