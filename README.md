# Carte Étudiante (app locale, sans connexion)

Application Android (Kotlin + Jetpack Compose) 100% locale : aucune connexion réseau,
aucune page de connexion. Toutes les données sont saisies à la main et stockées sur
l'appareil (SharedPreferences + fichiers internes pour les photos).

## Fonctionnalités

- **Carte étudiante animée (flip)** : recto et verso sont deux photos que vous choisissez
  vous-même depuis la galerie (écran Profil). Un appui sur la carte la fait pivoter.
- **Profil** : formulaire pour saisir/modifier nom, prénom, matricule, section, groupe,
  niveau, spécialité, année universitaire, et les deux photos de la carte.
- **Notes** : ajout/édition/suppression de notes par matière et semestre.
- **Planning (emploi du temps)** : ajout/édition/suppression de séances, regroupées par jour.
- **Absences** : ajout/édition/suppression, avec statut justifiée/non justifiée.

## Ouvrir le projet

1. Ouvrez Android Studio (version récente, ex. Koala/Ladybug ou plus récent).
2. "Open" → sélectionnez le dossier `CarteEtudiante`.
3. Si Android Studio demande de régénérer le Gradle Wrapper (fichiers `gradlew`/`gradlew.bat`
   absents), laissez-le faire automatiquement, ou lancez :
   `gradle wrapper --gradle-version 8.7` depuis un terminal si vous avez Gradle installé.
4. Laissez le Gradle Sync se terminer (il télécharge les dépendances Compose/Navigation).
5. Lancez sur un appareil/émulateur (Run ▶), ou générez l'APK via
   `Build > Build Bundle(s) / APK(s) > Build APK(s)`.

## Structure

```
app/src/main/java/com/local/carteetu/
├── MainActivity.kt          (navigation bas de page : Carte / Profil / Notes / Planning / Absences)
├── model/Models.kt           (StudentInfo, Note, CoursSeance, Absence)
├── data/LocalRepository.kt   (lecture/écriture locale en JSON via SharedPreferences)
├── data/ImageStorage.kt      (copie des photos choisies dans le stockage interne)
└── ui/
    ├── CardScreen.kt         (carte flip recto/verso)
    ├── ProfileFormScreen.kt  (formulaire profil + sélection photos)
    ├── NotesScreen.kt
    ├── ScheduleScreen.kt
    └── AbsencesScreen.kt
```

## Personnalisation rapide

- Couleurs : `ui/theme/Color.kt`
- Nom de l'app : `res/values/strings.xml`
- Icône : `res/drawable/ic_launcher_foreground.xml` et `res/values/ic_launcher_background.xml`
  (régénérez proprement via Android Studio : clic droit sur `res` → New → Image Asset).
