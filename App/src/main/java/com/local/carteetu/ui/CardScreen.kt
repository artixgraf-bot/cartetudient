package com.local.carteetu.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.local.carteetu.model.StudentInfo
import java.io.File

@Composable
fun CardScreen(
    student: StudentInfo,
    onNavigateAccueil: () -> Unit = {},
    onNavigateProfil: () -> Unit = {}
) {
    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "card_flip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .aspectRatio(0.6f) // format carte verticale (portrait), proche de la capture
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable { flipped = !flipped },
            contentAlignment = Alignment.Center
        ) {
            if (rotation <= 90f) {
                CardFace(photoPath = student.frontPhotoPath, placeholderText = "Recto\n(appuyez pour ajouter une photo dans Profil)")
            } else {
                Box(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                    CardFace(photoPath = student.backPhotoPath, placeholderText = "Verso\n(appuyez pour ajouter une photo dans Profil)")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        if (student.nom.isNotBlank() || student.prenom.isNotBlank()) {
            Text(
                text = "${student.prenom} ${student.nom}".trim(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = listOf(student.matricule, student.section, student.groupe)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onNavigateAccueil) {
                Text("Accueil")
            }
            OutlinedButton(onClick = onNavigateProfil) {
                Text("Profil")
            }
        }
    }
}

@Composable
private fun CardFace(photoPath: String?, placeholderText: String) {
    val bitmap = remember(photoPath) {
        photoPath?.let { path ->
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(path) else null
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = placeholderText,
                modifier = Modifier.padding(16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
