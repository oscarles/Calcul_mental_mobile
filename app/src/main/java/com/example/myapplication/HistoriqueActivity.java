package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class HistoriqueActivity extends AppCompatActivity {

    public static final String EXTRA_DERNIER_SCORE = "dernier_score";
    private static final String[] MEDAILLES = {"🥇", "🥈", "🥉"};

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

        int dernierScore = getIntent().getIntExtra(EXTRA_DERNIER_SCORE, -1);

        ListView listeScores = findViewById(R.id.liste_scores);
        TextView texteVide   = findViewById(R.id.text_vide);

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
        List<Boolean> estDernierScore = new ArrayList<>();

        for (int i = 0; i < scores.size(); i++) {
            ScoreDbHelper.ScoreEntry entry = scores.get(i);
            String medaille = i < MEDAILLES.length ? MEDAILLES[i] : (i + 1) + ".";
            lignes.add(getString(R.string.historique_ligne, medaille, entry.nom, entry.score));
            estDernierScore.add(dernierScore >= 0 && entry.score == dernierScore);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_1, lignes) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView,
                                @NonNull ViewGroup parent) {
                View vue = super.getView(position, convertView, parent);
                if (estDernierScore.get(position)) {
                    vue.setBackgroundColor(Color.parseColor("#33C4A000"));
                    ((TextView) vue.findViewById(android.R.id.text1))
                            .setTextColor(Color.parseColor("#C4A000"));
                } else {
                    vue.setBackgroundColor(Color.TRANSPARENT);
                    ((TextView) vue.findViewById(android.R.id.text1))
                            .setTextColor(Color.GRAY);
                }
                return vue;
            }
        };
        listeScores.setAdapter(adapter);
    }
}
