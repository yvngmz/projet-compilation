package analyseurs;

import java.io.*;

/**
 * La classe AutoVelo met en oeuvre l'automate d'analyse syntaxique des
 * locations de vélos, par interpreteur de tables
 * 
 * @author PIERRE Antony, FARACH Mohamed-Zakaria
 *         janvier 2026
 */

public abstract class AutoVelo extends Automate {
	// RAPPEL: reprise après erreur demandée sur les items VIRG, PTVIRG et BARRE

	/** Table des transitions */
	private static final int[][] TRANSIT = {
		// Etat  ADULTE DEBUT ENFANT FIN HEURES IDENT NBENTIER VIRG PTVIRG BARRE AUTRES
		/* 0 */ {   12,   12,   12, 12,   12,    1,     12,   10,    11,   13,   12 },
		/* 1 */ {   12,    4,   12,  9,   12,   12,      2,   10,    11,   13,   12 },
		/* 2 */ {   12,   12,   12, 12,    3,   12,     12,   10,    11,   13,   12 },
		/* 3 */ {   12,    4,   12,  9,   12,   12,     12,   10,    11,   13,   12 },
		/* 4 */ {   12,   12,   12, 12,   12,   12,      5,   10,    11,   13,   12 },
		/* 5 */ {    6,   12,    7, 12,   12,   12,     12,   10,    11,   13,   12 },
		/* 6 */ {   12,   12,   12, 12,   12,   12,      8,   10,    11,   13,   12 },
		/* 7 */ {   12,   12,   12, 12,   12,   12,     12,   10,    11,   13,   12 },
		/* 8 */ {   12,   12,    7, 12,   12,   12,     12,   12,    12,   13,   12 },
		/* 9 */ {   12,   12,   12, 12,   12,   12,     12,   10,    11,   13,   12 },
		/*10 */ {   12,   12,   12, 12,   12,    1,     12,   10,    11,   13,   12 },
		/*11 */ {   12,   12,   12, 12,   12,    1,     12,   10,    11,   13,   12 },
		/*12 */ {   12,   12,   12, 12,   12,   12,     12,   10,    11,   13,   12 },
		/*13 */ {   13,   13,   13, 13,   13,   13,     13,   13,    13,   13,   13 }
	};



	/**
	 * Constructeur classe AutoVelo
	 * 
	 * @param flot donnée à analyser
	 */
	protected AutoVelo(InputStream flot) {
		// on utilise ici un analyseur lexical de type LexVelo
		// on numérote les états initial, final, et d'erreur selon la convention
		super(new LexVelo(flot), 0, TRANSIT.length, TRANSIT.length - 1);
	}

	/**
	 * Définition de la méthode abstraite getTransition de Automate
	 * 
	 * @param etat  code de l'état courant
	 * @param unite code de l'unité lexicale courante
	 * @return code de l'état suivant
	 **/
	@Override
	public final int getTransition(int etat, int unite) {
		return TRANSIT[etat][unite];
	}
}