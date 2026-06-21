package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Random;

/**
 * Tests unitaires de la logique de génération des calculs.
 * On boucle un grand nombre de fois pour couvrir l'aléatoire.
 */
public class GenerateurCalculTest {

    private static final int NB_ITERATIONS = 10_000;

    /** La réponse annoncée doit toujours être cohérente avec l'opération. */
    @Test
    public void reponse_estCoherente_pourLesQuatreOperations() {
        GenerateurCalcul generateur = new GenerateurCalcul(new Random(42));
        for (int i = 0; i < NB_ITERATIONS; i++) {
            GenerateurCalcul.Calcul c = generateur.genererCalcul();
            int attendu;
            switch (c.operateur) {
                case '+': attendu = c.gauche + c.droite; break;
                case '-': attendu = c.gauche - c.droite; break;
                case '*': attendu = c.gauche * c.droite; break;
                case '/': attendu = c.gauche / c.droite; break;
                default:  throw new AssertionError("Opérateur inconnu : " + c.operateur);
            }
            assertEquals("Réponse incohérente pour " + c.affichage(), attendu, c.reponse);
        }
    }

    /** Exigence clé : une division doit toujours tomber juste (reste = 0, diviseur != 0). */
    @Test
    public void division_estToujoursEntiere() {
        GenerateurCalcul generateur = new GenerateurCalcul(new Random(7));
        int nbDivisions = 0;
        for (int i = 0; i < NB_ITERATIONS; i++) {
            GenerateurCalcul.Calcul c = generateur.genererCalcul();
            if (c.operateur == '/') {
                nbDivisions++;
                assertTrue("Diviseur nul", c.droite != 0);
                assertEquals("Division non entière : " + c.affichage(),
                        0, c.gauche % c.droite);
            }
        }
        assertTrue("Aucune division générée sur l'échantillon", nbDivisions > 0);
    }

    /** La soustraction ne doit jamais donner un résultat négatif. */
    @Test
    public void soustraction_nestJamaisNegative() {
        GenerateurCalcul generateur = new GenerateurCalcul(new Random(123));
        for (int i = 0; i < NB_ITERATIONS; i++) {
            GenerateurCalcul.Calcul c = generateur.genererCalcul();
            if (c.operateur == '-') {
                assertTrue("Soustraction négative : " + c.affichage(), c.reponse >= 0);
            }
        }
    }

    /** La difficulté augmente avec le score : les nombres sont plus grands. */
    @Test
    public void difficulte_augmente_avec_le_score() {
        assertEquals(0, GenerateurCalcul.getNiveau(0));
        assertEquals(0, GenerateurCalcul.getNiveau(9));
        assertEquals(1, GenerateurCalcul.getNiveau(10));
        assertEquals(1, GenerateurCalcul.getNiveau(24));
        assertEquals(2, GenerateurCalcul.getNiveau(25));
        assertEquals(2, GenerateurCalcul.getNiveau(49));
        assertEquals(3, GenerateurCalcul.getNiveau(50));
        assertEquals(3, GenerateurCalcul.getNiveau(999));
    }

    /** La division reste entière quelle que soit la difficulté. */
    @Test
    public void division_reste_entiere_a_tous_les_niveaux() {
        int[] scores = {0, 10, 25, 50};
        for (int score : scores) {
            GenerateurCalcul gen = new GenerateurCalcul(new Random(score));
            for (int i = 0; i < 2000; i++) {
                GenerateurCalcul.Calcul c = gen.genererCalcul(score);
                if (c.operateur == '/') {
                    assertTrue("Division non entière niveau " + GenerateurCalcul.getNiveau(score),
                            c.gauche % c.droite == 0);
                }
            }
        }
    }

    /** Les 4 opérations doivent bien pouvoir apparaître. */
    @Test
    public void lesQuatreOperations_apparaissent() {
        GenerateurCalcul generateur = new GenerateurCalcul(new Random(1));
        boolean plus = false, moins = false, fois = false, div = false;
        for (int i = 0; i < NB_ITERATIONS; i++) {
            switch (generateur.genererCalcul().operateur) {
                case '+': plus = true; break;
                case '-': moins = true; break;
                case '*': fois = true; break;
                case '/': div = true; break;
            }
        }
        assertTrue("Addition manquante", plus);
        assertTrue("Soustraction manquante", moins);
        assertTrue("Multiplication manquante", fois);
        assertTrue("Division manquante", div);
    }
}
