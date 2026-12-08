package com.local.carteetu.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import com.local.carteetu.model.Absence
import com.local.carteetu.model.CoursSeance
import com.local.carteetu.model.Note
import com.local.carteetu.model.StudentInfo
import java.util.UUID

/**
 * Tout est stocké en local (SharedPreferences), aucune connexion réseau.
 */
class LocalRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("carte_etudiante_prefs", Context.MODE_PRIVATE)

    // ---------- Informations étudiant ----------

    fun getStudentInfo(): StudentInfo {
        val json = prefs.getString(KEY_STUDENT, null) ?: return StudentInfo()
        val o = JSONObject(json)
        return StudentInfo(
            nom = o.optString("nom"),
            prenom = o.optString("prenom"),
            matricule = o.optString("matricule"),
            section = o.optString("section"),
            groupe = o.optString("groupe"),
            niveau = o.optString("niveau"),
            specialite = o.optString("specialite"),
            anneeUniversitaire = o.optString("anneeUniversitaire"),
            frontPhotoPath = o.optString("frontPhotoPath").ifEmpty { null },
            backPhotoPath = o.optString("backPhotoPath").ifEmpty { null }
        )
    }

    fun saveStudentInfo(info: StudentInfo) {
        val o = JSONObject()
        o.put("nom", info.nom)
        o.put("prenom", info.prenom)
        o.put("matricule", info.matricule)
        o.put("section", info.section)
        o.put("groupe", info.groupe)
        o.put("niveau", info.niveau)
        o.put("specialite", info.specialite)
        o.put("anneeUniversitaire", info.anneeUniversitaire)
        o.put("frontPhotoPath", info.frontPhotoPath ?: "")
        o.put("backPhotoPath", info.backPhotoPath ?: "")
        prefs.edit().putString(KEY_STUDENT, o.toString()).apply()
    }

    // ---------- Notes ----------

    fun getNotes(): List<Note> {
        val arr = JSONArray(prefs.getString(KEY_NOTES, "[]"))
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Note(
                id = o.optString("id"),
                matiere = o.optString("matiere"),
                semestre = o.optString("semestre"),
                noteTd = o.optString("noteTd"),
                noteTp = o.optString("noteTp"),
                noteExamen = o.optString("noteExamen"),
                moyenne = o.optString("moyenne")
            )
        }
    }

    fun saveNotes(notes: List<Note>) {
        val arr = JSONArray()
        notes.forEach { n ->
            val o = JSONObject()
            o.put("id", n.id)
            o.put("matiere", n.matiere)
            o.put("semestre", n.semestre)
            o.put("noteTd", n.noteTd)
            o.put("noteTp", n.noteTp)
            o.put("noteExamen", n.noteExamen)
            o.put("moyenne", n.moyenne)
            arr.put(o)
        }
        prefs.edit().putString(KEY_NOTES, arr.toString()).apply()
    }

    fun upsertNote(note: Note) {
        val current = getNotes().toMutableList()
        val idx = current.indexOfFirst { it.id == note.id }
        if (idx >= 0) current[idx] = note else current.add(note)
        saveNotes(current)
    }

    fun deleteNote(id: String) {
        saveNotes(getNotes().filterNot { it.id == id })
    }

    // ---------- Emploi du temps ----------

    fun getSchedule(): List<CoursSeance> {
        val arr = JSONArray(prefs.getString(KEY_SCHEDULE, "[]"))
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            CoursSeance(
                id = o.optString("id"),
                jour = o.optString("jour"),
                heureDebut = o.optString("heureDebut"),
                heureFin = o.optString("heureFin"),
                matiere = o.optString("matiere"),
                type = o.optString("type"),
                salle = o.optString("salle"),
                enseignant = o.optString("enseignant")
            )
        }
    }

    fun saveSchedule(items: List<CoursSeance>) {
        val arr = JSONArray()
        items.forEach { c ->
            val o = JSONObject()
            o.put("id", c.id)
            o.put("jour", c.jour)
            o.put("heureDebut", c.heureDebut)
            o.put("heureFin", c.heureFin)
            o.put("matiere", c.matiere)
            o.put("type", c.type)
            o.put("salle", c.salle)
            o.put("enseignant", c.enseignant)
            arr.put(o)
        }
        prefs.edit().putString(KEY_SCHEDULE, arr.toString()).apply()
    }

    fun upsertSchedule(item: CoursSeance) {
        val current = getSchedule().toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) current[idx] = item else current.add(item)
        saveSchedule(current)
    }

    fun deleteSchedule(id: String) {
        saveSchedule(getSchedule().filterNot { it.id == id })
    }

    // ---------- Absences ----------

    fun getAbsences(): List<Absence> {
        val arr = JSONArray(prefs.getString(KEY_ABSENCES, "[]"))
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Absence(
                id = o.optString("id"),
                date = o.optString("date"),
                matiere = o.optString("matiere"),
                justifiee = o.optBoolean("justifiee"),
                remarque = o.optString("remarque")
            )
        }
    }

    fun saveAbsences(items: List<Absence>) {
        val arr = JSONArray()
        items.forEach { a ->
            val o = JSONObject()
            o.put("id", a.id)
            o.put("date", a.date)
            o.put("matiere", a.matiere)
            o.put("justifiee", a.justifiee)
            o.put("remarque", a.remarque)
            arr.put(o)
        }
        prefs.edit().putString(KEY_ABSENCES, arr.toString()).apply()
    }

    fun upsertAbsence(item: Absence) {
        val current = getAbsences().toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) current[idx] = item else current.add(item)
        saveAbsences(current)
    }

    fun deleteAbsence(id: String) {
        saveAbsences(getAbsences().filterNot { it.id == id })
    }

    companion object {
        private const val KEY_STUDENT = "student_info"
        private const val KEY_NOTES = "notes_list"
        private const val KEY_SCHEDULE = "schedule_list"
        private const val KEY_ABSENCES = "absences_list"

        fun newId(): String = UUID.randomUUID().toString()
    }
}
