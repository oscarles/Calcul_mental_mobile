package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.ToneGenerator;

/**
 * Gère les sons du jeu via ToneGenerator (aucun fichier audio requis).
 * Le son peut être activé/désactivé et la préférence est persistée.
 */
public class SoundManager {

    public static final String PREFS = "prefs_jeu";
    public static final String KEY_SON = "son_active";

    private ToneGenerator toneGen;
    private boolean sonActive;

    public SoundManager(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sonActive = prefs.getBoolean(KEY_SON, true);
        try {
            toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
        } catch (RuntimeException e) {
            toneGen = null;
        }
    }

    public boolean isSonActive() { return sonActive; }

    public void setSonActive(Context context, boolean actif) {
        sonActive = actif;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_SON, actif).apply();
    }

    /** Bip court aigu — bonne réponse. */
    public void jouerBonneReponse() {
        jouer(ToneGenerator.TONE_PROP_BEEP, 120);
    }

    /** Double bip — combo activé. */
    public void jouerCombo() {
        jouer(ToneGenerator.TONE_PROP_BEEP2, 200);
    }

    /** Bip grave — mauvaise réponse ou temps écoulé. */
    public void jouerErreur() {
        jouer(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 300);
    }

    /** Séquence descendante — game over. */
    public void jouerGameOver() {
        if (toneGen == null || !sonActive) return;
        new Thread(() -> {
            int[] tones = {
                ToneGenerator.TONE_CDMA_MED_PBX_SLS,
                ToneGenerator.TONE_CDMA_LOW_PBX_SLS
            };
            for (int tone : tones) {
                toneGen.startTone(tone, 350);
                try { Thread.sleep(400); } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    private void jouer(int type, int dureeMs) {
        if (toneGen != null && sonActive) {
            toneGen.startTone(type, dureeMs);
        }
    }

    public void liberer() {
        if (toneGen != null) {
            toneGen.release();
            toneGen = null;
        }
    }
}
