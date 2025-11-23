# Projet Compilateur (L3 Informatique)

Auteurs : Guilherm CADRAN — Gwendal CARIOU — Nora CAMP

## Présentation

Ce projet implémente un compilateur pédagogique pour un langage simple. Il couvre les phases classiques :

- analyse lexicale et syntaxique (ANTRL / grammaire fournie),
- analyse sémantique,
- génération de code mnémonique (.gen) et code objet simplifié (.obj),
- gestion d'une table des symboles,
- compilation séparée (définitions / références / symboles externes — partiellement implémentée).

Le compilateur détecte les erreurs de typage, de portée et d'incompatibilité et produit des fichiers intermédiaires pour examen.

## Fonctionnalités principales

- Déclarations de variables et constantes
- Types simples et vérification de compatibilité
- Expressions arithmétiques et booléennes
- Appels de procédures avec gestion des paramètres (modes d'appel fixe / paramMode)
- Génération du code mnémonique (`.gen`) et code objet simplifié (`.obj`)
- Compilation séparée (partiellement — voir Limitations)

## Fichiers générés

- `.gen` : code mnémonique intermédiaire
- `.obj` : code objet simplifié
- fichiers de tables et tokens issus de l'analyse

## Structure du dépôt (repères)

- `cmpl/src/` : sources Java du compilateur (analyse, tables, génération)
- `cmpl/bin/` : scripts et sorties (ex. `g2java.bat`, `g2java.sh`)
- `cmpl/TestsProjet/` : jeux de tests et exemples `.pro`, `.gen`, `.objENS`
- `PtGen.java`, `Proj...` : fichiers utilitaires à la racine (selon version du projet)

Consultez `cmpl/src/` pour le cœur de l'implémentation.

## Prérequis

- Java JDK 11+ installé (ou la version adaptée indiquée par votre enseignant)
- `javac` et `java` disponibles dans le PATH

## Compilation (Windows PowerShell)

Voici une méthode générale pour compiler et exécuter le compilateur depuis la racine du projet :

```powershell
# Compiler les sources Java
javac -d cmpl/bin cmpl/src/*.java

# Lancer l'application principale (exemple : App)
java -cp cmpl/bin App
```

Remarques :
- Des scripts fournis (`cmpl/bin/g2java.bat`) peuvent automatiser certaines étapes — regardez-les pour des commandes spécifiques.
- Selon la structure précise de votre version, le nom de la classe principale peut différer (ex. `App`, `PtGen`, `ProgObjet`).

## Exemples d'utilisation

- Pour compiler un fichier source du langage pédagogique et générer `.gen` / `.obj`, lancez l'exécutable du compilateur en passant le fichier `.pro` en argument (voir la classe principale pour la syntaxe exacte).
- Les tests fournis se trouvent dans `cmpl/TestsProjet/`.

## Tests

- Les cas de test exemples accompagnent le dépôt dans `cmpl/TestsProjet/`.
- Pour chaque `.pro` vous trouverez parfois un `.gen` attendu ou un `.objENS` pour vérifier la sortie.

## Limitations connues

- La compilation séparée (`TransExt`) n'a pas été finalisée.
- Un problème subsiste sur la mise à jour des champs `paramMode` et `fixe` dans la table des symboles (`tabSymb`).
- Certaines améliorations prévues (badges, CI, documentation API) ne sont pas encore implémentées.

## Contribuer

- Forkez le dépôt, créez une branche feature/bugfix et ouvrez une pull request.
- Indiquez clairement : tests ajoutés, fichiers modifiés, et étapes pour reproduire.





