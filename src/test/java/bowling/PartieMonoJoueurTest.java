package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests complémentaires de la partie mono-joueur, en plus des jeux de test
 * fournis (GameRunTest et SinglePlayerGameTest)
 */
class PartieMonoJoueurTest {

	private PartieMonoJoueur partie;

	@BeforeEach
	void setUp() {
		partie = new PartieMonoJoueur();
	}

	@Test
	void unePartieNeuveAUnScoreNulEtNestPasTerminee() {
		assertEquals(0, partie.score(), "Aucun point avant le premier lancer");
		assertFalse(partie.estTerminee(), "La partie vient de commencer");
	}

	@Test
	void exempleDeLaFeuilleDeScore() {
		// Feuille de score doc/score_sheet.svg : X | 7 / | 9 0 | X | 8 /
		faireUnStrike();
		lancer(7, 3);
		lancer(9, 0);
		faireUnStrike();
		lancer(8, 2);
		// Points par tour : 20, 19, 9, 20, 10 -> cumul 20, 39, 48, 68, 78
		// (le lancer après le dernier spare n'a pas eu lieu : il compte 0)
		assertEquals(78, partie.score(), "Score en cours de partie de la feuille de score");
		assertEquals(6, partie.numeroTourCourant(), "Cinq tours ont été joués");
	}

	@Test
	void partieCompleteClassique() {
		lancer(1, 4); // 5
		lancer(4, 5); // 9 -> 14
		lancer(6, 4); // 10 + 5 -> 29
		lancer(5, 5); // 10 + 10 -> 49
		faireUnStrike(); // 10 + 0 + 1 -> 60
		lancer(0, 1); // 1 -> 61
		lancer(7, 3); // 10 + 6 -> 77
		lancer(6, 4); // 10 + 10 -> 97
		faireUnStrike(); // 10 + 2 + 8 -> 117
		lancer(2, 8, 6); // 16 -> 133
		assertTrue(partie.estTerminee(), "Les 10 tours ont été joués");
		assertEquals(133, partie.score(), "Score final de la partie");
	}

	@Test
	void leScoreEnCoursCompteLesLancersFutursPourZero() {
		faireUnStrike();
		assertEquals(10, partie.score(), "Le bonus du strike n'est pas encore connu");
		partie.enregistreLancer(4);
		assertEquals(10 + 4 + 4, partie.score(), "Le premier lancer bonus est connu");
	}

	@Test
	void troisStrikesPuisLaRigole() {
		// Exemple de l'énoncé : 30 + 20 + 10 = 60
		lancerPlusieurs(3, 10);
		lancerPlusieurs(14, 0);
		assertTrue(partie.estTerminee(), "3 strikes puis 7 tours à 0");
		assertEquals(60, partie.score(), "Le score final doit être 60");
	}

	@Test
	void enregistreLancerIndiqueSiLeTourContinue() {
		assertTrue(partie.enregistreLancer(2), "Après un premier lancer, le tour continue");
		assertFalse(partie.enregistreLancer(3), "Après le deuxième lancer, le tour est fini");
		assertFalse(partie.enregistreLancer(10), "Un strike termine le tour");
	}

	@Test
	void unStrikeAuDernierTourDonneDeuxBoulesSupplementaires() {
		lancerPlusieurs(18, 0);
		assertEquals(10, partie.numeroTourCourant(), "On est au dernier tour");
		assertTrue(partie.enregistreLancer(10), "Après un strike au dernier tour, on relance");
		assertEquals(2, partie.numeroProchainLancer(), "On passe au lancer n°2");
		assertTrue(partie.enregistreLancer(5), "Il reste encore une boule");
		assertEquals(3, partie.numeroProchainLancer(), "On passe au lancer n°3");
		assertFalse(partie.enregistreLancer(3), "La troisième boule termine la partie");
		assertTrue(partie.estTerminee(), "La partie est finie");
		assertEquals(18, partie.score(), "10 + 5 + 3");
	}

	@Test
	void unSpareAuDernierTourDonneUneBouleSupplementaire() {
		lancerPlusieurs(18, 0);
		assertTrue(partie.enregistreLancer(4), "Premier lancer du dernier tour");
		assertTrue(partie.enregistreLancer(6), "Spare : on a droit à une boule supplémentaire");
		assertFalse(partie.enregistreLancer(7), "La boule supplémentaire termine la partie");
		assertTrue(partie.estTerminee(), "21 lancers ont été joués");
		assertEquals(17, partie.score(), "4 + 6 + 7");
	}

	@Test
	void sansStrikeNiSpareLeDernierTourAPasDeBouleSupplementaire() {
		lancerPlusieurs(18, 0);
		partie.enregistreLancer(4);
		assertFalse(partie.enregistreLancer(5), "Ni strike ni spare : la partie est finie");
		assertTrue(partie.estTerminee(), "20 lancers ont été joués");
	}

	@Test
	void plusDeLancerPossibleQuandLaPartieEstFinie() {
		lancerPlusieurs(12, 10);
		assertEquals(0, partie.numeroTourCourant(), "Le jeu est fini : tour n°0");
		assertEquals(0, partie.numeroProchainLancer(), "Le jeu est fini : lancer n°0");
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(0),
			"Le jeu est fini, on doit avoir une exception");
	}

	@Test
	void unNombreDeQuillesImpossibleEstRefuse() {
		partie.enregistreLancer(6);
		assertThrows(IllegalArgumentException.class, () -> partie.enregistreLancer(5),
			"Il ne reste que 4 quilles debout");
		assertThrows(IllegalArgumentException.class, () -> partie.enregistreLancer(-1),
			"Un nombre de quilles négatif est impossible");
		assertEquals(1, partie.numeroTourCourant(), "Les lancers refusés ne changent pas le tour");
		assertEquals(2, partie.numeroProchainLancer(), "Les lancers refusés ne sont pas comptés");
		assertEquals(6, partie.score(), "Les lancers refusés ne changent pas le score");
	}

	// Quelques méthodes utilitaires pour faciliter l'écriture des tests
	private void lancerPlusieurs(int n, int quilles) {
		for (int i = 0; i < n; i++) {
			partie.enregistreLancer(quilles);
		}
	}

	private void lancer(int... quillesAbattues) {
		for (int quilles : quillesAbattues) {
			partie.enregistreLancer(quilles);
		}
	}

	private void faireUnStrike() {
		partie.enregistreLancer(10);
	}
}
