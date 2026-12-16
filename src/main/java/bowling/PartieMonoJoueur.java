package bowling;

import java.util.List;

/**
 * Cette classe a pour but d'enregistrer le nombre de quilles abattues lors des
 * lancers successifs d'<b>un seul et même</b> joueur, et de calculer le score
 * final de ce joueur
 * <p>
 * Une partie est composée de 10 tours : 9 tours normaux ({@link Tour}) suivis
 * d'un dernier tour ({@link DernierTour}). Chaque tour connaît son suivant, ce
 * qui lui permet de calculer ses propres bonus. La partie se contente de
 * transmettre les lancers au tour courant et d'additionner les points des tours.
 */
public class PartieMonoJoueur {

	/** Nombre de tours dans une partie */
	public static final int NOMBRE_DE_TOURS = 10;

	/** Les 10 tours de la partie, dans l'ordre */
	private final List<Tour> tours;

	/** Indice (à partir de 0) du tour en cours ; vaut NOMBRE_DE_TOURS quand la partie est finie */
	private int indiceTourCourant = 0;

	/**
	 * Constructeur
	 */
	public PartieMonoJoueur() {
		Tour[] lesTours = new Tour[NOMBRE_DE_TOURS];
		// On crée les tours en partant du dernier, pour que chacun connaisse son suivant
		lesTours[NOMBRE_DE_TOURS - 1] = new DernierTour();
		for (int i = NOMBRE_DE_TOURS - 2; i >= 0; i--) {
			lesTours[i] = new Tour(lesTours[i + 1]);
		}
		tours = List.of(lesTours);
	}

	/**
	 * Cette méthode doit être appelée à chaque lancer de boule
	 *
	 * @param nombreDeQuillesAbattues le nombre de quilles abattues lors de ce lancer
	 * @throws IllegalStateException si la partie est terminée
	 * @throws IllegalArgumentException si le nombre de quilles abattues est
	 *         impossible (négatif ou supérieur au nombre de quilles debout)
	 * @return vrai si le joueur doit lancer à nouveau pour continuer son tour, faux sinon
	 */
	public boolean enregistreLancer(int nombreDeQuillesAbattues) {
		if (estTerminee()) {
			throw new IllegalStateException("La partie est terminée");
		}
		Tour tour = tourCourant();
		tour.enregistreLancer(nombreDeQuillesAbattues);
		if (tour.estTermine()) {
			indiceTourCourant++;
			return false;
		}
		return true;
	}

	/**
	 * Cette méthode donne le score du joueur.
	 * Si la partie n'est pas terminée, on considère que les lancers restants
	 * abattent 0 quille.
	 * @return Le score du joueur
	 */
	public int score() {
		int score = 0;
		for (Tour tour : tours) {
			score += tour.score();
		}
		return score;
	}

	/**
	 * @return vrai si la partie est terminée pour ce joueur, faux sinon
	 */
	public boolean estTerminee() {
		return indiceTourCourant == NOMBRE_DE_TOURS;
	}

	/**
	 * @return Le numéro du tour courant [1..10], ou 0 si le jeu est fini
	 */
	public int numeroTourCourant() {
		return estTerminee() ? 0 : indiceTourCourant + 1;
	}

	/**
	 * @return Le numéro du prochain lancer pour tour courant [1..3], ou 0 si le jeu
	 *         est fini
	 */
	public int numeroProchainLancer() {
		return estTerminee() ? 0 : tourCourant().numeroProchainLancer();
	}

	/**
	 * @return le tour en cours (la partie ne doit pas être terminée)
	 */
	private Tour tourCourant() {
		return tours.get(indiceTourCourant);
	}
}
