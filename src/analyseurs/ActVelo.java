package analyseurs;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import libIO.Lecture;
import main.BaseDeLoc;

/**
 * La classe ActVelo met en oeuvre les actions de l'automate d'analyse
 * syntaxique des locations de vélos
 *
 *
 * @author PIERRE Antony, FARACH Mohamed-Zakaria
 *         janvier 2026
 */
public class ActVelo extends AutoVelo {

	/** Référence vers l'analyseur lexical pour accès aux valeurs */
	private final LexVelo lexical = (LexVelo) this.getAnalyseurLexical();

	/** Table des transitions actions */
	private final int[][] ACTIONS = {
		// Etats: ADULTE DEBUT ENFANT FIN HEURES IDENT NBENTIER VIRG PTVIRG BARRE AUTRES
		/* 0 */  {  -1,   -1,   -1,  -1,  -1,    0,     -1,   -1,   -1,   11,   -1 },
		/* 1 */  {  -1,    2,   -1,   6,  -1,   -1,      1,   -1,   -1,   -1,   -1 },
		/* 2 */  {  -1,   -1,   -1,  -1,  -1,   -1,     -1,   -1,   -1,   -1,   -1 },
		/* 3 */  {  -1,    2,   -1,   6,  -1,   -1,     -1,   -1,   -1,   -1,   -1 },
		/* 4 */  {  -1,   -1,   -1,  -1,  -1,   -1,      3,   -1,   -1,   -1,   -1 },
		/* 5 */  {   4,   -1,    5,  -1,  -1,   -1,     -1,   -1,   -1,   -1,   -1 },
		/* 6 */  {  -1,   -1,   -1,  -1,  -1,   -1,      3,    7,    8,   -1,   -1 },
		/* 7 */  {  -1,   -1,   -1,  -1,  -1,   -1,     -1,    7,    8,   -1,   -1 },
		/* 8 */  {  -1,   -1,    5,  -1,  -1,   -1,     -1,   -1,   -1,   -1,   -1 },
		/* 9 */  {  -1,   -1,   -1,  -1,  -1,   -1,     -1,   -1,   10,   -1,   -1 },
		/*10 */  {  -1,   -1,   -1,  -1,  -1,    0,     -1,   -1,   -1,   -1,   -1 },
		/*11 */  {  -1,   -1,   -1,  -1,  -1,    0,     -1,   -1,   -1,   11,   -1 },
		/*12 */  {  -1,   -1,   -1,  -1,  -1,   -1,     -1,   12,   13,   14,   -1 },
		/*13 */  {  -1,   -1,   -1,  -1,  -1,   -1,     -1,   -1,   -1,   -1,   -1 }
	};

	/** Stocks initiaux de vélos disponibles */
	private static final int STOCK_ADULTES = 50;
	private static final int STOCK_ENFANTS = 20;

	/** Collection des locations en cours */
	private final BaseDeLoc baseLocations;

	/** Suivi des clients uniques par journée */
	private final ArrayList<Set<Integer>> clientsParJournee;

	/** Index de la journée en cours de traitement */
	private int indexJournee;

	/** Compteurs de statistiques */
	private int compteurTotal;
	private int compteurValides;

	// ---------- Variables temporaires pour analyse ----------
	/** Stocks actuels disponibles */
	private int velosAdultesDispos;
	private int velosEnfantsDispos;

	/** Client en cours de traitement */
	private int idClient;
	private String chaineClient;

	/** Gestion horaire */
	private boolean horaireSpecifie;
	private int valeurHoraire;

	/** Quantités en cours de lecture */
	private int quantiteLue;
	private int demandesAdultes;
	private int demandesEnfants;

	// ---------- Structure interne pour location ----------
	private static final class Location {
		final int identifiant;
		final String nom;
		final int jourDepart;
		final int heureDepart;
		final int velosAdultes;
		final int velosEnfants;

		Location(int id, String n, int jDep, int hDep, int vA, int vE) {
			this.identifiant = id;
			this.nom = n;
			this.jourDepart = jDep;
			this.heureDepart = hDep;
			this.velosAdultes = vA;
			this.velosEnfants = vE;
		}
	}

	/** Map des locations actives (numéro client -> location) */
	private final Map<Integer, Location> locationsActives = new HashMap<>();

	/**
	 * Initialise le parseur avec le flux d'entrée
	 *
	 * @param fluxEntree Le flux contenant les données à analyser
	 */
	public ActVelo(InputStream fluxEntree) {
		super(fluxEntree);
		clientsParJournee = new ArrayList<>();
		baseLocations = new BaseDeLoc();
	}

