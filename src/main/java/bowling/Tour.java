package bowling;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Un tour « normal » d'une partie de bowling (tours n°1 à n°9).
 * <p>
 * Un tour comporte un seul lancer (strike) ou deux lancers. Chaque tour connaît
 * le tour qui le suit : c'est ce chaînage qui lui permet de calculer lui-même le
 * bonus apporté par un spare (le lancer suivant) ou par un strike (les deux
 * lancers suivants).
 * <p>
 * Le dernier tour, qui suit des règles particulières, est représenté par la
 * sous-classe {@link DernierTour}.
 */
public class Tour {

	/** Nombre de quilles dresées en début de tour */
	public static final int NOMBRE_DE_QUILLES = 10;

	/** Nombre maximal de lancers dans un tour normal */
	private static final int NOMBRE_MAX_DE_LANCERS = 2;

	/** Nombre de lancers suivants comptés en bonus pour un strike */
	private static final int LANCERS_BONUS_STRIKE = 2;

	/** Nombre de lancers suivants comptés en bonus pour un spare */
	private static final int LANCERS_BONUS_SPARE = 1;

	/** Le tour suivant, utilisé pour calculer les bonus (null pour le dernier tour) */
	private final Tour suivant;

	/** Nombre de quilles abattues à chaque lancer de ce tour, dans l'ordre */
	private final List<Integer> lancers = new ArrayList<>();

	/**
	 * Crée un tour Normal
	 *
	 * @param suivant le tour qui suit celui-ci (ne doit pas être null)
	 * @throws NullPointerException si suivant est null
	 */
	public Tour(Tour suivant) {
		this.suivant = Objects.requireNonNull(suivant, "Un tour normal doit avoir un tour suivant");
	}

	/**
	 * Constructeur réservé au dernier tour, qui n'a pas de tour suivant
	 */
	protected Tour() {
		this.suivant = null;
	}

	/**
	 * Enregiste le résultat d'un lancer dans ce tour
	 *
	 * @param nombreDeQuillesAbattues le nombre de quilles abattues par ce lancer
	 * @throws IllegalStateException    si le tour est déjà terminé
	 * @throws IllegalArgumentException si le nombre de quilles est négatif ou
	 *                                  supérieur au nombre de quilles encore debout
	 */
	public void enregistreLancer(int nombreDeQuillesAbattues) {
		if (estTermine()) {
			throw new IllegalStateException("Ce tour est terminé");
		}
		if (nombreDeQuillesAbattues < 0 || nombreDeQuillesAbattues > quillesDebout()) {
			throw new IllegalArgumentException("Nombre de quilles abattues invalide : "
				+ nombreDeQuillesAbattues + " (quilles debout : " + quillesDebout() + ")");
		}
		lancers.add(nombreDeQuillesAbattues);
	}

	/**
	 * @return vrai si le joueur ne peut plus lancer dans ce tour
	 */
	public boolean estTermine() {
		return estStrike() || nombreDeLancers() == NOMBRE_MAX_DE_LANCERS;
	}

	/**
	 * @return vrai si les 10 quilles ont été abattues au premier lancer
	 */
	public boolean estStrike() {
		return nombreDeLancers() >= 1 && quillesDuLancer(0) == NOMBRE_DE_QUILLES;
	}

	/**
	 * @return vrai si les 10 quilles ont été abattues en deux lancers
	 */
	public boolean estSpare() {
		return !estStrike() && nombreDeLancers() >= 2
			&& quillesDuLancer(0) + quillesDuLancer(1) == NOMBRE_DE_QUILLES;
	}

	/**
	 * @return le numéro (à partir de 1) du prochain lancer dans ce tour
	 */
	public int numeroProchainLancer() {
		return nombreDeLancers() + 1;
	}

	/**
	 * Calcule les points raportés par ce tour : quilles abattues plus bonus
	 * éventuel. Les lancers pas encore effectués comptent pour 0 quille.
	 *
	 * @return le nombre de points rapportés par ce tour
	 */
	public int score() {
		return quillesAbattues() + bonus();
	}

	/**
	 * @return le nombre de quilles encore debout, qui peuvent être abattues au
	 *         prochain lancer
	 */
	protected int quillesDebout() {
		return NOMBRE_DE_QUILLES - quillesAbattues();
	}

	/**
	 * @return le bonus apporté par les lancers des tours suivants en cas de
	 *         strike ou de spare, 0 sinon
	 */
	protected int bonus() {
		if (estStrike()) {
			return suivant.quillesDesProchainsLancers(LANCERS_BONUS_STRIKE);
		}
		if (estSpare()) {
			return suivant.quillesDesProchainsLancers(LANCERS_BONUS_SPARE);
		}
		return 0;
	}

	/**
	 * Calcule la somme des quilles abattues par les <i>nombre</i> premiers lancers
	 * effectués à partir de ce tour. Si ce tour est terminé avant d'avoir fourni
	 * assez de lancers (cas du strike), on continue dans le tour suivant. Les
	 * lancers qui n'ont pas encore eu lieu comptent pour 0 quille.
	 *
	 * @param nombre le nombre de lancers à prendre en compte
	 * @return la somme des quilles abattues par ces lancers
	 */
	int quillesDesProchainsLancers(int nombre) {
		int lancersDisponibles = Math.min(nombre, nombreDeLancers());
		int somme = 0;
		for (int i = 0; i < lancersDisponibles; i++) {
			somme += quillesDuLancer(i);
		}
		int lancersManquants = nombre - lancersDisponibles;
		if (lancersManquants > 0 && estTermine() && suivant != null) {
			somme += suivant.quillesDesProchainsLancers(lancersManquants);
		}
		return somme;
	}

	/**
	 * @return le total des quilles abattues par les lancers de ce tour
	 */
	protected int quillesAbattues() {
		int total = 0;
		for (int quilles : lancers) {
			total += quilles;
		}
		return total;
	}

	/**
	 * @return le nombre de lancers déjà effectués dans ce tour
	 */
	protected int nombreDeLancers() {
		return lancers.size();
	}

	/**
	 * @param indice l'indice du lancer dans ce tour (à partir de 0)
	 * @return le nombre de quilles abattues par ce lancer
	 */
	protected int quillesDuLancer(int indice) {
		return lancers.get(indice);
	}
}
