package models;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Classe Sprint.
 * Représente une itération courte de travail.
 * Optimisée pour fonctionner avec les Sets et la Base de Données.
 */
public class Sprint implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nom;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private boolean estActif;

    // Collection pour stocker les tâches du sprint (Unicité garantie)
    private Set<Tache> taches;

    public Sprint(String nom, LocalDate dateDebut, LocalDate dateFin) {
        this.id = UUID.randomUUID().toString(); // Génération auto de l'ID
        this.nom = nom;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.estActif = false;
        
        // Initialisation de la collection vide
        this.taches = new HashSet<>();
    }

    // --- Méthodes Métier ---

    public void ajouterTache(Tache t) {
        if (t != null) {
            this.taches.add(t);
        }
    }
    
    public void demarrer() {
        this.estActif = true;
    }
    
    public void cloturer() {
        this.estActif = false;
    }

    // --- Getters & Setters ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) { // Setter ajouté (utile pour modif)
        this.nom = nom;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public boolean isEstActif() {
        return estActif;
    }

    public void setEstActif(boolean estActif) {
        this.estActif = estActif;
    }

    public Set<Tache> getTaches() {
        return taches;
    }

    // --- IMPORTANT : Equals & HashCode ---
    // Ces méthodes sont OBLIGATOIRES quand on utilise des Sets (HashSet)
    // Elles permettent à Java de comprendre que 2 objets avec le même ID sont le MÊME Sprint.

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sprint sprint = (Sprint) o;
        return Objects.equals(id, sprint.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nom + " (" + (estActif ? "En cours" : "Planifié") + ")";
    }
}