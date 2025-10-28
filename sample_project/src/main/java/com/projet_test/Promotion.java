package com.example;
import java.util.*; // classes ArrayList et Collections


public class Promotion
{
  /*-------------- attributs ------------------*/
  private int annee; 
  private ArrayList<Etudiant> listeEtudiants;
  // on pourrait créer l'ArrayList ici, mais on choisit de le faire dans chaque constructeur
  
  
  /*-------------- constructeurs ------------------*/

  public Promotion()
  {
	this.annee = 0;
    this.listeEtudiants = new ArrayList<Etudiant>();
  
  }

  public Promotion(int a)
  {
	this.annee = a;
    this.listeEtudiants = new ArrayList<Etudiant>();
  
  }

  
  /*-------------- accesseurs ------------------*/

	public int getAnnee()
	{ return this.annee; }
	
	public void setAnnee(int a)
	{ if (a > 0) this.annee=a; }
	
	
	// pas demandé dans l'énoncé
	public ArrayList<Etudiant> getListeEtudiants()
	{
		// pour éviter que la liste retournée soit modifiable
		// on fait appel à la méthode statique unmodifiableList de la classe Collections
		// le type de retour de cette méthode étant List<> et pas ArrayList<>
		// on doit faire une conversion de type (un "cast") pour dire que c'est bien un ArrayList
		
		return (ArrayList<Etudiant>) Collections.unmodifiableList(listeEtudiants);
		
	}
	
  /*-------------- autres méthodes ------------------*/

 public void inscrire(Etudiant e)
	  {
		if (! this.listeEtudiants.contains(e))
	    this.listeEtudiants.add(e);
	  }
	
 public int nbEtudiants()
	{
		return this.listeEtudiants.size();
	}

   
  public String afficheEtudiants() 
  // bien que cette méthode s'appelle affiche, elle n'affiche pas mais retourne une chaîne de caractère 
  {
  	if (listeEtudiants.isEmpty()) 
  		return "La promotion ne contient pas d'étudiants";
  	else 
  		return listeEtudiants.toString(); // appel à toString() de la classe ArrayList
 }
  
 public Etudiant getEtudiant(int i)
	{	
		if (i >=0 && i < this.listeEtudiants.size())
			return this.listeEtudiants.get(i);
		else 
			return null;
	}


  public double moyenneGenerale()
  {
	  if (this.nbEtudiants()==0)
		  return 0;
	  else
	  {
		  int i; 
		  double sommeGenerale=0;
		  for (i=0; i < this.nbEtudiants(); i++)
			  sommeGenerale = sommeGenerale + this.getEtudiant(i).moyenne();
		  return (sommeGenerale / this.nbEtudiants());
	  }
  }
  
  // 2 versions de afficheResultats()  qui diffèrent par l'écriture de leur boucle for

  public void afficheResultats()
  {
    int i; 
    for (i=0; i<this.listeEtudiants.size(); i++)
      {
    	System.out.println(this.listeEtudiants.get(i).ligneResultat());
      }
  }
  
  public void afficheResultats2()
  {
   
    for (Etudiant e : this.listeEtudiants)
      {
    	System.out.println(e.ligneResultat());
      }
  }
  
  // Recherche avec une boucle while 

  public Etudiant recherche(String nom)
  // retourne le premier étudiant ayant ce nom s'il y en a un, sinon null
  {
    int i=0; 
    boolean trouve = false;
    while (i < this.nbEtudiants() && !trouve)
	   {
    	   if (this.getEtudiant(i).getNom().equals(nom)) 
    		   trouve = true;
    	   	else i = i+1; //on peut aussi écrire : i++;
	   }
    if (trouve) return this.getEtudiant(i);
    else return null;
  }
  
  public boolean rechercheBool(String nom)
  //retourne vrai s'il y a un étudiant avec ce nom, sinon faux
  {
    int i=0; 
    boolean trouve = false;
    while (i < this.nbEtudiants() && ! trouve)
	   {
    	   if (this.getEtudiant(i).getNom().equals(nom)) 
    		   trouve = true;
    	   else i = i+1; //on peut aussi écrire : i++;
	   }
    return trouve;
  }
  
  // Recherche avec une boucle for 

 public Etudiant recherche2(String nom)
//retourne le premier étudiant ayant ce nom s'il y en a un, sinon null
  {
    for (Etudiant e : listeEtudiants)
    {
	     if (e.getNom().equals(nom)) 
	    	 return e;
    }
    return null;
  }

 
  public ArrayList<Etudiant> listeAdmis()
  {

    ArrayList<Etudiant> lesAdmis = new ArrayList<Etudiant>();   
    for (int i=0; i < nbEtudiants(); i++)
      {
		  if (this.getEtudiant(i).moyenne() >= 10 )
			  lesAdmis.add(this.getEtudiant(i));
      }
    return lesAdmis;
  }
  
  
  public  String major()
  // On suppose qu'il n'ya pas deux moyennes identiques
  {
   int i; 
   Etudiant major = null;
   double moyenneCourante, meilleureMoyenne = 0;
    
   for (i=0; i<nbEtudiants(); i++)
	   {
	     moyenneCourante = this.getEtudiant(i).moyenne();
	     if (moyenneCourante > meilleureMoyenne) 
	       {
			  meilleureMoyenne = moyenneCourante;
			  major = this.getEtudiant(i);
	       }
		
	   }
    if (major != null) return "Le major de la promotion est " + major.getNom();
    else return "La promotion ne contient aucun étudiant";
  }	
 

  public  ArrayList<Etudiant> majors()
  {
    int i; 
    ArrayList<Etudiant> listemajors = new ArrayList<Etudiant>();
    
	// On cherche d'abord la meilleure moyenne
    
    double moyenneCourante, meilleureMoyenne = 0;
    for (i=0; i<nbEtudiants(); i++)
	   {
	     moyenneCourante = this.getEtudiant(i).moyenne();
	     if (moyenneCourante > meilleureMoyenne) 
			 meilleureMoyenne = moyenneCourante;
	   }

	// On recupere les etudiants qui ont cette meilleure moyenne 

	for (i=0; i<nbEtudiants(); i++)
	   {
	     if (this.getEtudiant(i).moyenne() == meilleureMoyenne)
			 listemajors.add(this.getEtudiant(i));
	   } 

    return listemajors;
  }
  
  public ArrayList<Etudiant> nouveauxInscritsNonFrancophones()
  {
    int i; 
    ArrayList<Etudiant> lesNINF = new ArrayList<Etudiant>();   
    for (i=0; i<nbEtudiants(); i++)
      {
		  Etudiant etudiantCourant = getEtudiant(i);
		  if (  (etudiantCourant.getInscription().getCodeInscription() == 1 )
				&& (etudiantCourant.getInscription().getCodePays() == 2 ) )
			  lesNINF.add(etudiantCourant);
      }
    return lesNINF;
  } 
  
}