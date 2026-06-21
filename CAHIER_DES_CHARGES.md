# Cahier des charges — Jeu de calcul mental (application mobile Android)

| | |
|---|---|
| **Nom du projet** | MyApplication — Jeu de calcul mental |
| **Type** | Application mobile Android (jeu) |
| **Plateforme** | Android (minSdk 31 / targetSdk 36) |
| **Langage** | Java |
| **Persistance** | SQLite (base de données locale) |
| **Date** | 2026-06-21 |
| **Version du document** | 1.0 |

---

## 1. Présentation et objectif

L'application est un **jeu de calcul mental** sur téléphone. Le joueur doit
résoudre des opérations arithmétiques générées aléatoirement, le plus
rapidement et le plus longtemps possible. Le joueur dispose d'un nombre limité
de vies ; chaque mauvaise réponse coûte une vie. Quand toutes les vies sont
perdues, le score est enregistré (avec le nom du joueur) dans une base de
données locale, et les meilleurs scores sont consultables dans un classement.

### Objectifs fonctionnels
- Proposer une boucle de jeu simple et rejouable.
- Mémoriser durablement les scores via une base SQLite.
- Offrir un classement des **10 meilleurs scores**.
- Être disponible en **au moins 2 langues**.

---

## 2. Périmètre / Architecture des écrans

L'application est composée de **3 écrans** (Activities Android) :

| Écran | Activity | Rôle |
|-------|----------|------|
| Menu principal | `MainActivity` | Point d'entrée, navigation |
| Écran de jeu | `CalculatriceActivity` | Boucle de jeu, saisie des réponses |
| Classement (highscore) | `HistoriqueActivity` | Affichage des 10 meilleurs scores |

```
        ┌──────────────────┐
        │  Menu principal  │
        └───────┬──────────┘
                │
        ┌───────┴────────┐
        ▼                ▼
 ┌─────────────┐  ┌──────────────┐
 │ Écran de jeu│  │  Classement  │
 └──────┬──────┘  └──────────────┘
        │ (game over → saisie nom → enregistrement)
        └──────────────► SQLite
```

---

## 3. Exigences fonctionnelles

### 3.1 Écran : Menu principal (`MainActivity`)

| Réf. | Exigence | Priorité |
|------|----------|----------|
| MENU-1 | Un bouton **« Jouer »** qui ouvre l'écran de jeu (`CalculatriceActivity`). | Indispensable |
| MENU-2 | Un bouton **« Meilleurs scores »** qui ouvre l'écran de classement (`HistoriqueActivity`). | Indispensable |
| MENU-3 | Le titre / nom de l'application est visible. | Souhaitable |
| MENU-4 | Tous les libellés sont traduits (voir §3.4 multilingue). | Indispensable |

### 3.2 Écran : Jeu (`CalculatriceActivity`)

| Réf. | Exigence | Priorité |
|------|----------|----------|
| JEU-1 | Génère des **calculs aléatoires** couvrant les **4 types d'opérations** : addition (+), soustraction (−), multiplication (×), division (÷). | Indispensable |
| JEU-2 | Pour la **division**, garantir que le résultat est **entier** (division entière sans reste : on ne propose une division que si le dividende est divisible par le diviseur, et le diviseur ≠ 0). | Indispensable |
| JEU-3 | Un **champ de saisie** permet à l'utilisateur d'entrer sa réponse à l'opération affichée (clavier numérique). | Indispensable |
| JEU-4 | Un bouton de **validation** soumet la réponse saisie. | Indispensable |
| JEU-5 | Si la réponse est **correcte** : le score augmente et un nouveau calcul est généré. | Indispensable |
| JEU-6 | Si la réponse est **incorrecte** : le nombre de vies diminue de 1. | Indispensable |
| JEU-7 | Un **menu / bandeau d'état** affiche en permanence le **nombre de vies restantes** et le **score** courant. | Indispensable |
| JEU-8 | Lorsque le nombre de vies atteint **0** (game over) : afficher une boîte de dialogue permettant à l'utilisateur de **saisir son nom**. | Indispensable |
| JEU-9 | À la validation du nom, **enregistrer le nom + le score** dans la base **SQLite**. | Indispensable |
| JEU-10 | Après enregistrement, rediriger vers le classement ou le menu principal. | Souhaitable |
| JEU-11 | Tous les libellés sont traduits (voir §3.4). | Indispensable |

#### Règles de génération des calculs
- Les opérandes sont tirés aléatoirement dans une plage définie (ex. 1 à 20, paramétrable).
- Le type d'opération est tiré aléatoirement parmi les 4.
- **Division** : tirer d'abord le diviseur (≠ 0) et le quotient, puis calculer le dividende = diviseur × quotient — ainsi la division tombe toujours juste.
- La réponse attendue est calculée par l'application et comparée à la saisie de l'utilisateur.

#### Règles de score et de vies
- Nombre de vies initial : **3** (valeur paramétrable).
- Bonne réponse : **+1 point** (barème paramétrable).
- Mauvaise réponse : **−1 vie**.
- Fin de partie : vies = 0.

