// Grammaire du langage PROJET
// CMPL L3info 
// Nathalie Girard, Veronique Masson, Laurent Perraudeau
// il convient d'y inserer les appels a {PtGen.pt(k);}
// relancer Antlr apres chaque modification et raffraichir le projet Eclipse le cas echeant

// attention l'analyse est poursuivie apres erreur si l'on supprime la clause rulecatch

grammar projet;

options {
  language=Java; k=1;
 }

@header {           
import java.io.IOException;
import java.io.DataInputStream;
import java.io.FileInputStream;
} 


// partie syntaxique :  description de la grammaire //
// les non-terminaux doivent commencer par une minuscule


@members {

 
// variables globales et methodes utiles a placer ici
  
}
// la directive rulecatch permet d'interrompre l'analyse a la premiere erreur de syntaxe
@rulecatch {
catch (RecognitionException e) {reportError (e) ; throw e ; }}


unite  :   unitprog {PtGen.pt(255);} EOF
      |    unitmodule  EOF
  ;
  
unitprog
  : 'programme' {PtGen.pt(200);} ident ':'  
     declarations  
     corps { System.out.println("succes, arret de la compilation "); }
  ;
  
unitmodule
  : 'module' {PtGen.pt(201);} ident ':' 
     declarations   
  ;
  
declarations
  : partiedef? partieref? consts? vars? decprocs? 
  ;
  
partiedef
  : 'def' ident {PtGen.pt(202);} (',' ident {PtGen.pt(202);} )* ptvg
  ;
  
partieref: 'ref'  specif {PtGen.pt(206);} {PtGen.pt(205);}{PtGen.pt(209);}  (','  specif{PtGen.pt(206);}{PtGen.pt(205);} {PtGen.pt(209);})* ptvg
  ;
  
specif  : ident {PtGen.pt(203);} ( 'fixe' '(' type {PtGen.pt(204);} ( ',' type {PtGen.pt(204);}  )* ')' )? 
                 ( 'mod'  '(' type {PtGen.pt(208);}  ( ',' type {PtGen.pt(208);} )* ')' )? 
  ;
  
consts  : 'const' ( ident {PtGen.pt(53);} '=' valeur {PtGen.pt(54);}  ptvg  )+ 
  ;
  
vars  : 'var'  ( type ident {PtGen.pt(21);}  ( ','   ident {PtGen.pt(21);} )* ptvg  )+ {PtGen.pt(22);}
  ;
  
type  : 'ent'  {PtGen.pt(19);}
  |     'bool' {PtGen.pt(20);}
  ;
  
decprocs: {PtGen.pt(100);} (decproc ptvg)+ {PtGen.pt(101);}
  ;
  
decproc :  'proc'  ident {PtGen.pt(102);}  parfixe? parmod? {PtGen.pt(106);}{PtGen.pt(207);} consts? vars?  corps {PtGen.pt(107);}
  ;
  
ptvg  : ';'
  | 
  ;
  
corps : 'debut' instructions {PtGen.pt(210);}'fin' 
  ;
  
parfixe: 'fixe' '(' pf ( ';' pf)* ')'
  ;
  
pf  : type ident {PtGen.pt(103);} {PtGen.pt(104);} ( ',' ident {PtGen.pt(103);} {PtGen.pt(104);} )*  
  ;

parmod  : 'mod' '(' pm ( ';' pm)* ')'
  ;
  
pm  : type ident {PtGen.pt(103);} {PtGen.pt(105);} ( ',' ident {PtGen.pt(103);} {PtGen.pt(105);} )*
  ;
  
instructions
  : instruction ( ';' instruction)*
  ;
  
instruction
  : inssi
  | inscond
  | boucle
  | lecture
  | ecriture
  | affouappel
  |
  ;
  
inssi : 'si' expression 'alors'{PtGen.pt(59);} instructions ('sinon'{PtGen.pt(60);}  instructions)? 'fsi'{PtGen.pt(61);} 
  ;
  
inscond : 'cond'  {PtGen.pt(65);}  expression  ':' {PtGen.pt(66);} instructions 
          (','  {PtGen.pt(67);}  expression  ':' {PtGen.pt(66);} instructions )* 
          ('aut'  {PtGen.pt(67);}  instructions | {PtGen.pt(68);} ) 
          'fcond' {PtGen.pt(69);}
  ;
  
boucle  : 'ttq' {PtGen.pt(62);}  expression 'faire' {PtGen.pt(63);}  instructions 'fait' {PtGen.pt(64);}  
  ;
  
lecture: 'lire'  '(' ident {PtGen.pt(55);}   ( ',' ident {PtGen.pt(55);}   )* ')'
  ;
  
