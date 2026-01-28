package analyseurs;

import libIO.*;
import java.io.InputStream;
import java.util.ArrayList;

/**
 * La classe LexVelo implémente un analyseur lexical pour une application de
 * location de velos
 * 
 * @author PIERRE Antony, FARACH Mohamed-Zakaria
 *         janvier 2026
 */
public class LexVelo extends Lex {

	/** Nombre de mots réservés dans l'application Velo */
	public static final int NBRES = 5;

	/** Code des items lexicaux */
	protected static final int ADULTE = 0, DEBUT = 1, ENFANT = 2, FIN = 3, HEURES = 4;
	protected static final int IDENT = 5, NBENTIER = 6;
	protected static final int VIRG = 7, PTVIRG = 8, BARRE = 9, AUTRES = 10;

	/** Affichage souhaité des items lexicaux dans une fenêtre graphique */
	public static final String[] images = {
			"ADULTE", "DEBUT", "ENFANT", "FIN",
			"HEURES", "IDENT", "NBENT",
			"VIRG", "PTVIRG", "BARRE", "AUTRE" };

	/** Attributs des items lexicaux */
	private int valEnt;
	private int numIdCourant;

	/** Table des mots réservés et identifiants */
	private final ArrayList<String> tabIdent;

	/**
	 * Constructeur classe LexVelo
	 * 
	 * @param flot donnée d'entrée à analyser
	 */
	public LexVelo(InputStream flot) {
		super(flot);

		// Initialisation de tabIdent avec les mots réservés
		this.tabIdent = new ArrayList<>();
		for (int i = 0; i < NBRES; i++) {
			this.tabIdent.add(i, images[i]);
		}

		// Prélecture du premier caractère de la donnée
		lireCarLu();
	}

	/**
	 * @return la valeur de l'attribut de l'item NBENTIER
	 */
	public final int getvalEnt() {
		return valEnt;
	}

	/**
	 * @return la valeur de l'attribut de l'item IDENT
	 */
	public final int getnumIdCourant() {
		return numIdCourant;
	}

	/**
	 * Lecture d'un item lexical NBENTIER.
	 * Mise à jour de l'attribut lexical valEnt.
	 * 
	 * @return code NBENTIER
	 */
	private int lireEntier() {
		String s = "";
		do {
			s = s + getCarLu();
			lireCarLu();
		} while (Character.isDigit(getCarLu()));
		valEnt = Integer.parseInt(s);
		return NBENTIER;
	}

	/**
	 * Lecture d'un item lexical constitué uniquement de lettres.
	 * Décide ensuite si c'est un mot réservé ou un IDENT.
	 * Met à jour numIdCourant si IDENT.
	 * 
	 * @return code du token reconnu (ADULTE/DEBUT/ENFANT/FIN/HEURES ou IDENT)
	 */
	private int lireMot() {
		String s = "";
		do {
			s = s + getCarLu();
			lireCarLu();
		} while (Character.isLetter(getCarLu()));

		int idx = tabIdent.indexOf(s);

		// Mot déjà connu 
		if (idx >= 0) {
			if (idx < NBRES) {
				return idx; 
			}
			numIdCourant = idx;
			return IDENT;
		}

		// Nouveau dans tabIdent
		tabIdent.add(s);
		numIdCourant = tabIdent.size() - 1;
		return IDENT;
	}

	/**
	 * Lecture du prochain item lexical, et mise à jour des attributs lexicaux
	 * correspondants.
	 * 
	 * @return code de l'item lexical reconnu
	 */
	@Override
	public final int lireSymb() {

		while (getCarLu() == ' ') {
			lireCarLu();
		}

		if (Character.isLetter(getCarLu())) {
			return lireMot();
		}

		if (Character.isDigit(getCarLu())) {
			return lireEntier();
		}

		switch (getCarLu()) {
			case ',':
				lireCarLu();
				return VIRG;
			case ';':
				lireCarLu();
				return PTVIRG;
			case '/':
				// Fin de donnée 
				return BARRE;
			default:
				System.out.println("LexVelo.lireSymb: Caractère incorrect " + getCarLu());
				lireCarLu();
				return AUTRES;
		}
	}

	/**
	 * Accès à la chaîne d'un identificateur non réservé
	 * 
	 * @param numIdent numéro d'un ident dans la table des idents
	 * @return chaîne correspondant à numIdent
	 */
	public final String chaineIdent(int numIdent) {
		if (numIdent < 0 || numIdent >= tabIdent.size()) {
			return "";
		}
		return tabIdent.get(numIdent);
	}

	/**
	 * Main pour tester l'analyseur lexical seul, sans analyse syntaxique
	 */
	public static void main(String[] args) {

		InputStream flot;
		if (args.length == 1) {
			flot = Lecture.ouvrir(args[0]);
		} else {
			String nomfich = Lecture.lireString("nom du fichier d'entrée : ");
			flot = Lecture.ouvrir(nomfich);
		}
		if (flot == null) {
			Lecture.attenteSurLecture("Erreur avec le flux du fichier d'entrée");
			System.exit(0);
		}

		LexVelo testVelo = new LexVelo(flot);

		int token; // unité lexicale courante
		do {
			token = testVelo.lireSymb();
			switch (token) {
				case NBENTIER:
					Lecture.attenteSurLecture("token : " + images[token] +
							" attribut valEnt = " + testVelo.valEnt);
					break;
				case IDENT:
					Lecture.attenteSurLecture("token : " + images[token]
							+ " attribut numIdCourant = " + testVelo.numIdCourant
							+ " chaine associee = " + testVelo.chaineIdent(testVelo.numIdCourant));
					break;
				default:
					Lecture.attenteSurLecture("token : " + images[token]);
			}
		} while (token != BARRE);

		Lecture.fermer(flot);
		Lecture.attenteSurLecture("fin d'analyse");
	}
}
