package com.local.carteetu.model

data class StudentInfo(
    val nom: String = "",
    val prenom: String = "",
    val matricule: String = "",
    val section: String = "",
    val groupe: String = "",
    val niveau: String = "",
    val specialite: String = "",
    val anneeUniversitaire: String = "",
    val frontPhotoPath: String? = null,
    val backPhotoPath: String? = null
)

data class Note(
    val id: String,
    val matiere: String,
    val semestre: String,
    val noteTd: String = "",
    val noteTp: String = "",
    val noteExamen: String = "",
    val moyenne: String = ""
)

data class CoursSeance(
    val id: String,
    val jour: String,
    val heureDebut: String,
    val heureFin: String,
    val matiere: String,
    val type: String,
    val salle: String,
    val enseignant: String = ""
)

data class Absence(
    val id: String,
    val date: String,
    val matiere: String,
    val justifiee: Boolean = false,
    val remarque: String = ""
)
