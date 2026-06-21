package com.example.myapplication;

import java.util.Random;

/**
 * Logique métier du jeu : génération d'un calcul aléatoire parmi les
 * 4 opérations. Classe en Java pur (sans dépendance Android) afin de pouvoir
 * être testée par des tests unitaires JVM.
 */
public class GenerateurCalcul {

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

        /** Symbole d'affichage de l'opération. */
        public String symboleAffichage() {
            switch (operateur) {
                case '+': return "+";
                case '-': return "−";
                case '*': return "×";
                case '/': return "÷";
                default:  return "?";
            }
        }

        /** Texte affiché au joueur, ex. "7 × 8 =". */
        public String affichage() {
            return gauche + " " + symboleAffichage() + " " + droite + " =";
        }
    }

    private final Random random;

    public GenerateurCalcul() {
        this(new Random());
    }

    /** Constructeur permettant d'injecter un Random (utile pour les tests). */
    public GenerateurCalcul(Random random) {
        this.random = random;
    }

    /** Génère un calcul aléatoire parmi les 4 opérations. */
    public Calcul genererCalcul() {
        int operation = random.nextInt(4); // 0:+  1:-  2:×  3:÷
        switch (operation) {
            case 0: { // addition
                int a = 1 + random.nextInt(50);
                int b = 1 + random.nextInt(50);
                return new Calcul(a, b, '+', a + b);
            }
            case 1: { // soustraction (résultat toujours positif)
                int a = 1 + random.nextInt(50);
                int b = 1 + random.nextInt(a); // b <= a
                return new Calcul(a, b, '-', a - b);
            }
            case 2: { // multiplication
                int a = 1 + random.nextInt(12);
                int b = 1 + random.nextInt(12);
                return new Calcul(a, b, '*', a * b);
            }
            default: { // division entière : on construit le dividende
                int diviseur = 1 + random.nextInt(12);   // jamais 0
                int quotient = 1 + random.nextInt(12);
                int dividende = diviseur * quotient;      // divisible sans reste
                return new Calcul(dividende, diviseur, '/', quotient);
            }
        }
    }
}
