package com.example.myapplication;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.progressindicator.LinearProgressIndicator;

public class CalculatriceActivity extends AppCompatActivity {

    private static final int VIES_DEPART = 3;
    private static final long TEMPS_PAR_CALCUL_MS = 8000L;
    private static final int BARRE_MAX = 1000;
    private static final int SEUIL_COMBO = 3;   // bonnes réponses d'affilée pour activer ×2

    private View rootJeu;
    private TextView textViewVies;
    private TextView textViewScore;
    private TextView textViewQuestion;
    private TextView textViewCombo;
    private TextView textPointsFlottants;
    private EditText editReponse;
    private LinearProgressIndicator barreTemps;

    private final GenerateurCalcul generateur = new GenerateurCalcul();
    private ScoreDbHelper dbHelper;
    private SoundManager soundManager;
    private Vibrator vibrator;
    private CountDownTimer chrono;

    private int vies = VIES_DEPART;
    private int score = 0;
    private int reponseAttendue = 0;
    private boolean partieTerminee = false;

    private int comboActuel = 0;      // bonnes réponses consécutives
    private boolean comboActif = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calculatrice);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new ScoreDbHelper(this);
        soundManager = new SoundManager(this);
        VibratorManager vm = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
        if (vm != null) vibrator = vm.getDefaultVibrator();

        rootJeu        = findViewById(R.id.root_jeu);
        textViewVies   = findViewById(R.id.text_vies);
        textViewScore  = findViewById(R.id.text_score);
        textViewQuestion = findViewById(R.id.text_question);
        textViewCombo  = findViewById(R.id.text_combo);
        editReponse    = findViewById(R.id.edit_reponse);
        barreTemps          = findViewById(R.id.time_bar);
        textPointsFlottants = findViewById(R.id.text_points_flottants);
        Button boutonValider = findViewById(R.id.bouton_valider);

        boutonValider.setOnClickListener(v -> validerReponse());
        editReponse.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) { validerReponse(); return true; }
            return false;
        });

        mettreAJourStatut();
        genererQuestion();
    }

    private void genererQuestion() {
        int niveauAvant = GenerateurCalcul.getNiveau(score > 0 ? score - 1 : 0);
        int niveauActuel = GenerateurCalcul.getNiveau(score);
        if (score > 0 && niveauActuel > niveauAvant) {
            Toast.makeText(this, getString(R.string.jeu_niveau_up, niveauActuel + 1),
                    Toast.LENGTH_SHORT).show();
        }

        GenerateurCalcul.Calcul calcul = generateur.genererCalcul(score);
        reponseAttendue = calcul.reponse;
        textViewQuestion.setText(calcul.affichage());
        editReponse.setText("");
        editReponse.requestFocus();
        demarrerChrono();
    }

    private void demarrerChrono() {
        if (chrono != null) chrono.cancel();
        barreTemps.setProgress(BARRE_MAX);
        chrono = new CountDownTimer(TEMPS_PAR_CALCUL_MS, 30L) {
            @Override
            public void onTick(long millisUntilFinished) {
                barreTemps.setProgress(
                        (int) (millisUntilFinished * BARRE_MAX / TEMPS_PAR_CALCUL_MS));
            }
            @Override
            public void onFinish() {
                barreTemps.setProgress(0);
                if (!partieTerminee) {
                    Toast.makeText(CalculatriceActivity.this,
                            R.string.jeu_temps_ecoule, Toast.LENGTH_SHORT).show();
                    reinitialiserCombo();
                    perdreVie();
                }
            }
        };
        chrono.start();
    }

    private void validerReponse() {
        if (partieTerminee) return;

        String saisie = editReponse.getText().toString().trim();
        if (saisie.isEmpty() || saisie.equals("-")) {
            Toast.makeText(this, R.string.jeu_saisie_vide, Toast.LENGTH_SHORT).show();
            return;
        }
        int reponse;
        try {
            reponse = Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.jeu_saisie_invalide, Toast.LENGTH_SHORT).show();
            return;
        }

        if (chrono != null) chrono.cancel();

        if (reponse == reponseAttendue) {
            int pointsGagnes = calculerPoints();
            score += pointsGagnes;

            comboActuel++;
            boolean comboVientDactiver = comboActuel == SEUIL_COMBO;
            comboActif = comboActuel >= SEUIL_COMBO;

            if (comboVientDactiver) {
                soundManager.jouerCombo();
            } else {
                soundManager.jouerBonneReponse();
            }

            String message = pointsGagnes > 1
                    ? getString(R.string.jeu_bonne_reponse_bonus, pointsGagnes)
                    : getString(R.string.jeu_bonne_reponse);
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            animerPointsFlottants(pointsGagnes);
            flash(ContextCompat.getColor(this, R.color.feedback_correct));
            mettreAJourStatut();
            genererQuestion();
        } else {
            Toast.makeText(this, R.string.jeu_mauvaise_reponse, Toast.LENGTH_SHORT).show();
            reinitialiserCombo();
            perdreVie();
        }
    }

    /**
     * Calcule les points pour une bonne réponse.
     * Base : 1 pt. Combo actif (×2) : +1 pt. Bonus rapidité selon temps restant.
     *   > 66 % du temps restant → +1 pt
     *   > 33 % du temps restant → rien
     */
    private int calculerPoints() {
        int base = comboActif ? 2 : 1;

        int progres = barreTemps.getProgress();
        int bonusRapidite = 0;
        if (progres > BARRE_MAX * 2 / 3) {
            bonusRapidite = 1;
        }
        return base + bonusRapidite;
    }

    private void reinitialiserCombo() {
        comboActuel = 0;
        comboActif = false;
    }

    private void perdreVie() {
        vies--;
        soundManager.jouerErreur();
        flash(ContextCompat.getColor(this, R.color.feedback_wrong));
        vibrer();
        mettreAJourStatut();
        if (vies <= 0) finDePartie();
        else genererQuestion();
    }

    private void mettreAJourStatut() {
        StringBuilder coeurs = new StringBuilder();
        for (int i = 0; i < VIES_DEPART; i++) {
            coeurs.append(i < vies ? "❤️" : "🤍");
        }
        textViewVies.setText(coeurs.toString());
        textViewScore.setText(getString(R.string.jeu_score, score));

        if (comboActif) {
            textViewCombo.setText(getString(R.string.jeu_combo));
            textViewCombo.setVisibility(View.VISIBLE);
        } else if (comboActuel > 0) {
            textViewCombo.setText(getString(R.string.jeu_combo_progression, comboActuel, SEUIL_COMBO));
            textViewCombo.setVisibility(View.VISIBLE);
        } else {
            textViewCombo.setVisibility(View.INVISIBLE);
        }
    }

    /** "+X" qui monte et disparaît au-dessus de la question. */
    private void animerPointsFlottants(int points) {
        textPointsFlottants.setText("+" + points);
        textPointsFlottants.setAlpha(1f);
        textPointsFlottants.setTranslationY(0f);
        textPointsFlottants.setVisibility(View.VISIBLE);
        textPointsFlottants.animate()
                .alpha(0f)
                .translationY(-220f)
                .setDuration(900)
                .withEndAction(() -> textPointsFlottants.setVisibility(View.INVISIBLE))
                .start();
    }

    private void flash(int couleur) {
        ValueAnimator anim = ValueAnimator.ofObject(
                new ArgbEvaluator(), couleur, Color.TRANSPARENT);
        anim.setDuration(450);
        anim.addUpdateListener(a -> rootJeu.setBackgroundColor((int) a.getAnimatedValue()));
        anim.start();
    }

    private void vibrer() {
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    private void finDePartie() {
        partieTerminee = true;
        if (chrono != null) chrono.cancel();
        soundManager.jouerGameOver();

        Intent intent = new Intent(this, GameOverActivity.class);
        intent.putExtra(GameOverActivity.EXTRA_SCORE, score);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (chrono != null) chrono.cancel();
        soundManager.liberer();
    }
}