	@Override
	public final int getAction(int etat, int unite) {
		return ACTIONS[etat][unite];
	}

	@Override
	public final void initAction() {
		compteurValides = 0;
		compteurTotal = 0;
		indexJournee = 1;

		clientsParJournee.clear();
		clientsParJournee.add(0, new HashSet<>());
		clientsParJournee.add(1, new HashSet<>());

		velosAdultesDispos = STOCK_ADULTES;
		velosEnfantsDispos = STOCK_ENFANTS;

		locationsActives.clear();
		reinitialiserTransaction();
	}

	@Override
	public final void faireAction(int etat, int unite) {
		executerAction(ACTIONS[etat][unite]);
	}

	/**
	 * Dispatch vers la méthode appropriée selon le numéro d'action
	 */
	private final void executerAction(int codeAction) {

		switch (codeAction) {
			case -1:
				break;

			case 0: {
				idClient = lexical.getnumIdCourant();
				chaineClient = lexical.chaineIdent(idClient);

				horaireSpecifie = false;
				valeurHoraire = -1;
				quantiteLue = 0;
				demandesAdultes = 0;
				demandesEnfants = 0;
				break;
			}

			case 1: {
				valeurHoraire = lexical.getvalEnt();
				horaireSpecifie = true;
				break;
			}

			case 2: {
				if (!horaireSpecifie) {
					valeurHoraire = 8;
					horaireSpecifie = true;
				}
				quantiteLue = 0;
				demandesAdultes = 0;
				demandesEnfants = 0;
				break;
			}

			case 3: {
				quantiteLue = lexical.getvalEnt();
				break;
			}

			case 4: {
				demandesAdultes = quantiteLue;
				break;
			}

			case 5: {
				demandesEnfants = quantiteLue;
				break;
			}

			case 6: {
				traiterRestitution();
				break;
			}

			case 7: {
				validerDebutLocation(false);
				break;
			}

			case 8: {
				validerDebutLocation(true);
				break;
			}

			case 10: {
				afficherBilanJournalier();
				passerJourneeSuivante();
				break;
			}

			case 11: {
				afficherBilanFinal();
				break;
			}

			case 12: {
				compteurTotal++;
				reinitialiserTransaction();
				break;
			}

			case 13: {
				compteurTotal++;
				afficherBilanJournalier();
				passerJourneeSuivante();
				reinitialiserTransaction();
				break;
			}

			case 14: {
				compteurTotal++;
				afficherBilanFinal();
				break;
			}

			default:
				Lecture.attenteSurLecture("action inconnue : " + codeAction);
		}
	}



	private void reinitialiserTransaction() {
		idClient = -1;
		chaineClient = null;
		horaireSpecifie = false;
		valeurHoraire = -1;
		quantiteLue = 0;
		demandesAdultes = 0;
		demandesEnfants = 0;
	}

	private boolean estHoraireValide(int h) {
		return h >= 8 && h <= 19;
	}

	private void garantirCapaciteJournees() {
		while (clientsParJournee.size() <= indexJournee) {
			clientsParJournee.add(new HashSet<>());
		}
	}

	private void enregistrerClientPresent(int id) {
		garantirCapaciteJournees();
		clientsParJournee.get(indexJournee).add(id);
	}

	private void validerDebutLocation(boolean clotureJournee) {

		compteurTotal++;

		int heureDepart = valeurHoraire;

		if (!estHoraireValide(heureDepart)) {
			reinitialiserTransaction();
			return;
		}
		if (demandesAdultes + demandesEnfants == 0) {
			reinitialiserTransaction();
			return;
		}
		if (demandesAdultes > velosAdultesDispos || demandesEnfants > velosEnfantsDispos) {
			reinitialiserTransaction();
			return;
		}

		enregistrerClientPresent(idClient);

		Location nouvLoc = new Location(idClient, chaineClient, indexJournee, heureDepart,
										  demandesAdultes, demandesEnfants);
		locationsActives.put(idClient, nouvLoc);

		velosAdultesDispos -= demandesAdultes;
		velosEnfantsDispos -= demandesEnfants;

		compteurValides++;
		reinitialiserTransaction();

		if (clotureJournee) {
			afficherBilanJournalier();
			passerJourneeSuivante();
		}
	}

