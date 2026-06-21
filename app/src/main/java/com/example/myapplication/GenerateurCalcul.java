package com.example.myapplication;

import java.util.Random;

/**
 * Logique métier du jeu : génération d'un calcul aléatoire parmi les
 * 4 opérations. Classe en Java pur (sans dépendance Android) afin de pouvoir
 * être testée par des tests unitaires JVM.
 *
 * La difficulté s'adapte au score courant (4 niveaux).
 */
public class GenerateurCalcul {

    // Plages par niveau : [add/sub max, mul/div max]
    private static final int[][] PLAGES = {
        {10,  5},   // niveau 0 : score 0–9
        {25,  9},   // niveau 1 : score 10–24
        {50, 13},   // niveau 2 : score 25–49
        {99, 20},   // niveau 3 : score 50+
    };

    /** Représente un calcul à résoudre. */
    public static class Calcul {
        public final int gauche;
        public final int droite;
        public final char operateur;   // '+', '-', '*', '/'
        public final int reponse;

        public Calcul(int gauche, int droite, char operateur, int reponse) {
            this.gauche = gauche;
            this.droite = droite;
            this.operateur = operateur;
            this.reponse = reponse;
        }

        public String symboleAffichage() {
            switch (operateur) {
                case '+': return "+";
                case '-': return "−";
                case '*': return "×";
                case '/': return "÷";
                default:  return "?";
            }
        }

        public String affichage() {
            return gauche + " " + symboleAffichage() + " " + droite + " =";
        }
    }

    private final Random random;

    public GenerateurCalcul() {
        this(new Random());
    }

    public GenerateurCalcul(Random random) {
        this.random = random;
    }

    /** Retourne le niveau (0–3) correspondant au score. */
    public static int getNiveau(int score) {
        if (score < 10) return 0;
        if (score < 25) return 1;
        if (score < 50) return 2;
        return 3;
    }

    /** Génère un calcul aléatoire (difficulté adaptée au score). */
    public Calcul genererCalcul(int score) {
        int niveau = getNiveau(score);
        int maxAddSub = PLAGES[niveau][0];
        int maxMulDiv = PLAGES[niveau][1];

        int operation = random.nextInt(4);
        switch (operation) {
            case 0: { // addition
                int a = 1 + random.nextInt(maxAddSub);
                int b = 1 + random.nextInt(maxAddSub);
                return new Calcul(a, b, '+', a + b);
            }
            case 1: { // soustraction (résultat toujours positif)
                int a = 1 + random.nextInt(maxAddSub);
                int b = 1 + random.nextInt(a);
                return new Calcul(a, b, '-', a - b);
            }
            case 2: { // multiplication
                int a = 1 + random.nextInt(maxMulDiv);
                int b = 1 + random.nextInt(maxMulDiv);
                return new Calcul(a, b, '*', a * b);
            }
            default: { // division entière
                int diviseur = 1 + random.nextInt(maxMulDiv);
                int quotient = 1 + random.nextInt(maxMulDiv);
                int dividende = diviseur * quotient;
                return new Calcul(dividende, diviseur, '/', quotient);
            }
        }
    }

    /** Compatibilité : score 0 = niveau débutant. */
    public Calcul genererCalcul() {
        return genererCalcul(0);
    }
}
