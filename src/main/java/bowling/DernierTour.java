package bowling;

/**
 * Le dernier tour (n°10) d'une partie de bowling.
 * <p>
 * Ses règles diffèrent de celles d'un tour normal :
 * <ul>
 * <li>un strike ne termine pas le tour : le joueur a droit à deux boules
 * supplémentaires ;</li>
 * <li>un spare donne droit à une boule supplémentaire ;</li>
 * <li>le tour peut donc comporter jusqu'à trois lancers ;</li>
 * <li>les quilles sont redressées chaque fois que les 10 ont été abattues ;</li>
 * <li>il n'y a pas de bonus venant d'un tour suivant : les boules
 * supplémentaires sont simplement ajoutées aux points du tour.</li>
 * </ul>
 */
public class DernierTour extends Tour {

	/** Nombre maximal de lancers dans le dernier tour */
	private static final int NOMBRE_MAX_DE_LANCERS = 3;

	/** Nombre de lancers du dernier tour quand il n'y a ni strike ni spare */
	private static final int LANCERS_SANS_BOULE_SUPPLEMENTAIRE = 2;

	/**
	 * Crée le dernier tour d'une partie
	 */
	public DernierTour() {
		super();
	}

	/**
	 * Le dernier tour est terminé après trois lancers, ou après deux lancers
	 * s'il n'y a eu ni strike ni spare.
	 *
	 * @return vrai si le joueur ne peut plus lancer dans ce tour
	 */
	@Override
	public boolean estTermine() {
		int lancers = nombreDeLancers();
		return lancers == NOMBRE_MAX_DE_LANCERS
			|| (lancers == LANCERS_SANS_BOULE_SUPPLEMENTAIRE && !estStrike() && !estSpare());
	}

	/**
	 * Au dernier tour, les quilles sont redressées dès que les 10 ont été
	 * abattues (après un strike ou un spare).
	 *
	 * @return le nombre de quilles encore debout
	 */
	@Override
	protected int quillesDebout() {
		int debout = NOMBRE_DE_QUILLES;
		for (int i = 0; i < nombreDeLancers(); i++) {
			debout -= quillesDuLancer(i);
			if (debout == 0) {
				debout = NOMBRE_DE_QUILLES;
			}
		}
		return debout;
	}

	/**
	 * Pas de bonus au dernier tour : les boules supplémentaires sont déjà
	 * comptées dans les quilles abattues du tour.
	 *
	 * @return 0
	 */
	@Override
	protected int bonus() {
		return 0;
	}
}