	private void traiterRestitution() {

		compteurTotal++;

		int heureFin = horaireSpecifie ? valeurHoraire : 19;

		if (!estHoraireValide(heureFin)) {
			reinitialiserTransaction();
			return;
		}

		Location locEnCours = locationsActives.get(idClient);

		if (locEnCours == null) {
			reinitialiserTransaction();
			return;
		}

		if (locEnCours.jourDepart == indexJournee && heureFin < locEnCours.heureDepart) {
			erreur(FATALE, "ERREUR FATALE : restitution à " + heureFin + "h avant début (" +
				   locEnCours.heureDepart + "h) même jour");
			return;
		}

		enregistrerClientPresent(idClient);

		int dureeTotale = calculerDuree(locEnCours.jourDepart, locEnCours.heureDepart,
										  indexJournee, heureFin);

		int tarifHoraire = 4 * locEnCours.velosAdultes + 2 * locEnCours.velosEnfants;
		int montantDu = dureeTotale * tarifHoraire;

		System.out.println("Client: " + locEnCours.nom.toUpperCase()
				+ " - à payer : " + montantDu + " euros ("
				+ locEnCours.velosAdultes + " adulte(s), "
				+ locEnCours.velosEnfants + " enfant(s))");

		velosAdultesDispos += locEnCours.velosAdultes;
		velosEnfantsDispos += locEnCours.velosEnfants;

		locationsActives.remove(idClient);

		compteurValides++;
		reinitialiserTransaction();
	}

	private void afficherBilanJournalier() {

		System.out.println("******************************************************************************");
		System.out.println("BILAN DU JOUR " + indexJournee);
		System.out.println("CLIENT JOUR HEURE_DEBUT ADULTE ENFANT");
		System.out.println("--------------- ---- ---------- ------ ------");

		for (Location loc : locationsActives.values()) {
			System.out.printf("%-15s %4d %10d %6d %6d%n",
					loc.nom.toUpperCase(), loc.jourDepart, loc.heureDepart,
					loc.velosAdultes, loc.velosEnfants);
		}

		System.out.println("Vélos adultes manquants : " + (STOCK_ADULTES - velosAdultesDispos));
		System.out.println("Vélos enfants manquants : " + (STOCK_ENFANTS - velosEnfantsDispos));
		System.out.println("Opérations valides : " + compteurValides +
						  " / Total : " + compteurTotal);

		System.out.println("Locations encore en cours :");
		System.out.println("CLIENT JOUR HEURE_DEBUT ADULTE ENFANT");
		System.out.println("--------------- ---- ---------- ------ ------");

		for (Location loc : locationsActives.values()) {
			System.out.printf("%-15s %4d %10d %6d %6d%n",
					loc.nom.toUpperCase(), loc.jourDepart, loc.heureDepart,
					loc.velosAdultes, loc.velosEnfants);
		}
	}

	private void afficherBilanFinal() {

		int adultesNonRendus = STOCK_ADULTES - velosAdultesDispos;
		int enfantsNonRendus = STOCK_ENFANTS - velosEnfantsDispos;

		int jourPic = 1;
		int maxClients = 0;
		for (int j = 1; j < clientsParJournee.size(); j++) {
			int nb = clientsParJournee.get(j).size();
			if (nb > maxClients) {
				maxClients = nb;
				jourPic = j;
			}
		}

		System.out.println("**************************** BILAN AFFLUENCE **********************************");
		System.out.println("Vélos adultes non rendus : " + adultesNonRendus);
		System.out.println("Vélos enfants non rendus : " + enfantsNonRendus);
		System.out.println("Journée la plus fréquentée : " + jourPic + " (" + maxClients + " clients)");
		System.out.println("Opérations valides : " + compteurValides +
						  " / Total : " + compteurTotal);
	}

	private void passerJourneeSuivante() {
		indexJournee++;
		garantirCapaciteJournees();
		reinitialiserTransaction();
	}

	/**
	 * Calcul du temps de location en heures facturées
	 * (algorithme fourni dans le squelette de base)
	 */
	private final int calculerDuree(int jDep, int hDep, int jFin, int hFin) {
		int resultat = 0;

		if (jDep == jFin) {
			if (hFin != hDep) {
				resultat = hFin - hDep;
			} else {
				resultat = 1;
			}
		} else {
			resultat = 19 - hDep;
			resultat = resultat + (hFin - 8);
			if (jFin > jDep + 1) {
				resultat = resultat + 11 * (jFin - jDep - 1);
			}
		}

		return resultat;
	}
}
