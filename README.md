# Calcul Mental — Jeu Android

Jeu de calcul mental pour Android. Le joueur résout des opérations générées
aléatoirement contre la montre ; chaque erreur (ou temps écoulé) coûte une vie.
À la fin de la partie, le score est enregistré et un classement affiche les
10 meilleurs.

## Fonctionnalités

- **Menu principal** : Jouer / Meilleurs scores.
- **Écran de jeu** :
  - calculs aléatoires sur les **4 opérations** (+, −, ×, ÷) ;
  - **division toujours entière** (sans reste, jamais de division par 0) ;
  - saisie de la réponse au clavier numérique ;
  - **chrono** par calcul avec barre de temps ;
  - **vies** affichées en cœurs ❤️ et **score** en direct ;
  - **feedback** visuel (flash vert/rouge) et **vibration** sur erreur.
- **Fin de partie** : saisie du nom et enregistrement en base **SQLite**.
- **Classement** : les 10 meilleurs scores triés par ordre décroissant.
- **Multilingue** : français et allemand (selon la langue du téléphone).

## Stack technique

| Élément | Choix |
|---------|-------|
| Langage | Java |
| UI | XML + Material 3 + ConstraintLayout |
| Min / Target SDK | 31 / 36 |
| Persistance | SQLite (`SQLiteOpenHelper`) |
| Tests | JUnit 4 (tests unitaires JVM) |

## Structure du projet

```
app/src/main/java/com/example/myapplication/
├── MainActivity.java          # Menu principal
├── CalculatriceActivity.java  # Écran de jeu (chrono, vies, score, feedback)
├── HistoriqueActivity.java    # Classement des 10 meilleurs scores
├── GenerateurCalcul.java      # Logique de génération des calculs (testable)
└── ScoreDbHelper.java         # Accès à la base SQLite des scores

app/src/test/java/.../GenerateurCalculTest.java  # Tests unitaires
```

La **base SQLite** (`scores.db`, table `scores`) est stockée dans le stockage
privé de l'application sur l'appareil :
`/data/data/com.example.myapplication/databases/scores.db`.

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

Le cahier des charges est disponible : `CAHIER_DES_CHARGES.md` (et `.pdf`).
