package models;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Classe Mère Abstraite Utilisateur.
 * Version Corrigée pour l'affichage dans les JComboBox.
 */
public abstract class Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String id;
    protected String nom;
    protected String prenom;
    protected String email;
    protected String motDePasse;
    
    protected boolean actif = true; 

    public Utilisateur(String nom, String prenom, String email) {
        this.id = UUID.randomUUID().toString();
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = "1234"; 
    }

    // --- GETTERS & SETTERS ---

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    // --- MÉTHODES MÉTIER ---

    public boolean seConnecter(String passwordCandidat) {
        if (this.motDePasse == null) return false;
        return this.motDePasse.equals(passwordCandidat);
    }

    public String getNomComplet() {
        return this.nom + " " + this.prenom;
    }

    // --- MÉTHODES STANDARD JAVA ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Utilisateur that = (Utilisateur) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // --- CORRECTION DU PROBLÈME D'AFFICHAGE ---
    // C'est cette méthode qui est utilisée par les listes déroulantes (JComboBox)
    @Override
    public String toString() {
        // Sécurité : si le nom ou le prénom est null, on affiche quand même quelque chose
        String n = (this.nom != null) ? this.nom : "";
        String p = (this.prenom != null) ? this.prenom : "";
        String e = (this.email != null) ? this.email : "Pas d'email";
        
        return n + " " + p + " (" + e + ")";
    }
}