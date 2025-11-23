
/*********************************************************************************
 * VARIABLES ET METHODES FOURNIES PAR LA CLASSE UtilLex (cf libClass_Projet)     *
 *       complement à l'ANALYSEUR LEXICAL produit par ANTLR                      *
 *                                                                               *
 *                                                                               *
 *   nom du programme compile, sans suffixe : String UtilLex.nomSource           *
 *   ------------------------                                                    *
 *                                                                               *
 *   attributs lexicaux (selon items figurant dans la grammaire):                *
 *   ------------------                                                          *
 *     int UtilLex.valEnt = valeur du dernier nombre entier lu (item nbentier)   *
 *     int UtilLex.numIdCourant = code du dernier identificateur lu (item ident) *
 *                                                                               *
 *                                                                               *
 *   methodes utiles :                                                           *
 *   ---------------                                                             *
 *     void UtilLex.messErr(String m)  affichage de m et arret compilation       *
 *     String UtilLex.chaineIdent(int numId) delivre l'ident de codage numId     *
 *     void afftabSymb()  affiche la table des symboles                          *
 *********************************************************************************/

import java.io.*;

import javax.rmi.CORBA.Util;

/**
 * classe de mise en oeuvre du compilateur
 * =======================================
 * (verifications semantiques + production du code objet)
 * 
 * @author Girard, Masson, Perraudeau
 *
 */

public class PtGen {

	// constantes manipulees par le compilateur
	// ----------------------------------------

	private static final int

	// taille max de la table des symboles
	MAXSYMB = 300,

			// codes MAPILE :
			RESERVER = 1, EMPILER = 2, CONTENUG = 3, AFFECTERG = 4, OU = 5, ET = 6, NON = 7, INF = 8,
			INFEG = 9, SUP = 10, SUPEG = 11, EG = 12, DIFF = 13, ADD = 14, SOUS = 15, MUL = 16, DIV = 17,
			BSIFAUX = 18, BINCOND = 19, LIRENT = 20, LIREBOOL = 21, ECRENT = 22, ECRBOOL = 23,
			ARRET = 24, EMPILERADG = 25, EMPILERADL = 26, CONTENUL = 27, AFFECTERL = 28,
			APPEL = 29, RETOUR = 30,

			// codes des valeurs vrai/faux
			VRAI = 1, FAUX = 0,

			// types permis :
			ENT = 1, BOOL = 2, NEUTRE = 3,

			// categories possibles des identificateurs :
			CONSTANTE = 1, VARGLOBALE = 2, VARLOCALE = 3, PARAMFIXE = 4, PARAMMOD = 5, PROC = 6,
			DEF = 7, REF = 8, PRIVEE = 9,

			// valeurs possible du vecteur de translation
			TRANSDON = 1, TRANSCODE = 2, REFEXT = 3;

	// utilitaires de controle de type
	// -------------------------------
	/**
	 * verification du type entier de l'expression en cours de compilation
	 * (arret de la compilation sinon)
	 */
	private static void verifEnt() {
		if (tCour != ENT)
			UtilLex.messErr("expression entiere attendue");
	}

	/**
	 * verification du type booleen de l'expression en cours de compilation
	 * (arret de la compilation sinon)
	 */
	private static void verifBool() {
		if (tCour != BOOL)
			UtilLex.messErr("expression booleenne attendue");
	}

	// pile pour gerer les chaines de reprise et les branchements en avant
	// -------------------------------------------------------------------

	private static TPileRep pileRep;

	// production du code objet en memoire
	// -----------------------------------

	private static ProgObjet po;

	// COMPILATION SEPAREE
	// -------------------
	//
	/**
	 * modification du vecteur de translation associe au code produit
	 * + incrementation attribut nbTransExt du descripteur
	 * NB: effectue uniquement si c'est une reference externe ou si on compile un
	 * module
	 * 
	 * @param valeur : TRANSDON, TRANSCODE ou REFEXT
	 */
	private static void modifVecteurTrans(int valeur) {
		if (valeur == REFEXT || desc.getUnite().equals("module")) {
			po.vecteurTrans(valeur);
			desc.incrNbTansExt();
		}
	}

	// descripteur associe a un programme objet (compilation separee)
	private static Descripteur desc;

	// autres variables fournies
	// -------------------------