ecriture: 'ecrire' '(' expression {PtGen.pt(56);}  ( ',' expression {PtGen.pt(56);}  )* ')'
   ;
  
affouappel
  : ident {PtGen.pt(57);} (    ':='  expression {PtGen.pt(58);}
            |   (effixes (effmods)?)?  {PtGen.pt(580);}
           )
  ;
  
effixes : '('  (expression {PtGen.pt(581);} (',' expression {PtGen.pt(581);} )*)? ')' 
  ;
  
effmods :'('  (ident {PtGen.pt(582);}  (',' ident  {PtGen.pt(582);} )*)? ')' 
  ; 
  
expression: (exp1)  ('ou' {PtGen.pt(52);}   exp1  {PtGen.pt(52);}{PtGen.pt(18);} )*
  ;
  
exp1  : exp2 ('et' {PtGen.pt(52);} exp2 {PtGen.pt(52);}  {PtGen.pt(17);} )*
  ;
  
exp2  : 'non'  exp2 {PtGen.pt(52);} {PtGen.pt(16);}
  | exp3  
  ;
  
exp3  : exp4 
  ( '=' {PtGen.pt(51);} exp4 {PtGen.pt(51);} {PtGen.pt(10);}
  | '<>'{PtGen.pt(51);}  exp4 {PtGen.pt(51);} {PtGen.pt(11);}
  | '>' {PtGen.pt(51);}  exp4 {PtGen.pt(51);} {PtGen.pt(12);}
  |  '>=' {PtGen.pt(51);}  exp4 {PtGen.pt(51);} {PtGen.pt(13);}
  | '<' {PtGen.pt(51);}  exp4 {PtGen.pt(51);} {PtGen.pt(14);}
  |  '<=' {PtGen.pt(51);} exp4 {PtGen.pt(51);} {PtGen.pt(15);} 
  ) ?
  ;
  
exp4  : exp5 
        ( '+'{PtGen.pt(51);}  exp5  {PtGen.pt(51);}{PtGen.pt(8);}
        | '-' {PtGen.pt(51);}  exp5  {PtGen.pt(51);}{PtGen.pt(9);}
        )*
  ;
   
exp5  : primaire 
        (  {PtGen.pt(51);}'*'   primaire {PtGen.pt(51);}{PtGen.pt(6);} 
          | {PtGen.pt(51);} 'div'  primaire {PtGen.pt(51);}{PtGen.pt(7);} 
        )*
  ;
  
primaire: valeur {PtGen.pt(70);}
  | ident {PtGen.pt(50);} {PtGen.pt(5);} 
  | '(' expression ')' 
  ;
  
valeur  : nbentier {PtGen.pt(1);}
  | '+' nbentier {PtGen.pt(1);}
  | '-' nbentier {PtGen.pt(2);}
  | 'vrai' {PtGen.pt(3);}
  | 'faux' {PtGen.pt(4);}
  ;

// partie lexicale  : cette partie ne doit pas etre modifiee  //
// les unites lexicales de ANTLR doivent commencer par une majuscule
// Attention : ANTLR n'autorise pas certains traitements sur les unites lexicales, 
// il est alors ncessaire de passer par un non-terminal intermediaire 
// exemple : pour l'unit lexicale INT, le non-terminal nbentier a du etre introduit
 
      
nbentier  :   INT { UtilLex.valEnt = Integer.parseInt($INT.text);}; // mise a jour de valEnt

ident : ID  { UtilLex.traiterId($ID.text); } ; // mise a jour de numIdCourant
     // tous les identificateurs seront places dans la table des identificateurs, y compris le nom du programme ou module
     // (NB: la table des symboles n'est pas geree au niveau lexical mais au niveau du compilateur)
        
  
ID  :   ('a'..'z'|'A'..'Z')('a'..'z'|'A'..'Z'|'0'..'9'|'_')* ; 
     
// zone purement lexicale //

INT :   '0'..'9'+ ;
WS  :   (' '|'\t' |'\r')+ {skip();} ; // definition des "blocs d'espaces"
RC  :   ('\n') {UtilLex.incrementeLigne(); skip() ;} ; // definition d'un unique "passage a la ligne" et comptage des numeros de lignes

COMMENT
  :  '\{' (.)* '\}' {skip();}   // toute suite de caracteres entouree d'accolades est un commentaire
  |  '#' ~( '\r' | '\n' )* {skip();}  // tout ce qui suit un caractere diese sur une ligne est un commentaire
  ;

// commentaires sur plusieurs lignes
ML_COMMENT    :   '/*' (options {greedy=false;} : .)* '*/' {$channel=HIDDEN;}
    ;	   



	   
