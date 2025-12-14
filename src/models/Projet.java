package models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

// Importation des Enums
import com.jira.enums.Status;

/**
 * Classe Projet.
 * C'est le conteneur racine.
 * Il contient le "Backlog" (Liste globale de toutes les tâches).
 * Il contient l'historique des Sprints.
 */
public class Projet implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nom;
    
    // Le chef de projet responsable
    private Utilisateur manager; 

    // LE BACKLOG : Liste ordonnée de toutes les tâches (Bugs + Stories)
    private List<Tache> backlog;

    // Liste des Sprints
    private List<Sprint> sprints;

    public Projet(String nom, Utilisateur manager) {
        this.id = UUID.randomUUID().toString(); // Génère un ID par défaut
        this.nom = nom;
        this.manager = manager;
        
        // Initialisation des listes vides pour éviter le NullPointerException
        this.backlog = new ArrayList<>();
        this.sprints = new ArrayList<>();
    }

    // --- Méthodes Métier ---

    /**
     * Ajoute un ticket dans la réserve (Backlog).
     */
    public void ajouterTache(Tache t) {
        if (t != null) {
            this.backlog.add(t);
        }
    }

    /**
     * Crée un nouveau sprint dans ce projet.
     */
    public void ajouterSprint(Sprint s) {
        if (s != null) {
            this.sprints.add(s);
        }
    }
    
    /**
     * Récupère toutes les tâches qui ne sont pas encore terminées.
     */
    public List<Tache> getTachesEnCours() {
        List<Tache> result = new ArrayList<>();
        for (Tache t : backlog) {
            // On exclut les tâches finies ou fermées
            if (t.getStatut() != Status.TERMINE && t.getStatut() != Status.FERME) {
                result.add(t);
            }
        }
        return result;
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
    
    public void setNom(String nom) {
        this.nom = nom;
    }

    // --- C'EST ICI QUE C'ÉTAIT MANQUANT ---
    public Utilisateur getManager() {
        return manager;
    }

    public void setManager(Utilisateur manager) {
        this.manager = manager;
    }
    // ---------------------------------------

    public List<Tache> getBacklog() {
        return backlog;
    }

    public List<Sprint> getSprints() {
        return sprints;
    }
    
    // --- IMPORTANT : Comparaison d'objets (Robustesse) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Projet projet = (Projet) o;
        return Objects.equals(id, projet.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nom + " (Chef: " + (manager != null ? manager.getNom() : "Aucun") + ")";
    }
}