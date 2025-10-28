package com.example;

import java.io.IOException;

public class MainEtudiant{

	public static void main(String[] args) throws IOException {
		
		/*
		 * Création de 6 étudiants
		 */
		
		
		Etudiant etud1 = new Etudiant("Paul"); 

		Etudiant etud2 = new Etudiant("Jean", 24);
		Etudiant etud3 = new Etudiant("Abdoulkhader", 23);
		Etudiant etud4 = new Etudiant("Astrid", 26);
		Etudiant etud5 = new Etudiant("Paolo", 27);
		
		Etudiant etud6 = new Etudiant("Zoe", 26, 12, 14, 17);

		// ajout de notes aux étudiants 1 à 5 (Zoe a déja ses notes)
		etud1.setNoteProg(16);
		etud1.setNoteSyst(15);
		etud1.setNoteStage(14);

		etud2.setNoteProg(8);
		etud2.setNoteSyst(7);
		etud2.setNoteStage(11);

		etud3.setNoteProg(10);
		etud3.setNoteSyst(14);
		etud3.setNoteStage(11);

		etud4.setNoteProg(12);
		etud4.setNoteSyst(15);
		etud4.setNoteStage(18);

		etud5.setNoteProg(2);
		etud5.setNoteSyst(10);
		etud5.setNoteStage(12);

		// ajout d'inscriptions aux étudiants 
		etud1.setInscription(new Inscription(2, 2));
		etud2.setInscription(new Inscription(1, 3));
		etud3.setInscription(new Inscription(2, 3));
		etud4.setInscription(new Inscription(1, 2));
		etud5.setInscription(new Inscription(1, 2));
		etud6.setInscription(new Inscription(1, 1));
		
		/* 
		 * Création d'une promotion ayant ces 6 étudiants
		 */

		Promotion P = new Promotion(2021);
		 
		System.out.println( P.afficheEtudiants()); // promo vide
		
		//Inscription des étudiants dans la promotion 2019
		 	P.inscrire(etud1);
		    P.inscrire(etud2);
		    P.inscrire(etud3);
		    P.inscrire(etud4);
		    P.inscrire(etud5);
		    P.inscrire(etud6);	 
		    

	  System.out.println(P.afficheEtudiants());
	  
	  System.out.println("Taille de la promotion " + P.nbEtudiants());
	  
	  System.out.println("Etudiant numero 3" + P.getEtudiant(2));
	  
	  // Test d'autres méthodes
		 
	 
	  System.out.println("Moyenne generale de la promotion = "+ P.moyenneGenerale());
	  
	  System.out.println("Résultats  1------------------------------");
	  P.afficheResultats();
	  
	  System.out.println("Résultats  2------------------------------");
	  P.afficheResultats2();  
	  
	  System.out.println("Oscar inscrit ? "+ P.rechercheBool("oscar")+
		      "\n Zoe inscrit ? "+ P.rechercheBool("Zoe")+
		      "\n Paolo inscrit ? "+ P.rechercheBool("Paolo"));		
	  
	  System.out.println("Admis------------------------------");
	  for(Etudiant e : P.listeAdmis())
	    System.out.println(e.getNom()+" " + e.moyenne());
	    
	 
	  System.out.println("Liste des majors \n"+ P.majors() );
	  
	  // Utilisation de la classe ArrayList : 
	  // soit on met une directive "import java.util.ArrayList;", soit on met le nom complet java.util.ArrayList
		
	  java.util.ArrayList<Etudiant> listeNINF = P.nouveauxInscritsNonFrancophones();
	  
		    
	  System.out.println("Nombre de Nouveaux Inscrits Non Francophones: " + listeNINF.size() );
	  
	  System.out.println("Liste des Nouveaux Inscrits Non Francophones: ");
			  
	  for(Etudiant e : P.nouveauxInscritsNonFrancophones()) 
		
		  System.out.println("Nom : " + e.getNom() + " " + e.getInscription() );
			  	
			  
		 
		    
	}

}