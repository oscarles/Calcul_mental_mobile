package com.example.myapplication;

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

        ArrayAdapter<ScoreDbHelper.ScoreEntry> adapter =
                new ArrayAdapter<ScoreDbHelper.ScoreEntry>(
                        this, android.R.layout.simple_list_item_2, scores) {

            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView,
                                @NonNull ViewGroup parent) {
                View vue = super.getView(position, convertView, parent);
                TextView text1 = vue.findViewById(android.R.id.text1);
                TextView text2 = vue.findViewById(android.R.id.text2);

                ScoreDbHelper.ScoreEntry entry = scores.get(position);
                String medaille = position < MEDAILLES.length
                        ? MEDAILLES[position] : (position + 1) + ".";

                text1.setText(getString(R.string.historique_ligne,
                        medaille, entry.nom, entry.score));
                text2.setText(entry.date.isEmpty()
                        ? "" : "📅 " + entry.date);

                boolean estDernier = dernierScore >= 0
                        && entry.score == dernierScore;
                if (estDernier) {
                    vue.setBackgroundColor(Color.parseColor("#33C4A000"));
                    text1.setTextColor(Color.parseColor("#C4A000"));
                    text2.setTextColor(Color.parseColor("#C4A000"));
                } else {
                    vue.setBackgroundColor(Color.TRANSPARENT);
                    text1.setTextColor(Color.DKGRAY);
                    text2.setTextColor(Color.GRAY);
                }
                return vue;
            }
        };

        listeScores.setAdapter(adapter);
    }
}
