package com.example;

import java.util.Scanner;

public class Etudiant {

	/****************** Partie attributs ****************************************/

	private String nom;
	private double noteProg, noteSyst, noteStage;
	private int age;
	private Inscription inscription; // ajout d'un attribut inscription

	/******************** Partie Constructeurs ***************************/
	
	// le constructeur donné dans l'énoncé
	
	public Etudiant(String nom, int age, int codeinsc, int codePays) {
		this.nom = nom;
		this.age = age;
		this.inscription = new Inscription(codeinsc, codePays);
	}
	
	// les deux autres constructeurs demandés
	
	 public Etudiant(String nom, int age, 
			                        double noteProg, double noteSyst, double noteStage,
			 	            		int codeinsc, int codePays) {
			this.setNom(nom);
			this.setAge(age);
			this.setNoteProg(noteProg);
			this.setNoteSyst(noteSyst);
			this.setNoteStage(noteStage);
			this.inscription = new Inscription(codeinsc, codePays);
		}

		public Etudiant(String nom, int age, 
									   double noteProg, double noteSyst, double noteStage,
									   Inscription insc) {
			
		// ici insc doit référencer une instance d'Inscription déjà créée
			this.setNom(nom);
			this.setAge(age);
			this.setNoteProg(noteProg);
			this.setNoteSyst(noteSyst);
			this.setNoteStage(noteStage);
			this.setInscription(insc); // initialisation avec l'inscription passée en paramètres

		}

	// Constructeurs qui existaient déjà : l'attribut inscription reste à null
		
	// Constructeur par défaut
		public Etudiant() {}
		
	public Etudiant(String name) {
		this.setNom(name);
	}

	public Etudiant(String nom, int age) {
		this.setNom(nom);
		this.setAge(age);
	}

	public Etudiant(String nom, double noteProg, double noteSyst, double noteStage) {
		this.setNom(nom);
		this.setNoteProg(noteProg);
		this.setNoteSyst(noteSyst);
		this.setNoteStage(noteStage);
	}

	public Etudiant(String nom, int age, double noteProg, 
									double noteSyst, double noteStage) {
		this.setNom(nom);
		this.setAge(age);
		this.setNoteProg(noteProg);
		this.setNoteSyst(noteSyst);
		this.setNoteStage(noteStage);

	}


	/************************* Partie Accesseurs ***********************/


	public String getNom() {
		return this.nom;
	}

	public void setNom(String name) {
		this.nom = name;
	}


	public int getAge() {
		return this.age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public double getNoteProg() {
		return this.noteProg;
	}

	public void setNoteProg(double noteProg) {
		if (0 < noteProg && noteProg < 20)
			this.noteProg = noteProg;
		else
			System.out.println("La note doit etre comprise entre 0 et 20");
	}

	public double getNoteSyst() {
		return this.noteSyst;
	}

	public void setNoteSyst(double noteSyst) {
		if (0 < noteSyst && noteSyst < 20)
			this.noteSyst = noteSyst;
		else
			System.out.println("La note doit etre comprise entre 0 et 20");

	}

	public double getNoteStage() {
		return this.noteStage;
	}

	public void setNoteStage(double noteStage) {
		if (0 < noteStage && noteStage < 20)
			this.noteStage = noteStage;
		else
			System.out.println("La note doit etre comprise entre 0 et 20");
	}

	// accesseurs pour le nouvel attribut inscription
	public Inscription getInscription() {
		return this.inscription;
	}

	public void setInscription(Inscription insc) {
		this.inscription = insc;
	}

	/***********************************************************************************/

	/******************************
	 * Partie méthodes
	 ***************************************/

	// dans la méthode toString(), on ajoute l'appel à la méthode toString (de la classe Inscription) 
	// à partir de l'attribut inscription : this.inscription.toString()

	public String toString() {
		return "Etudiant [nom=" + this.nom + ", noteProg=" + this.noteProg 
				+ ", noteSyst=" + this.noteSyst + ", noteStage=" + this.noteStage
				+ ", age=" + this.age + ",inscription: " + this.inscription.toString() + "]";
	}

	// on ajoute la saisie des 2 codes qui servent à créer et initialiser l'inscription

	public void saisie(Scanner scan) throws java.io.IOException {
		System.out.println("Entrez le nom de l'étudiant");
		this.setNom(scan.next());
		System.out.println("Entrez l'âge de l'étudiant");
		this.setAge(scan.nextInt());
		System.out.println("Entrez la note de programmation");
		this.setNoteProg(scan.nextInt());
		System.out.println("Entrez la note de systeme");
		this.setNoteSyst(scan.nextInt());
		System.out.println("Entrez la note de stage");
		this.setNoteStage(scan.nextInt());
		System.out.println("Entrez le code d'inscription et le code pays");
		this.inscription = new Inscription(scan.nextInt(), scan.nextInt());
		// variante :
		// this.inscription = new Inscription();
		// this.inscription.setCodeInscription(scan.nextInt());
		// System.out.println("Entrez le code pays");
		// this.inscription.setCodePays(scan.nextInt());
	}

	// la suite est inchangée

	public double moyenne() {
		return (this.noteProg + this.noteSyst + this.noteStage) / 3;
	}


	public String mention() {
		double moy = moyenne();
		if (moy < 10)
			return "ajourné";
		else if (moy < 12)
			return "passable";
		else if (moy < 14)
			return "assez bien";
		else if (moy < 16)
			return "bien";
		else
			return "très bien";
	}


	public String ligneResultat(){
		
		String result = this.nom + " Moyenne :  " 
		                         + this.moyenne() 
		                         + " Mention : "
		                         + this.mention();			
		 if (this.moyenne()<10) 
				 {
			 		result += "\n Modules obtenus : ";
			 		if (this.noteProg >=10) result += "Programmation ";
			 		if (this.noteSyst >=10) result += "Système ";
			 		if (this.noteStage >=10) result += "Stage ";
				 }
		return result;
		}
	
}