	// MERCI de renseigner ici un nom pour le trinome, constitue EXCLUSIVEMENT DE
	// LETTRES
	public static String trinome = "noraCAMP gwendalCARIOU guilhermCADRAN";

	private static int tCour; // type de l'expression compilee
	private static int vCour; // sert uniquement lors de la compilation d'une valeur (entiere ou boolenne)

	// TABLE DES SYMBOLES
	// ------------------
	//
	private static EltTabSymb[] tabSymb = new EltTabSymb[MAXSYMB + 1];

	// it = indice de remplissage de tabSymb
	// bc = bloc courant (=1 si le bloc courant est le programme principal)
	private static int it, bc;

	/**
	 * utilitaire de recherche de l'ident courant (ayant pour code
	 * UtilLex.numIdCourant) dans tabSymb
	 * 
	 * @param borneInf : recherche de l'indice it vers borneInf (=1 si recherche
	 *                 dans tout tabSymb)
	 * @return : indice de l'ident courant (de code UtilLex.numIdCourant) dans
	 *         tabSymb (O si absence)
	 */
	private static int presentIdent(int borneInf) {
		int i = it;
		while (i >= borneInf && tabSymb[i].code != UtilLex.numIdCourant)
			i--;
		if (i >= borneInf)
			return i;
		else
			return 0;
	}

	/**
	 * utilitaire de placement des caracteristiques d'un nouvel ident dans tabSymb
	 * 
	 * @param code : UtilLex.numIdCourant de l'ident
	 * @param cat  : categorie de l'ident parmi CONSTANTE, VARGLOBALE, PROC, etc.
	 * @param type : ENT, BOOL ou NEUTRE
	 * @param info : valeur pour une constante, ad d'exécution pour une variable,
	 *             etc.
	 */
	private static void placeIdent(int code, int cat, int type, int info) {
		if (it == MAXSYMB)
			UtilLex.messErr("debordement de la table des symboles");
		it = it + 1;
		tabSymb[it] = new EltTabSymb(code, cat, type, info);
	}

	/**
	 * utilitaire d'affichage de la table des symboles
	 */
	private static void afftabSymb() {
		System.out.println("	 code           categorie      type    info");
		System.out.println("	|--------------|--------------|-------|----");
		for (int i = 1; i <= it; i++) {
			if (i == bc) {
				System.out.print("bc=");
				Ecriture.ecrireInt(i, 3);
			} else if (i == it) {
				System.out.print("it=");
				Ecriture.ecrireInt(i, 3);
			} else
				Ecriture.ecrireInt(i, 6);
			if (tabSymb[i] == null)
				System.out.println(" reference NULL");
			else
				System.out.println(" " + tabSymb[i]);
		}
		System.out.println();
	}

	/**
	 * initialisations A COMPLETER SI BESOIN
	 * -------------------------------------
	 */
	public static void initialisations() {
		countAdrrVar=0; //remise a 0 du compteur des vars


		// indices de gestion de la table des symboles
		it = 0;
		bc = 1;

		// pile des reprises pour compilation des branchements en avant
		pileRep = new TPileRep();
		// programme objet = code Mapile de l'unite en cours de compilation
		po = new ProgObjet();
		// COMPILATION SEPAREE: desripteur de l'unite en cours de compilation
		desc = new Descripteur();

		// initialisation necessaire aux attributs lexicaux
		UtilLex.initialisation();

		// initialisation du type de l'expression courante
		tCour = NEUTRE;


	} // initialisations

