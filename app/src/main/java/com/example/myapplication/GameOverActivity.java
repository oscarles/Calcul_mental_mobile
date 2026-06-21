package com.example.myapplication;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Écran de fin de partie animé.
 * Séquence : titre apparaît → score monte de 0 → champ nom glisse → on enregistre.
 */
public class GameOverActivity extends AppCompatActivity {

    public static final String EXTRA_SCORE = "score";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_over);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int score = getIntent().getIntExtra(EXTRA_SCORE, 0);

        TextView textTitre   = findViewById(R.id.text_game_over_titre);
        TextView textScore   = findViewById(R.id.text_score_valeur);
        TextView textPts     = findViewById(R.id.text_pts_label);
        View sectionNom      = findViewById(R.id.section_nom);
        EditText editNom     = findViewById(R.id.edit_nom);
        Button boutonSauver  = findViewById(R.id.bouton_sauvegarder);

        // 1) Titre : fade in + scale avec overshoot
        textTitre.setScaleX(0.4f);
        textTitre.setScaleY(0.4f);
        textTitre.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(600)
                .setInterpolator(new OvershootInterpolator(2f))
                .start();

        // 2) Valeur du score : fade in après 500 ms
        textScore.animate()
                .alpha(1f)
                .setStartDelay(500)
                .setDuration(300)
                .withEndAction(() -> {
                    // 3) Compteur 0 → score final
                    int duree = Math.min(1600, Math.max(600, score * 40));
                    ValueAnimator compteur = ValueAnimator.ofInt(0, score);
                    compteur.setDuration(duree);
                    compteur.setInterpolator(new DecelerateInterpolator());
                    compteur.addUpdateListener(a ->
                            textScore.setText(String.valueOf(a.getAnimatedValue())));
                    compteur.addListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            // 4) Libellé "pts" + section nom glissent vers le haut
                            textPts.animate().alpha(1f).setDuration(300).start();
                            sectionNom.setVisibility(View.VISIBLE);
                            sectionNom.setTranslationY(60f);
                            sectionNom.animate()
                                    .alpha(1f).translationY(0f)
                                    .setDuration(400)
                                    .setInterpolator(new DecelerateInterpolator())
                                    .start();
                        }
                    });
                    compteur.start();
                })
                .start();

        boutonSauver.setOnClickListener(v -> {
            String nom = editNom.getText().toString().trim();
            if (nom.isEmpty()) nom = getString(R.string.game_over_nom_defaut);
            new ScoreDbHelper(this).ajouterScore(nom, score);

            Intent intent = new Intent(this, HistoriqueActivity.class);
            intent.putExtra(HistoriqueActivity.EXTRA_DERNIER_SCORE, score);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}
