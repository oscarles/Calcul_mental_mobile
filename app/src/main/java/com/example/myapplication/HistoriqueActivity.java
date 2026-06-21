package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * Page classement : affiche les 10 meilleurs scores (nom + score) dans l'ordre
 * décroissant, lus depuis la base SQLite.
 */
public class HistoriqueActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_historique);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ListView listeScores = findViewById(R.id.liste_scores);
        TextView texteVide = findViewById(R.id.text_vide);

        Button boutonAccueil = findViewById(R.id.bouton_accueil);
        boutonAccueil.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        ScoreDbHelper dbHelper = new ScoreDbHelper(this);
        List<ScoreDbHelper.ScoreEntry> scores = dbHelper.getTop10();

        if (scores.isEmpty()) {
            texteVide.setText(R.string.historique_vide);
            texteVide.setVisibility(TextView.VISIBLE);
            listeScores.setVisibility(ListView.GONE);
            return;
        }

        List<String> lignes = new ArrayList<>();
        int rang = 1;
        for (ScoreDbHelper.ScoreEntry entry : scores) {
            lignes.add(getString(R.string.historique_ligne, rang, entry.nom, entry.score));
            rang++;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, lignes);
        listeScores.setAdapter(adapter);
    }
}
