# Cuisine : projet Android complet (Java)

Catalogue de plats faits maison et commandes. MVVM + Repository, Room, Retrofit, géolocalisation, caméra, BroadcastReceiver.

## Ouvrir et lancer

1. Décompresser l'archive. Dans Android Studio : **File > Open** et choisir le dossier **Cuisine** (celui qui contient `settings.gradle`).
2. Attendre la synchronisation Gradle (Android Studio télécharge Gradle 8.2 et les bibliothèques ; une connexion Internet est nécessaire la première fois). Utiliser le JDK intégré à Android Studio (JDK 17).
3. Brancher un téléphone (débogage USB) ou lancer un émulateur, puis cliquer sur **Run**.
4. L'application est **100 % locale** : aucun serveur n'est nécessaire. Sur l'écran de connexion, appuyer sur **Créer un compte** (le compte est enregistré dans la base SQLite du téléphone) ou sur **Continuer en mode démo**.

## Base de données locale (SQLite)

Au premier lancement, la base est remplie avec des **données d'exemple fictives** (`data/local/SeedData.java`) : **9 cuisiniers de Casablanca** (quartier, coordonnées GPS, spécialité, note, années d'expérience, livraison) et **37 plats** rattachés à leur cuisinier. Chaque plat prend la position de son cuisinier, ce qui alimente l'écran « À proximité ». Pour tester ailleurs qu'à Casablanca (émulateur), régler la position de l'émulateur sur 33.5731, -7.5898. Les photos des plats sont des illustrations dans `res/drawable-nodpi` (à remplacer par de vraies photos de même nom).

Toutes les données sont stockées dans `cuisine.db` sur le téléphone (via Room) : comptes (mots de passe hachés SHA-256 + sel), plats, panier, favoris, commandes. Pour les voir : *View > Tool Windows > App Inspection > Database Inspector*.

Le drapeau `Constants.USE_REMOTE_API` (par défaut `false`) permet de repasser en mode API REST + serveur de test.

### SQLite en approche directe (exemple du cours)

`data/sqlite/DatabaseHelper.java` (`SQLiteOpenHelper`, base `localcuisine.db`, tables `plats`, `panier`, `commandes`) et `ui/cart/CartSqliteActivity.java` (`SimpleCursorAdapter` + `ListView`) illustrent l'approche directe du Chapitre 3. Indépendants de Room. Voir `2_Documents/SQLite_Direct/SQLite_Direct_Resume.md`.

## Serveur de test (facultatif, uniquement si USE_REMOTE_API = true)

```bash
cd mock-api
node server.js          # http://localhost:3000/api
```

- **Émulateur** : rien à faire (le projet utilise 10.0.2.2).
- **Téléphone en USB** : exécuter `adb reverse tcp:3000 tcp:3000` (à refaire à chaque branchement).
- **Téléphone en Wi-Fi** : dans `util/Constants.java`, remplacer `http://localhost:3000/api/` par `http://IP_DE_VOTRE_PC:3000/api/`.
- Inscription : les comptes créés sont gardés en mémoire par le serveur de test (perdus à son arrêt) ; le mot de passe est vérifié pour ces comptes.
- Connexion avec un e-mail non inscrit : compte de démonstration (cuisinier), n'importe quel mot de passe.

## Fonctionnalités (fiche de conception)

F1 Inscription / Connexion (même écran, bouton « Créer un compte ») · F2 Catalogue asynchrone · F3 À proximité (GPS) · F4 Détail + favoris · F5 Panier · F6 Favoris · F7 Validation de commande · F8 Historique + état d'envoi · F9 Nouveau plat + caméra · F10 BroadcastReceiver / réseau.

## Notes

- Le package est `com.example.cuisine` (modifiable via *Refactor > Rename*).
- Hors ligne, les commandes restent « En attente d'envoi » et sont renvoyées au retour du réseau.
- `usesCleartextTraffic="true"` sert au serveur de test en http ; à retirer avec une vraie API HTTPS.
- Si Android Studio signale un import manquant, utiliser Alt+Entrée.
