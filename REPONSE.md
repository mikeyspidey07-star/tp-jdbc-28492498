# REPONSES.md — TP JDBC Maven « IsepCash »

Salif CAMARA · matricule 28492498 · ISEP Amadou Trawaré · Back-End Web Development, promo 7

## Partie 1 — Projet Maven

1. groupId identifie l'organisation/le groupe qui produit le projet (ici `sn.isep.dbe`), artifactId est le nom du projet/module (`isepcash-jdbc`), version est la version de l'artefact (`1.0-SNAPSHOT` = version en cours de développement). Ensemble, ces trois valeurs (les « coordonnées ») identifient de façon unique un artefact Maven, notamment une dépendance.
2. Dans le dépôt local Maven, dans le dossier de l'utilisateur : `C:\Users\Sano\.m2\repository\com\mysql\mysql-connector-j\9.1.0\mysql-connector-j-9.1.0.jar`
3. Avec `mvn dependency:tree`, on voit apparaître **`com.google.protobuf:protobuf-java`** (dépendance transitive). Elle n'est pas écrite dans notre pom : c'est `mysql-connector-j` qui en a besoin (protocole/format de messages) et Maven la télécharge automatiquement.
4. `target/` contient les fichiers générés par la compilation : `classes/` (fichiers `.class`), éventuellement `maven-status/`, etc. On ne le pousse pas car ce sont des fichiers générés, reconstructibles par `mvn compile`, qui alourdissent le dépôt et créent des conflits inutiles. Le fichier `.gitignore` contient la ligne `target/`.

## Partie 2 — Connexion JDBC

5. Message de l'exception obtenu :
   `Exception in thread "main" java.sql.SQLException: Access denied for user 'isep'@'localhost' (using password: YES)`
   MySQL refuse la connexion car l'utilisateur `isep` n'est pas accepté avec ce mot de passe (`using password: YES` indique qu'un mot de passe a bien été envoyé). Si MySQL est arrêté, on obtient plutôt `Communications link failure`.
6. Sans la dépendance, la compilation passe (on n'utilise que `java.sql`), mais à l'exécution : `java.sql.SQLException: No suitable driver found for jdbc:mysql://localhost:3306/isepcash...`. Explication : `DriverManager` ne trouve aucun pilote capable de gérer une URL `jdbc:mysql:`, car le JAR du pilote n'est plus dans le classpath.
7. Parce que GitHub conserve l'historique : même supprimé plus tard, un mot de passe reste lisible dans les anciens commits, et un dépôt peut être cloné, partagé ou rendu public. Des robots scannent GitHub pour récupérer les secrets. On pousse plutôt un fichier modèle (`db.properties.example`) et on met le vrai fichier dans `.gitignore`.

## Partie 3 — CREATE TABLE

8. `DROP TABLE IF EXISTS compte` garantit un point de départ propre et rend le programme relançable. Sans cette ligne, au deuxième lancement le `CREATE TABLE` échoue : `Table 'compte' already exists` (`SQLSyntaxErrorException`).
9. Parce que `SHOW COLUMNS` renvoie des lignes (un `ResultSet`) à lire. `executeUpdate` sert aux requêtes qui renvoient un nombre de lignes touchées (`CREATE`, `INSERT`, `UPDATE`...) et lèverait une exception avec une requête qui produit un résultat.

## Partie 4 — INSERT

10. Sans vérification préalable, le doublon sur la clé primaire provoque `java.sql.SQLIntegrityConstraintViolationException: Duplicate entry '771234567' for key 'compte.PRIMARY'`.
11. `Ndeye N'Diaye` contient une apostrophe qui ferme prématurément la chaîne SQL : `VALUES ('...', 'Ndeye N'Diaye', ...)` est une requête mal formée → `SQLSyntaxErrorException` (erreur de syntaxe SQL). C'est aussi une faille d'injection SQL : on concatène des données non maîtrisées dans la requête. Les requêtes préparées règleront cela.

## Partie 5 — SELECT

12. L'appel lève `SQLException` (« Before start of result set ») : le curseur est placé avant la première ligne, il faut appeler `rs.next()` d'abord.
13. Le numéro est clé primaire : la requête renvoie au plus une lign. Un `if (rs.next())` suffit, un `while` serait inutile.
14. Le SGBD est optimisé pour agréger les données (index, pas de transfert réseau) : on ne transfère qu'une ligne par type au lieu de toutes les lignes, c'est plus rapide, consomme moins de mémoire et moins de réseau, et le calcul est fait au plus près des données.

## Partie 6 — UPDATE

15. `solde = solde + 50000` est exécuté de façon atomique par MySQL. Lire puis écrire en Java crée un risque de concurrence : si deux opérations lisent le même solde en même temps, l'une écrase l'autre (mise à jour perdue). C'est aussi un seul aller-retour réseau au lieu de deux.
16. Sans `WHERE`, **tous** les comptes auraient reçu le bonus. On l'aurait remarqué à la valeur renvoyée : 5 lignes (ou plus) au lieu de 2, et à la liste affichée où les soldes STD/MAR auraient aussi changé.

## Partie 7 — DELETE

17. `DELETE FROM compte` supprime les lignes (avec ou sans `WHERE`), ligne par ligne, annulable dans une transaction, et conserve la structure et l'auto-incrément. `TRUNCATE TABLE compte` vide toute la table rapidement, sans `WHERE`, et remet les compteurs à zéro (opération DDL, non annulable). `DROP TABLE compte` supprime la table elle-même (structure + données).
18. Un `SELECT` avec le même `WHERE`(par exemple `SELECT * FROM compte WHERE ...`, ou `SELECT COUNT(*)`) pour vérifier quelles lignes seraient supprimées avant de lancer le `DELETE`.

## Partie 8 — ALTER TABLE

19. `ADD COLUMN ... NOT NULL DEFAULT 'Dakar'` : MySQL remplit les lignes existantes avec la valeur par défaut, donc tous valent `Dakar`. La colonne `courriel` (ex-`email`) a été créée sans `NOT NULL` ni `DEFAULT` : elle accepte `NULL`, et les anciennes lignes n'ont aucune valeur, donc `null`.
20. MySQL refuse : `Data too long for column 'titulaire' at row 1` (erreur 1265, ou 1406 selon le mode). C'est utile car il empêche de perdre existantes en réduisant une colonne trop petite pour son contenu.
21. `lister()` ne lit que `numero`, `titulaire`, `type`, `solde` (par `SELECT *` + noms de colonnes) : `courriel` n'y est pas utilisé, donc rien ne casse. Si on supprimait `solde`, `rs.getLong("solde")` dans `selectionner` lèverait une `SQLException` (colonne inconnue), et aussi `deposer`, `bonusParType`, `soldeAuMoins`, `statistiquesParType` (SUM(solde)), `supprimerSoldesNuls`, ainsi que le `INSERT` d'`ajouter`.