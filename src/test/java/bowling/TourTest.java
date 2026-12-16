package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires d'un tour normal (tours n°1 à n°9)
 */
class TourTest {

	private DernierTour tourSuivant;
	private Tour tour;

	@BeforeEach
	void setUp() {
		tourSuivant = new DernierTour();
		tour = new Tour(tourSuivant);
	}

	@Test
	void unTourNeufNestNiTermineNiStrikeNiSpare() {
		assertFalse(tour.estTermine(), "Un tour neuf n'est pas terminé");
		assertFalse(tour.estStrike(), "Un tour neuf n'est pas un strike");
		assertFalse(tour.estSpare(), "Un tour neuf n'est pas un spare");
		assertEquals(1, tour.numeroProchainLancer(), "On commence par le lancer n°1");
		assertEquals(0, tour.score(), "Un tour neuf ne rapporte aucun point");
	}

	@Test
	void unTourNormalDoitAvoirUnSuivant() {
		assertThrows(NullPointerException.class, () -> new Tour(null),
			"Un tour normal sans tour suivant est interdit");
	}

	@Test
	void unPremierLancerSansStrikeNeTerminePasLeTour() {
		tour.enregistreLancer(4);
		assertFalse(tour.estTermine(), "Il reste un lancer à faire");
		assertEquals(2, tour.numeroProchainLancer(), "Le prochain lancer est le n°2");
		assertEquals(4, tour.score(), "Le tour rapporte 4 points pour l'instant");
	}

	@Test
	void deuxLancersTerminentLeTour() {
		tour.enregistreLancer(4);
		tour.enregistreLancer(3);
		assertTrue(tour.estTermine(), "Deux lancers terminent un tour normal");
		assertFalse(tour.estSpare(), "4 + 3 n'est pas un spare");
		assertEquals(7, tour.score(), "Pas de bonus sans strike ni spare");
	}

	@Test
	void unStrikeTermineLeTour() {
		tour.enregistreLancer(10);
		assertTrue(tour.estStrike(), "10 quilles au premier lancer : strike");
		assertFalse(tour.estSpare(), "Un strike n'est pas un spare");
		assertTrue(tour.estTermine(), "Un strike termine le tour");
	}

	@Test
	void dixQuillesEnDeuxLancersFontUnSpare() {
		tour.enregistreLancer(0);
		tour.enregistreLancer(10);
		assertTrue(tour.estSpare(), "0 puis 10 est un spare, pas un strike");
		assertFalse(tour.estStrike(), "Le strike n'existe qu'au premier lancer");
	}

	@Test
	void leSpareRapporteLeLancerSuivantEnBonus() {
		tour.enregistreLancer(6);
		tour.enregistreLancer(4);
		assertEquals(10, tour.score(), "Bonus nul tant que le lancer suivant n'a pas eu lieu");
		tourSuivant.enregistreLancer(5);
		tourSuivant.enregistreLancer(3);
		assertEquals(10 + 5, tour.score(), "Seul le premier lancer suivant compte en bonus");
	}

	@Test
	void leStrikeRapporteLesDeuxLancersSuivantsEnBonus() {
		tour.enregistreLancer(10);
		assertEquals(10, tour.score(), "Bonus nul tant que les lancers suivants n'ont pas eu lieu");
		tourSuivant.enregistreLancer(7);
		assertEquals(10 + 7, tour.score(), "Un seul lancer suivant connu");
		tourSuivant.enregistreLancer(2);
		assertEquals(10 + 7 + 2, tour.score(), "Les deux lancers suivants comptent en bonus");
	}

	@Test
	void leBonusDuStrikePeutVenirDeDeuxToursSuivants() {
		DernierTour dernier = new DernierTour();
		Tour avantDernier = new Tour(dernier);
		Tour premier = new Tour(avantDernier);
		premier.enregistreLancer(10);
		avantDernier.enregistreLancer(10);
		assertEquals(20, premier.score(), "Le 2e lancer bonus n'a pas encore eu lieu");
		dernier.enregistreLancer(6);
		assertEquals(10 + 10 + 6, premier.score(), "Le 2e lancer bonus est pris dans le tour d'après");
	}

	@Test
	void onNePeutPasLancerDansUnTourTermine() {
		tour.enregistreLancer(10);
		assertThrows(IllegalStateException.class, () -> tour.enregistreLancer(0),
			"Le tour est fini après un strike");
	}

	@Test
	void onNePeutPasAbattreUnNombreNegatifDeQuilles() {
		assertThrows(IllegalArgumentException.class, () -> tour.enregistreLancer(-1),
			"Un nombre de quilles négatif est impossible");
	}

	@Test
	void onNePeutPasAbattrePlusDeDixQuilles() {
		assertThrows(IllegalArgumentException.class, () -> tour.enregistreLancer(11),
			"Il n'y a que 10 quilles");
	}

	@Test
	void onNePeutPasAbattrePlusQueLesQuillesRestantes() {
		tour.enregistreLancer(7);
		assertThrows(IllegalArgumentException.class, () -> tour.enregistreLancer(4),
			"Il ne reste que 3 quilles debout");
		assertEquals(2, tour.numeroProchainLancer(), "Le lancer refusé n'est pas enregistré");
	}
}
