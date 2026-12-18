# StageConnect

Application Android native de gestion des stages de fin d'études (PFE). Elle met en relation **étudiants**, **professeurs** et **entreprises** autour des sujets de PFE.

## Fonctionnalités

**Étudiant**
- Inscription et connexion
- Recherche et tri des sujets
- Score de compatibilité entre ses compétences et celles du sujet
- Candidature avec lettre de motivation et suivi du statut (en attente, acceptée, refusée)
- Assistant virtuel à réponses prédéfinies

**Professeur et entreprise**
- Publication, modification et suppression de sujets
- Consultation des candidatures reçues
- Acceptation ou refus d'une candidature

## Technologies

Kotlin · XML · Android Studio · Room (SQLite) · Coroutines Kotlin · ViewBinding · Material Design 3 · RecyclerView

## Installer l'application

1. Téléchargez le fichier `app-debug.apk` depuis la section **Releases** du dépôt.
2. Ouvrez-le sur un téléphone Android et autorisez l'installation depuis cette source.
3. Si Play Protect affiche un avertissement, choisissez « Installer quand même ».

Pour ouvrir le projet : cloner le dépôt, l'ouvrir avec une version récente d'Android Studio, attendre la synchronisation Gradle, puis lancer l'application (minSdk 24).

## Comptes de test

Mot de passe pour tous : `password123`

| Rôle | Email |
|---|---|
| Étudiant | etudiant@stageconnect.com |
| Professeur | professeur@stageconnect.com |
| Entreprise | entreprise@stageconnect.com |

## Limites et perspectives

- Les données sont stockées localement sur le téléphone (pas de serveur).
- L'assistant fonctionne par mots-clés, ce n'est pas une IA générative.
- Perspectives : serveur et API pour partager les données, notifications, espace administrateur mobile, recommandation par une vraie IA.

## Auteure

Amal Hammami · Projet académique
