package com.example.cuisine.data.sqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.cuisine.data.local.SeedData;

/**
 * Approche DIRECTE SQLite (Chapitre 3 : SQLiteOpenHelper + ContentValues + Cursor).
 *
 * Cette classe vient du guide "Base de données locale SQLite - Projet LocalCuisine".
 * Elle est INDÉPENDANTE de Room : fichier séparé "localcuisine.db" (Room utilise "cuisine.db"),
 * donc aucun conflit avec le reste de l'application.
 *
 * Tables : plats (F2, F4, F6), panier (F5), commandes (F7, F8), cuisiniers.
 * Rappel : le constructeur ne crée pas la base ; onCreate() s'exécute au premier
 * appel de getWritableDatabase() / getReadableDatabase().
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "localcuisine.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE plats (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT NOT NULL, " +
                "cuisinier TEXT NOT NULL, " +
                "prix REAL NOT NULL, " +
                "categorie TEXT, " +
                "description TEXT, " +
                "allergenes TEXT, " +
                "note REAL, " +
                "est_favori INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE panier (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "dish_id INTEGER NOT NULL, " +
                "nom TEXT NOT NULL, " +
                "prix REAL NOT NULL, " +
                "quantite INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE commandes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "mode_retrait TEXT, " +
                "adresse TEXT, " +
                "creneau TEXT, " +
                "total REAL, " +
                "statut TEXT)");

        db.execSQL("CREATE TABLE cuisiniers (" +
                "id INTEGER PRIMARY KEY, " +
                "nom TEXT NOT NULL, " +
                "specialite TEXT, " +
                "quartier TEXT, " +
                "ville TEXT, " +
                "latitude REAL, " +
                "longitude REAL, " +
                "note REAL, " +
                "annees_experience INTEGER, " +
                "livraison INTEGER DEFAULT 0, " +
                "presentation TEXT)");

        insererDonneesExemple(db);
    }

    /** Premier lancement : cuisiniers (avec localisation) et plats d'exemple, partagés avec Room (SeedData). */
    private void insererDonneesExemple(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            for (SeedData.CookSeed c : SeedData.COOKS) {
                ContentValues v = new ContentValues();
                v.put("id", c.id);
                v.put("nom", c.name);
                v.put("specialite", c.specialty);
                v.put("quartier", c.area);
                v.put("ville", "Casablanca");
                v.put("latitude", c.lat);
                v.put("longitude", c.lng);
                v.put("note", c.rating);
                v.put("annees_experience", c.years);
                v.put("livraison", c.delivery ? 1 : 0);
                v.put("presentation", c.bio);
                db.insert("cuisiniers", null, v);
            }
            for (SeedData.DishSeed d : SeedData.DISHES) {
                ContentValues v = new ContentValues();
                v.put("nom", d.name);
                v.put("cuisinier", SeedData.COOKS.get((int) d.cookId - 1).name);
                v.put("prix", d.price);
                v.put("categorie", d.category);
                v.put("description", d.description);
                v.put("note", d.rating);
                db.insert("plats", null, v);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Exemple de migration future vers la version 2 (ne pas passer DB_VERSION à 2
        // tant que cette migration n'est pas voulue).
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE plats ADD COLUMN image_uri TEXT");
        }
    }

    // =====================================================================
    // CUISINIERS (profil + localisation)
    // =====================================================================

    public Cursor getCuisiniersCursor() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, nom, specialite, quartier, ville, latitude, longitude, note, " +
                        "annees_experience, livraison, presentation FROM cuisiniers ORDER BY nom", null);
    }

    /** Plats d'un cuisinier donné (par son nom). */
    public Cursor getPlatsDuCuisinier(String nomCuisinier) {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, nom, prix, categorie, note FROM plats WHERE cuisinier = ? ORDER BY nom",
                new String[]{nomCuisinier});
    }

    // =====================================================================
    // PLATS (F2 catalogue, F4 détail, F6 favoris)
    // =====================================================================

    public long ajouterPlat(String nom, String cuisinier, double prix, String categorie,
                            String description, String allergenes, double note) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("cuisinier", cuisinier);
        v.put("prix", prix);
        v.put("categorie", categorie);
        v.put("description", description);
        v.put("allergenes", allergenes);
        v.put("note", note);
        return getWritableDatabase().insert("plats", null, v);
    }

    /** Liste de tous les plats (alias _id obligatoire pour SimpleCursorAdapter). */
    public Cursor getPlatsCursor() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, nom, cuisinier, prix, categorie, description, allergenes, note, est_favori " +
                        "FROM plats ORDER BY nom", null);
    }

    /** Plats d'une catégorie (requête paramétrée : jamais de concaténation de saisie). */
    public Cursor getPlatsParCategorie(String categorie) {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, nom, cuisinier, prix, categorie, note, est_favori " +
                        "FROM plats WHERE categorie = ? ORDER BY nom",
                new String[]{categorie});
    }

    /** Écran Favoris (F6). */
    public Cursor getFavorisCursor() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, nom, cuisinier, prix, note FROM plats " +
                        "WHERE est_favori = 1 ORDER BY nom", null);
    }

    /** Ajoute ou retire un plat des favoris (F4 / F6). */
    public int definirFavori(long platId, boolean favori) {
        ContentValues v = new ContentValues();
        v.put("est_favori", favori ? 1 : 0);
        return getWritableDatabase().update("plats", v, "id = ?",
                new String[]{String.valueOf(platId)});
    }

    public int modifierPlat(long id, String nom, String cuisinier, double prix, String categorie,
                            String description, String allergenes) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("cuisinier", cuisinier);
        v.put("prix", prix);
        v.put("categorie", categorie);
        v.put("description", description);
        v.put("allergenes", allergenes);
        return getWritableDatabase().update("plats", v, "id = ?",
                new String[]{String.valueOf(id)});
    }

    public int supprimerPlat(long id) {
        return getWritableDatabase().delete("plats", "id = ?",
                new String[]{String.valueOf(id)});
    }

    // =====================================================================
    // PANIER (F5)
    // =====================================================================

    /**
     * Ajoute un plat au panier. Si le plat y est déjà, sa quantité est augmentée
     * au lieu de créer une deuxième ligne.
     * @return l'id de la ligne du panier, ou -1 en cas d'échec
     */
    public long ajouterAuPanier(long dishId, String nom, double prix, int quantite) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery("SELECT id, quantite FROM panier WHERE dish_id = ?",
                new String[]{String.valueOf(dishId)});
        try {
            if (c.moveToFirst()) {
                long ligneId = c.getLong(c.getColumnIndexOrThrow("id"));
                int nouvelleQte = c.getInt(c.getColumnIndexOrThrow("quantite")) + quantite;
                return modifierQuantitePanier(ligneId, nouvelleQte) > 0 ? ligneId : -1;
            }
        } finally {
            c.close();   // ce Cursor est local : on le ferme nous-mêmes
        }
        ContentValues v = new ContentValues();
        v.put("dish_id", dishId);
        v.put("nom", nom);
        v.put("prix", prix);
        v.put("quantite", quantite);
        return db.insert("panier", null, v);
    }

    /** Lignes du panier pour un SimpleCursorAdapter (alias _id). */
    public Cursor getPanierCursor() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, dish_id, nom, prix, quantite FROM panier ORDER BY id", null);
    }

    /** Modifie la quantité ; une quantité <= 0 supprime la ligne. */
    public int modifierQuantitePanier(long ligneId, int quantite) {
        if (quantite <= 0) {
            return supprimerDuPanier(ligneId);
        }
        ContentValues v = new ContentValues();
        v.put("quantite", quantite);
        return getWritableDatabase().update("panier", v, "id = ?",
                new String[]{String.valueOf(ligneId)});
    }

    public int supprimerDuPanier(long ligneId) {
        return getWritableDatabase().delete("panier", "id = ?",
                new String[]{String.valueOf(ligneId)});
    }

    /** Vide tout le panier (sans condition : toutes les lignes sont supprimées). */
    public int viderPanier() {
        return getWritableDatabase().delete("panier", null, null);
    }

    public double getTotalPanier() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(prix * quantite), 0) FROM panier", null);
        try {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        } finally {
            c.close();
        }
    }

    // =====================================================================
    // COMMANDES (F7 validation, F8 historique / suivi)
    // =====================================================================

    /** Enregistre une commande ; statut conseillé : "EN_ATTENTE_ENVOI" hors ligne. */
    public long ajouterCommande(String modeRetrait, String adresse, String creneau,
                                double total, String statut) {
        ContentValues v = new ContentValues();
        v.put("mode_retrait", modeRetrait);
        v.put("adresse", adresse);
        v.put("creneau", creneau);
        v.put("total", total);
        v.put("statut", statut);
        return getWritableDatabase().insert("commandes", null, v);
    }

    public Cursor getCommandesCursor() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, mode_retrait, adresse, creneau, total, statut " +
                        "FROM commandes ORDER BY id DESC", null);
    }

    /** Commandes à renvoyer au retour du réseau. */
    public Cursor getCommandesParStatut(String statut) {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, mode_retrait, adresse, creneau, total, statut " +
                        "FROM commandes WHERE statut = ? ORDER BY id",
                new String[]{statut});
    }

    public int modifierStatutCommande(long id, String statut) {
        ContentValues v = new ContentValues();
        v.put("statut", statut);
        return getWritableDatabase().update("commandes", v, "id = ?",
                new String[]{String.valueOf(id)});
    }

    public int supprimerCommande(long id) {
        return getWritableDatabase().delete("commandes", "id = ?",
                new String[]{String.valueOf(id)});
    }
}
