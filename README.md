# Calcul Mental — Jeu Android

Jeu de calcul mental pour Android. Le joueur résout des opérations générées
aléatoirement contre la montre ; chaque erreur (ou temps écoulé) coûte une vie.
À la fin de la partie, le score est enregistré et un classement affiche les
10 meilleurs.

## Captures d'écran

| Menu | Jeu | Game Over | Classement |
|:---:|:---:|:---:|:---:|
| ![Menu](docs/screenshots/acceuil.png) | ![Jeu](docs/screenshots/jeu.png) | ![Game Over](docs/screenshots/resultat.png) | ![Classement](docs/screenshots/score_classement.png) |

## Fonctionnalités

- **Menu principal** : Jouer / Meilleurs scores + toggle son 🔊/🔇.
- **Écran de jeu** :
  - calculs aléatoires sur les **4 opérations** (+, −, ×, ÷) ;
  - **division toujours entière** (sans reste, jamais de division par 0) ;
  - **difficulté progressive** : les nombres grandissent avec le score (4 niveaux) ;
  - **chrono** par calcul avec barre de temps orange ;
  - **vies** affichées en cœurs ❤️ et **score** en direct ;
  - **combo ×2** après 3 bonnes réponses d'affilée (indicateur 🔥) ;
  - **bonus de rapidité** : +1 pt si réponse rapide ;
  - **feedback** visuel (flash vert/rouge), **vibration** et **sons** sur chaque événement.
- **Fin de partie** : écran animé avec compteur de score, saisie du nom, enregistrement **SQLite**.
- **Classement** : top 10 avec médailles 🥇🥈🥉, dernier score surligné en or.
- **Multilingue** : français 🇫🇷, allemand 🇩🇪, anglais 🇬🇧 (selon la langue du téléphone).

## Stack technique

| Élément | Choix |
|---------|-------|
| Langage | Java |
| UI | XML + Material 3 + ConstraintLayout |
| Min / Target SDK | 31 / 36 |
| Persistance | SQLite (`SQLiteOpenHelper`) |
| Sons | `ToneGenerator` (aucun fichier audio requis) |
| Tests | JUnit 4 (tests unitaires JVM) |

## Structure du projet

```
app/src/main/java/com/example/myapplication/
├── MainActivity.java          # Menu principal + toggle son
├── CalculatriceActivity.java  # Écran de jeu (chrono, vies, combo, feedback)
├── GameOverActivity.java      # Écran de fin animé (compteur de score)
├── HistoriqueActivity.java    # Classement des 10 meilleurs scores
├── GenerateurCalcul.java      # Logique de génération des calculs (testable)
├── ScoreDbHelper.java         # Accès à la base SQLite des scores
└── SoundManager.java          # Gestion des sons (ToneGenerator + préférence)

app/src/test/java/.../GenerateurCalculTest.java  # Tests unitaires (6 tests)
```

La **base SQLite** (`scores.db`, table `scores`) est stockée dans le stockage
privé de l'application sur l'appareil :
`/data/data/com.example.myapplication/databases/scores.db`.

## Niveaux de difficulté

| Score | Niveau | Add / Soustraction | Multiplication / Division |
|-------|--------|--------------------|---------------------------|
| 0–9   | 1      | nombres 1–10       | nombres 1–5               |
| 10–24 | 2      | nombres 1–25       | nombres 1–9               |
| 25–49 | 3      | nombres 1–50       | nombres 1–13              |
| 50+   | 4      | nombres 1–99       | nombres 1–20              |

## Lancer le projet

**Avec Android Studio** : ouvrir le dossier, puis `Run ▶` sur un émulateur ou
un appareil (Android 12 / API 31 minimum).

**En ligne de commande** :

```bash
./gradlew assembleDebug      # génère l'APK debug
./gradlew testDebugUnitTest  # lance les tests unitaires
```

L'APK est généré dans `app/build/outputs/apk/debug/`.

## Documentation

Le cahier des charges complet est disponible : `CAHIER_DES_CHARGES.md` (et `.pdf`).
