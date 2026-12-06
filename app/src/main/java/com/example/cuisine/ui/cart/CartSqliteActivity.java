package com.example.cuisine.ui.cart;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cuisine.R;
import com.example.cuisine.data.sqlite.DatabaseHelper;

/**
 * Écran de démonstration de l'approche directe SQLite (guide LocalCuisine + Chapitre 3).
 *  - SimpleCursorAdapter + ListView
 *  - clic    : +1 sur la quantité (update)
 *  - clic long : suppression avec confirmation (delete)
 *  - bouton  : ajoute un plat de test (insert)
 *  - rafraîchissement par changeCursor(), libération dans onDestroy()
 *
 * Indépendant de CartActivity (Room / MVVM) qui reste l'écran du panier de l'application.
 */
public class CartSqliteActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SimpleCursorAdapter adapter;
    private ListView listPanier;
    private TextView tvTotal;
    private int compteurTest = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart_sqlite);

        dbHelper = new DatabaseHelper(this);
        listPanier = findViewById(R.id.listPanier);
        tvTotal = findViewById(R.id.tvTotalSqlite);

        String[] from = {"nom", "quantite"};
        int[] to = {android.R.id.text1, android.R.id.text2};

        adapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,
                dbHelper.getPanierCursor(),
                from,
                to,
                0
        );
        listPanier.setAdapter(adapter);

        // Clic : +1 sur la quantité. Le paramètre "id" correspond à la colonne _id du Cursor.
        listPanier.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);   // ne pas le fermer ici
            String nomPlat = c.getString(c.getColumnIndexOrThrow("nom"));
            int qteActuelle = c.getInt(c.getColumnIndexOrThrow("quantite"));

            int lignes = dbHelper.modifierQuantitePanier(id, qteActuelle + 1);
            if (lignes > 0) {
                actualiserPanier();
                Toast.makeText(this, "Quantité mise à jour : " + nomPlat,
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Clic long : suppression avec confirmation utilisateur.
        listPanier.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setMessage("Supprimer cette ligne du panier ?")
                    .setPositiveButton("Oui", (d, w) -> {
                        if (dbHelper.supprimerDuPanier(id) > 0) actualiserPanier();
                    })
                    .setNegativeButton("Non", null)
                    .show();
            return true;
        });

        findViewById(R.id.btnAjouterTest).setOnClickListener(v -> {
            long res = dbHelper.ajouterAuPanier(compteurTest, "Plat test " + compteurTest, 45.0, 1);
            compteurTest++;
            Toast.makeText(this, res != -1 ? "Plat ajouté" : "Échec", Toast.LENGTH_SHORT).show();
            actualiserPanier();
        });

        findViewById(R.id.btnViderSqlite).setOnClickListener(v -> {
            dbHelper.viderPanier();
            actualiserPanier();
        });

        actualiserTotal();
    }

    /** Après INSERT / UPDATE / DELETE : nouveau SELECT puis remplacement du Cursor. */
    private void actualiserPanier() {
        adapter.changeCursor(dbHelper.getPanierCursor());   // ferme l'ancien Cursor
        actualiserTotal();
    }

    private void actualiserTotal() {
        tvTotal.setText(String.format(java.util.Locale.getDefault(), "Total : %.2f", dbHelper.getTotalPanier()));
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        if (dbHelper != null) dbHelper.close();
        super.onDestroy();
    }
}
