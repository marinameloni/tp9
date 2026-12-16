package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires du dernier tour (tour n°10)
 */
class DernierTourTest {

	private DernierTour tour;

	@BeforeEach
	void setUp() {
		tour = new DernierTour();
	}

	@Test
	void sansStrikeNiSpareLeTourSeTermineApresDeuxLancers() {
		tour.enregistreLancer(3);
		assertFalse(tour.estTermine(), "Il reste un lancer");
		tour.enregistreLancer(4);
		assertTrue(tour.estTermine(), "Ni strike ni spare : pas de boule supplémentaire");
		assertEquals(7, tour.score(), "Le tour rapporte les quilles abattues");
		assertThrows(IllegalStateException.class, () -> tour.enregistreLancer(1),
			"Pas de troisième lancer sans strike ni spare");
	}

	@Test
	void unStrikeDonneDroitADeuxBoulesSupplementaires() {
		tour.enregistreLancer(10);
		assertFalse(tour.estTermine(), "Au dernier tour, un strike ne termine pas le tour");
		assertEquals(2, tour.numeroProchainLancer(), "On passe au lancer n°2");
		tour.enregistreLancer(10);
		assertFalse(tour.estTermine(), "Il reste la troisième boule");
		assertEquals(3, tour.numeroProchainLancer(), "On passe au lancer n°3");
		tour.enregistreLancer(10);
		assertTrue(tour.estTermine(), "Trois lancers terminent le dernier tour");
		assertEquals(30, tour.score(), "Trois strikes rapportent 30 points");
	}

	@Test
	void unSpareDonneDroitAUneBouleSupplementaire() {
		tour.enregistreLancer(8);
		tour.enregistreLancer(2);
		assertTrue(tour.estSpare(), "8 + 2 est un spare");
		assertFalse(tour.estTermine(), "Un spare donne droit à une boule supplémentaire");
		tour.enregistreLancer(10);
		assertTrue(tour.estTermine(), "Le tour est fini après la boule supplémentaire");
		assertEquals(20, tour.score(), "Spare puis strike : 20 points");
	}

	@Test
	void lesQuillesSontRedresseesApresUnStrike() {
		tour.enregistreLancer(10);
		tour.enregistreLancer(10);
		assertEquals(10, tour.quillesDebout(), "Après deux strikes, 10 quilles sont redressées");
	}

	@Test
	void lesQuillesNeSontPasRedresseesSiLeLancerApresStrikeEstIncomplet() {
		tour.enregistreLancer(10);
		tour.enregistreLancer(6);
		assertThrows(IllegalArgumentException.class, () -> tour.enregistreLancer(5),
			"Après strike puis 6, il ne reste que 4 quilles");
		tour.enregistreLancer(4);
		assertEquals(20, tour.score(), "10 + 6 + 4 = 20");
	}

	@Test
	void lesQuillesSontRedresseesApresUnSpare() {
		tour.enregistreLancer(1);
		tour.enregistreLancer(9);
		assertEquals(10, tour.quillesDebout(), "Après un spare, 10 quilles sont redressées");
	}

	@Test
	void pasDeBonusAuDernierTour() {
		tour.enregistreLancer(10);
		tour.enregistreLancer(3);
		tour.enregistreLancer(4);
		assertEquals(0, tour.bonus(), "Les boules supplémentaires ne sont pas un bonus");
		assertEquals(17, tour.score(), "Les boules supplémentaires sont comptées une seule fois");
	}

	@Test
	void lesLancersSuivantsNeVontPasAuDelaDuDernierTour() {
		tour.enregistreLancer(3);
		tour.enregistreLancer(4);
		assertEquals(7, tour.quillesDesProchainsLancers(3),
			"Il n'y a pas de tour après le dernier : les lancers manquants valent 0");
	}
}
