# gestionU

Application Android de gestion des étudiants réalisée avec Kotlin et Jetpack Compose.

## Fonctionnalités
- Accueil
- Connexion (démo locale)
- Inscription d'un étudiant
- Recherche par nom, prénom ou matricule
- Liste et fiche détaillée des étudiants
- Modification et suppression d'un étudiant
- `Scaffold`, `TopAppBar`, `NavigationBar` (bottom bar) et `FloatingActionButton`
- Thème centralisé : couleurs, typographie et formes

## Ouvrir le projet
1. Décompresser `gestionU.zip`.
2. Ouvrir le dossier `gestionU` dans Android Studio.
3. Laisser Android Studio synchroniser Gradle.
4. Lancer l'application sur un émulateur ou un téléphone Android.

## Identifiants de démonstration
L'écran Connexion est une démonstration sans serveur :
- Email : `admin@gestionu.com`
- Mot de passe : `123456`

Les données des étudiants sont conservées en mémoire pendant l'exécution. Une base de données Room ou un serveur peut être ajouté pour une version persistante.

## Publier sur GitHub
Dans le terminal Android Studio, depuis le dossier du projet :

```bash
git init
git add .
git commit -m "Initialisation du projet gestionU"
git branch -M main
git remote add origin https://github.com/VOTRE-PSEUDO/gestionU.git
git push -u origin main
```

Si un dépôt distant existe déjà et que tu veux mettre à jour son contenu :

```bash
git add .
git commit -m "Mise à jour de gestionU"
git push
```

Remplace `VOTRE-PSEUDO` par ton nom d'utilisateur GitHub. Crée d'abord un dépôt vide nommé `gestionU` sur GitHub.