	// VARIABLE GLOBAL
	public static int countAdrrVar = 0 ; // compteur pour la creation dans la tabSymb des vars
	public static int emplacementVariable = 0 ; // variable temporaire pour stocker l'emplacement variable pour l'affectation
	public static int typeVariable = 0;// variable temporaire pour stocker le type de variable pour l'affectation
	public static int catVariable = 0; // variable temporaire pour stocker la catégorie de variable pour l'affectation
	public static int nomProc = 0; // nom de la procédure appelée
	public static int countParamRef = 0; // compteur du nombre de parametres de l'appel ref
	public static int countparams = 0; //compteur du nombre de paramètres de la procédure à déclarer
	public static int countparamsAppels = 0; //compteur de paramètres donnés à la procédure
	public static int countRefParamFixe = 0; // compteur du nombre de parametres de l'appel ref de param fix
	public static int countRefParamMod = 0; // compteur du nombre de parametres de l'appel ref de param modif
	public static String identProc="";
	/**
	 * code des points de generation A COMPLETER
	 * -----------------------------------------
	 * 
	 * @param numGen : numero du point de generation a executer
	 */
	public static void pt(int numGen) {

		switch (numGen) {
			case 0:
				initialisations();
				break;

			/************************************
			 * VALEUR
			 *****************************************/
			case 1:
				tCour = ENT;
				vCour = UtilLex.valEnt;
				break;
	
			case 2:
				// entier negatif
				vCour = -UtilLex.valEnt;
				tCour = ENT;
				break;
			case 3:
				// valeur lue = vrai (soit 1)
				tCour = BOOL;
				vCour = VRAI;
				break;
			case 4:
				// valeur lue = faux (soit 0)
				tCour = BOOL;
				vCour = FAUX;
				break;

			/************************************
			 * IDENT POUR PRIMAIRE
			 *********************************************/
			case 5: // ident pour primaire, mettre en pile la valeur de l'ident
			//ATTENTION indice dans la table donne par presentIdent
				int index6 = presentIdent(1);
				if(index6 == 0){
					UtilLex.messErr("L'identifiant "+ UtilLex.chaineIdent(UtilLex.numIdCourant)+ " n'est pas déclaré");
				}
				if(tabSymb[index6].categorie == CONSTANTE){
					po.produire(EMPILER);
					po.produire(tabSymb[index6].info);
				}else if(tabSymb[index6].categorie == VARGLOBALE){
					po.produire(CONTENUG);
					po.produire(tabSymb[index6].info);
				}
				else if(tabSymb[index6].categorie == VARLOCALE){
					po.produire(CONTENUL);
					po.produire(tabSymb[index6].info);
					po.produire(0);
				}
				else if(tabSymb[index6].categorie == PARAMFIXE){
					po.produire(CONTENUL);
					po.produire(tabSymb[index6].info);
					po.produire(0);
				}
				else if(tabSymb[index6].categorie == PARAMMOD){
					po.produire(CONTENUL);
					po.produire(tabSymb[index6].info);
					po.produire(1);
				}
				

			break;

			// Vérification si ident est dans la table des symboles
			case 50 :
				if (presentIdent(1) == 0 ){
					afftabSymb();
					System.out.println(desc.toString());
					
					UtilLex.messErr("Identifiant non déclaré" + UtilLex.chaineIdent(UtilLex.numIdCourant));
				}
				
				tCour=tabSymb[presentIdent(1)].type;
			break;

			case 70: 
				po.produire(EMPILER); 
				po.produire(vCour);
				break;
			/************************************
			 * EXPRESSION
			 *****************************************/

			case 51:
				verifEnt();
			break;

			case 52:
				verifBool();
			break;

			//Opération arithmétique
			case 6: // C'est pas à nous de récuperer les deux dernières valeurs de la pile
				po.produire(MUL);
				tCour=ENT;
				break;

			case 7: 
				po.produire(DIV);
				tCour=ENT;
				break;

			case 8: 
				po.produire(ADD);
				tCour=ENT;
				break;

			case 9: 
				po.produire(SOUS);
				tCour=ENT;
				break;
			
			// Opération de comparaison
			case 10: 
				po.produire(EG);
				tCour=BOOL;
				break;
			case 11: 
				po.produire(DIFF);
				tCour=BOOL;
				break;
			case 12: 
				po.produire(SUP);
				tCour=BOOL;
				break;
			case 13: 
				po.produire(SUPEG);
				tCour=BOOL;
				break;
			case 14: 
				po.produire(INF);
				tCour=BOOL;
				break;
			case 15: 
				po.produire(INFEG);
				tCour=BOOL;
				break;

			// opération booléennes

			case 16: 
				po.produire(NON);
				tCour=BOOL;
				break;
			case 17: 
				po.produire(ET);
				tCour=BOOL;
				break;
			case 18: 
				po.produire(OU);
				tCour=BOOL;
				break;
			
			
			/************************************
			 * const
			 *****************************************/
			
			case 53 :
				// On vérifie que l'ident n'est PAS déjà déclaré
				if (presentIdent(bc) != 0 ){
					UtilLex.messErr("L'identifiant "+ UtilLex.chaineIdent(UtilLex.numIdCourant)+ " déjà déclaré");
				}
			break;

			case 54:
				// Déclaration de la constante
				placeIdent(UtilLex.numIdCourant, CONSTANTE, tCour, vCour);
				break;

			/**************************************
			 * var
			 *****************************************/
			
			
			case 21:
				// Erreur : on vérifie que l'ident n'est PAS déjà déclaré

				if (presentIdent(bc) != 0 )
					UtilLex.messErr("L'identifiant "+ UtilLex.chaineIdent(UtilLex.numIdCourant)+ " déjà déclaré");
				if (bc == 1) {
					// on déclare une variable globale
					placeIdent(UtilLex.numIdCourant, VARGLOBALE, tCour, countAdrrVar);
				}
				else{
					// on déclare une variable locale
					placeIdent(UtilLex.numIdCourant, VARLOCALE, tCour, countparams+2+countAdrrVar);
				}
				countAdrrVar += 1;
				break;

			case 22:
				if(desc.getUnite().equals("programme")){
				po.produire(RESERVER);
				po.produire(countAdrrVar);
				desc.setTailleGlobaux(desc.getTailleGlobaux()+countAdrrVar);
			
			}
			desc.setTailleGlobaux(desc.getTailleGlobaux()+countAdrrVar);
				break;

			/**************************************
			 * type 
			 *****************************************/
			/**********************************************************************************/
			case 19:
				tCour = ENT;
				break;

			case 20:
				tCour = BOOL;
				break;

		
			/**************************************
			 * Instrcuctions d'entrée sorties
			 *****************************************/
			case 55 :
				int index = presentIdent(1);
				// Erreur : on verifie que l'identifiant est bien déclaré
				if (index==0){
					UtilLex.messErr("Identifiant non déclaré");

				//Erreur : on vérifie qu'on ne peut pas écrire un type immuable (constante ou paramfixe)
				}else {
					if (tabSymb[index].categorie == CONSTANTE){
						UtilLex.messErr("L'identifiant "+UtilLex.chaineIdent(UtilLex.numIdCourant) + " est une constante, Impossible d'écrire dessus");
					}
					if (tabSymb[index].categorie == PARAMFIXE){
						UtilLex.messErr("L'identifiant "+UtilLex.chaineIdent(UtilLex.numIdCourant) + " est un paramètre fixe, Impossible d'écrire dessus");
					}
					if (tabSymb[index].type == BOOL){
						po.produire(LIREBOOL);
					}else{
						po.produire(LIRENT);
					}
					// La lecture met la valeur en sommet de pile, on le met au bon emplacement
					if (tabSymb[index].categorie == VARGLOBALE){
						po.produire(AFFECTERG);
						po.produire(tabSymb[index].info);
					}
					if (tabSymb[index].categorie == PARAMMOD){
						po.produire(AFFECTERL);
						po.produire(tabSymb[index].info);
						po.produire(1);
					}
					if (tabSymb[index].categorie == VARLOCALE){
						po.produire(AFFECTERL);
						po.produire(tabSymb[index].info);
						po.produire(0);
					}
					
				}
			break;
	
			case 56 :
				// tcour correspond au type de l'expression actuelle
				if (tCour == BOOL){
					po.produire(ECRBOOL);
				}else{
					po.produire(ECRENT);
				}
				break;
			
			
			// on fait toutes les vérifications sur les variables
			case 57 :
				int index2 = presentIdent(1);
				// Erreur : on vérifie que l'ident est bien déclaré
				if (index2==0){
					UtilLex.messErr("L'identifiant "+UtilLex.chaineIdent(UtilLex.numIdCourant) + " n'est pas déclaré !");
				}
				if (tabSymb[index2].categorie == PROC){
					countparams = tabSymb[index2+1].info;
					System.out.println(countparams);
					emplacementVariable = tabSymb[index2].info;
					nomProc = index2;
					countparamsAppels = 0;
					//TODO On pourra modifier pour qu'on ait plus à utiliser que nomProc !!!
				}
				else {

					// Erreur : On vérifie que le type n'est pas immuable
					if (tabSymb[index2].categorie == CONSTANTE){
						UtilLex.messErr("L'identifiant "+UtilLex.chaineIdent(UtilLex.numIdCourant) + " est une constante, Impossible de l'affecter");
					}
					if (tabSymb[index2].categorie == PARAMFIXE){
						UtilLex.messErr("L'identifiant "+UtilLex.chaineIdent(UtilLex.numIdCourant) + " est un paramètre fixe, Impossible de l'affecter");
					}
					emplacementVariable = tabSymb[index2].info;
					typeVariable = tabSymb[index2].type;
					catVariable = tabSymb[index2].categorie;
					}
			break; 

			// Faire l'affectation 
			case 58 :
			/*System.out.println(tabSymb[presentIdent(UtilLex.numIdCourant)].type);
			System.out.println("tcour"+ tCour);
			System.out.print(UtilLex.chaineIdent(UtilLex.numIdCourant));*/


			// Erreur : On verifie que le type de la variable correspont au type courant
			if (typeVariable != tCour){
				UtilLex.messErr("Erreur de typage : type attendu :" + typeVariable + " ; type courant : "+ tCour); 
			}
			if (catVariable == VARGLOBALE){
				po.produire(AFFECTERG);
				po.produire(emplacementVariable);
			}
			if (catVariable == VARLOCALE){
				po.produire(AFFECTERL);
				po.produire(emplacementVariable);
				po.produire(0);
			}
			if (catVariable == PARAMMOD){
				po.produire(AFFECTERL);
				po.produire(emplacementVariable);
				po.produire(1);
			}
			break;

			case 580: //Appel
				// Erreur : On vérifie qu'on a le bon nombre de paramètres
				if (countparams != countparamsAppels){
					UtilLex.messErr("Nombre de paramètres incorrects : "+ countparamsAppels + " paramètres données ; "+ countparams + " paramètres attendus");
				}
				po.produire(APPEL);
				po.produire(tabSymb[nomProc].info);
				po.produire(tabSymb[nomProc+1].info);
				break;

			case 581: //Paramètre fixe donné à une procédure
			// Erreur : lié au paramfixe
				if (tabSymb[nomProc+2+countparamsAppels].categorie != PARAMFIXE){
					afftabSymb();
					UtilLex.messErr("Le paramètre fixe" + vCour+ " a été donné en trop" + nomProc);
				}
				if (tabSymb[nomProc+2+countparamsAppels].type != tCour){
					UtilLex.messErr("Le paramètre fixe" + vCour + " est de type " + tCour + ", type attendu : " +tabSymb[nomProc+2+countparamsAppels].type + ".");
				}
				countparamsAppels++;
				break;

			case 582: //Paramètre modifiable donné à une procédure
				// Erreur : lié au parammod
				int indexParam = presentIdent(1);
				if (indexParam == 0){
					UtilLex.messErr("L'identifiant "+UtilLex.chaineIdent(UtilLex.numIdCourant) + " n'est pas déclaré !");
				}
				if (tabSymb[nomProc+2+countparamsAppels].categorie != PARAMMOD){
					UtilLex.messErr("Le paramètre modifiable" + UtilLex.chaineIdent(UtilLex.numIdCourant)+ " a été donné en trop");
				}
				if (tabSymb[nomProc+2+countparamsAppels].type != tabSymb[indexParam].type){
					UtilLex.messErr("Le paramètre modifiable" + UtilLex.chaineIdent(UtilLex.numIdCourant) + " est de type " + tabSymb[indexParam].type + ", type attendu : " + tabSymb[nomProc+2+countparamsAppels].type+ ".");
				}
				if (tabSymb[indexParam].categorie == PARAMFIXE){
					UtilLex.messErr("Le paramètre fixe "+ UtilLex.chaineIdent(UtilLex.numIdCourant) + " Ne peut pas être donné comme paramètre modifiable");
				}
				if (tabSymb[indexParam].categorie == CONSTANTE){
					UtilLex.messErr("La constante "+ UtilLex.chaineIdent(UtilLex.numIdCourant) + " Ne peut pas être donné comme paramètre modifiable");
				}
				if (tabSymb[indexParam].categorie == PARAMMOD){
					po.produire(EMPILERADL);
					po.produire(tabSymb[indexParam].info);
					po.produire(1);
				}
				if (tabSymb[indexParam].categorie == VARLOCALE){
					po.produire(EMPILERADL);
					po.produire(tabSymb[indexParam].info);
					po.produire(0);
				} 
				if (tabSymb[indexParam].categorie == VARGLOBALE){
					po.produire(EMPILERADG);
					po.produire(tabSymb[indexParam].info);
				} 
				countparamsAppels++;
				break;

			case 59 :
				po.produire(BSIFAUX);
				po.produire(0); // on sait pas encore où aller on va le modifier après
				pileRep.empiler(po.getIpo()); // on empile l'ipo où se trouve le bsifaux
				break;

			// Revoir l'ordre !! C'est pas forcément bon
			case 60:
			po.modifier(pileRep.depiler(), po.getIpo() + 3); // On a mis plus trois car on prend en compte BINCOND qu'on va empiler
			po.produire(BINCOND);
			po.produire(0); // on sait pas où aller
			pileRep.empiler(po.getIpo()); // on empile l'ipo où se trouve le bincond
			break;

			case 61:
				po.modifier(pileRep.depiler(), po.getIpo() + 1 ); // +1 pour être sûr d'être à la première instruction qui n'est plus dans la boucle
			break;

			case 62:
				pileRep.empiler(po.getIpo()+1);  
			break;

			case 63:
				po.produire(BSIFAUX);
				po.produire(0); // on sait pas encore où aller on va le modifier après
				pileRep.empiler(po.getIpo()); // on empile l'ipo où se trouve le bsifaux
		
			break;

			case 64:
				po.modifier(pileRep.depiler(), po.getIpo() + 3); // On a mis plus trois car on prend en compte BINCOND qu'on va empiler
				po.produire(BINCOND);
				po.produire(pileRep.depiler()); // on sait où aller, là où on avait empilé avant l'évaluation de l'expression!
				
			break;

			case 65:
			pileRep.empiler(0); // On met un zéro ici, pour le différencier de celui qu'on va empiler après. 
			break;

			case 66:
			po.produire(BSIFAUX);
			po.produire(0);
			pileRep.empiler(po.getIpo()); // on empile l'ipo où se trouve le bsifaux
			break;

			case 67:
				po.modifier(pileRep.depiler(), po.getIpo() + 3);
				po.produire(BINCOND);
				po.produire(pileRep.depiler()); // on met ce qu'on a dans la pile de reprise 
				pileRep.empiler(po.getIpo()); 
			break;

			case 68:
				po.modifier(pileRep.depiler(), po.getIpo() + 1); // même raison que tout à l'heure pour le plus 1
			break;

			case 69:
				int adresseAmodifier = pileRep.depiler(); 
				while (adresseAmodifier != 0){
					int temp = po.getElt(adresseAmodifier); // on récupère l'élément ) l'adresse à modifier, l'adresse du préccédent BINCOND
					po.modifier(adresseAmodifier, po.getIpo() + 1);
					adresseAmodifier = temp ;
				}
			break;


			// PARTIE SUR LES PROCEDURES //
			case 100 : //Génération du saut jusqu'au main
				po.produire(BINCOND);
				po.produire(0);
				pileRep.empiler(po.getIpo());
				break;

			case 101: //résolution du saut
				po.modifier(pileRep.depiler(), po.getIpo()+1);
				break;
			
			case 102: 
			//Ereeur : vérif que l'identifiant n'est pas déjà déclaré 
			//remplissage tabSymb
				if (presentIdent(1) != 0){
					UtilLex.messErr("L'identifiant de procédure " + UtilLex.chaineIdent(UtilLex.numIdCourant) + " est déjà utilisé !");
				} 
				identProc=UtilLex.chaineIdent(UtilLex.numIdCourant);
				bc = it+1;
				placeIdent(UtilLex.numIdCourant, PROC, NEUTRE, po.getIpo()+1);
				placeIdent(-1, PRIVEE, NEUTRE, 0); //Nombre de paramètres à modifier plus tard
				countAdrrVar = 0; //pour l'ajout des variables locales
				countparams = 0; //pour l'ajout des paramètres
				break;

			case 103: 
				//Erreur : vérif que l'identifiant n'est pas déjà utilisé (par un paramètre)
			
				if (presentIdent(bc) != 0){
					UtilLex.messErr("L'identifiant de paramètre " + UtilLex.chaineIdent(UtilLex.numIdCourant) + " est déjà utilisé !");
				} 
				break;

			case 104: //ajout de l'identifiant comme paramètre fixe
			int index104=presentIdent(bc);
			if (index104!=0){
				tabSymb[index104].info=UtilLex.numIdCourant;
				tabSymb[index104].code=countparams;
				countparams++;
				
				}else{
					placeIdent(UtilLex.numIdCourant, PARAMFIXE, tCour, countparams);
					countparams++;
				}
				
				break;

			case 105: //ajout de l'identifiant comme paramètre modifiable
		
			int index56=presentIdent(bc);
			if (index56!=0){
				
			tabSymb[index56].info=UtilLex.numIdCourant;
			tabSymb[index56].code=countparams;
				countparams++;
			}else{
				placeIdent(UtilLex.numIdCourant, PARAMMOD, tCour, countparams);
				countparams++;
			}
				break;

			case 106: //modification de la table des symboles pour changer le nombre de paramètres
				tabSymb[bc+1].info = countparams;
				System.out.println("Modif dans la table : "+ countparams);
				break;

			case 107: //faire le ménage après la compilation de la procédure
				afftabSymb();

				po.produire(RETOUR);
				po.produire(tabSymb[bc+1].info);
				it = it - countAdrrVar;
				System.out.println("uuuuuuuuuuuuuuuuuuuu"+countparams);
				for (int i = it ; i > it-countparams;i--){
					tabSymb[i].code = -1;
				}

				bc = 1;
				afftabSymb();
				break;

			/**************************************
			 * Compilation separée
			 *****************************************/
			case 200:
				desc.setUnite("programme");
				break;
			case 201:
				desc.setUnite("module");
				break;
			case 202:// ajout dans la tabDEF
			int identDEF = UtilLex.numIdCourant;
			desc.ajoutDef(UtilLex.chaineIdent(identDEF));
				//if(desc.getNbDef()>1) UtilLex.messErr("Il y a plus d'une def");//TODO on verif si ce n'est pas la même def
				break;
			case 203:// ajout dans la tabREF
			int identREF = UtilLex.numIdCourant;
			desc.ajoutRef(UtilLex.chaineIdent(identREF));
			break;
			case 204:// incrementation de nb de param + placement dans la tabsymb
			//placeIdent(-1, PARAMFIXE, tCour, -1);
				countRefParamFixe++;
				countParamRef++;
					break;
			
		
			case 208:// incrementation de nb de param de la reference Modif
					countParamRef++;
					countRefParamMod++;
						break;
			case 205:// Modification de tabRef pour mettre le nb de param
				desc.modifRefNbParam(desc.getNbRef(), countParamRef);
				countParamRef=0;
				System.out.println(desc.toString());
				break;
			case 209:
				//placement des paramettres juste en dessous des Proc et Ref 
				while(countRefParamFixe>0){
					placeIdent(-1, PARAMFIXE, tCour, -1);
					countRefParamFixe--;
				}
				while(countRefParamMod>0){
					placeIdent(-1, PARAMMOD, tCour, -1);
					countRefParamMod--;
				}
				break;
				
			case 206://placement des ref dans tabSymb
				placeIdent(UtilLex.numIdCourant, PROC, NEUTRE, po.getIpo()+1);//TODO le +1 est il vraiment la ?
				placeIdent(-1, REF, NEUTRE, countParamRef);
				break;
			case 207:
				
				desc.modifDefNbParam(desc.presentDef(identProc), countparams);
				break;
				
			case 210: //on set taille code 
			System.out.println("-----------------"+po.getIpo());
				desc.setTailleCode(po.getIpo());
				break;
			case 255:
				po.produire(ARRET);
				System.out.println(desc.toString());
				po.constGen(); // Fichier pour nous pour lire la pile MAPILE
				po.constObj(); // Construit le fichier MAPILE
				afftabSymb(); // affichage de la table des symboles en fin de compilation
				break;

			// TODO
			/*
			 * bsifaux & bincond = on saute des calculs (ipo) avec ou sans condition.
			 * Globalement on lance
			 * un bsifaux avec l'argument 0 et on avise à partir du moment où on rentre à la
			 * fin d'un si. -> Si le haut de la pile = 0 alors on saute à arg1 sinon on fait
			 * rien.
			 * Le bincond lui saute directement des étapes sans se soucier du code non
			 * executé
			 */

			default:
				System.out.println("Point de generation non prevu dans votre liste");
				break;

		}
	}
}