### 3.3 Écran : Classement / Meilleurs scores (`HistoriqueActivity`)

| Réf. | Exigence | Priorité |
|------|----------|----------|
| SCORE-1 | Afficher les **10 meilleurs scores**. | Indispensable |
| SCORE-2 | Les scores sont **triés par ordre décroissant** (du meilleur au moins bon). | Indispensable |
| SCORE-3 | Chaque ligne affiche au minimum le **nom du joueur** et son **score** (rang facultatif). | Indispensable |
| SCORE-4 | Les données proviennent de la base **SQLite**. | Indispensable |
| SCORE-5 | Un moyen de revenir au menu principal (bouton retour). | Souhaitable |
| SCORE-6 | Tous les libellés sont traduits (voir §3.4). | Indispensable |

### 3.4 Multilingue

| Réf. | Exigence | Priorité |
|------|----------|----------|
| LANG-1 | L'application est disponible en **au moins 2 langues**. | Indispensable |
| LANG-2 | Langue par défaut : **français** (`res/values/strings.xml`). | Indispensable |
| LANG-3 | Seconde langue : **allemand** (`res/values-de/`) — déjà présente dans le projet. | Indispensable |
| LANG-4 | Aucun texte affiché n'est codé en dur ; tous passent par les ressources `strings`. | Indispensable |
| LANG-5 | La langue suit le réglage système du téléphone (mécanisme natif Android). | Indispensable |

---

## 4. Exigences techniques

| Domaine | Choix |
|---------|-------|
| Langage | Java |
| SDK | minSdk 31, targetSdk 36, compileSdk 36 |
| UI | XML + AppCompat + Material + ConstraintLayout |
| Navigation | `Intent` entre Activities |
| Persistance | SQLite (`SQLiteOpenHelper`) |
| Évaluation d'expressions | Bibliothèque `exp4j` (déjà incluse) |
| Localisation | Ressources `values/` (fr) et `values-de/` (de) |

### 4.1 Modèle de données (SQLite)

Table `scores` :

| Colonne | Type | Description |
|---------|------|-------------|
| `id` | INTEGER PRIMARY KEY AUTOINCREMENT | Identifiant |
| `nom` | TEXT NOT NULL | Nom du joueur |
| `score` | INTEGER NOT NULL | Score réalisé |
| `date` | TEXT / INTEGER | Date de la partie (optionnel) |

**Requête classement** :
```sql
SELECT nom, score FROM scores ORDER BY score DESC LIMIT 10;
```

---

## 5. Exigences non fonctionnelles

| Réf. | Exigence |
|------|----------|
| NF-1 | **Performance** : génération du calcul et validation instantanées (< 100 ms ressenti). |
| NF-2 | **Persistance** : les scores survivent à la fermeture de l'application et au redémarrage du téléphone. |
| NF-3 | **Robustesse** : une saisie vide ou non numérique ne fait pas planter l'application (gérée comme erreur ou refusée). |
| NF-4 | **Ergonomie** : clavier numérique pour la saisie, boutons suffisamment grands (cible tactile ≥ 48 dp). |
| NF-5 | **Accessibilité** : contrastes lisibles, prise en charge du thème sombre (`values-night` présent). |
| NF-6 | **Compatibilité** : fonctionne sur Android 12 (API 31) et supérieur. |

---

## 6. Critères de validation (recette)

| # | Scénario de test | Résultat attendu |
|---|------------------|------------------|
| 1 | Lancer l'app | Le menu principal s'affiche avec 2 boutons. |
| 2 | Appuyer sur « Jouer » | L'écran de jeu s'ouvre avec un calcul, le score (0) et les vies (3). |
| 3 | Observer plusieurs calculs | Les 4 types d'opérations apparaissent ; aucune division n'a de reste. |
| 4 | Saisir une bonne réponse | Le score augmente, un nouveau calcul apparaît. |
| 5 | Saisir une mauvaise réponse | Le nombre de vies diminue de 1. |
| 6 | Perdre toutes les vies | Une boîte de saisie du nom apparaît. |
| 7 | Valider le nom | Le couple (nom, score) est enregistré en SQLite. |
| 8 | Ouvrir « Meilleurs scores » | Les 10 meilleurs scores s'affichent par ordre décroissant. |
| 9 | Changer la langue du téléphone (de) | Tous les textes s'affichent en allemand. |
| 10 | Fermer puis rouvrir l'app | Les scores enregistrés sont toujours présents. |

---

## 7. Hors périmètre (cette version)

- Mode multijoueur / en ligne.
- Synchronisation cloud des scores.
- Comptes utilisateurs / authentification.
- Niveaux de difficulté multiples (peut être une évolution future).
- Sons et effets visuels avancés.

---

## 8. Évolutions possibles (backlog)

- Plusieurs niveaux de difficulté (plages de nombres croissantes).
- Chronomètre / limite de temps par calcul.
- Bonus de score pour les bonnes réponses rapides ou les séries.
- Ajout d'autres langues.
- Partage du score.
