package models;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects; // Important pour equals/hashCode
import java.util.UUID;

import com.jira.enums.Priorite;
import com.jira.enums.Status;

import interfaces.IWorkFlow;

/**
 * Classe Abstraite Tache.
 * Concepts clés :
 * 1. abstract : On ne peut pas créer une "Tache" vide. Ce sera soit un Bug, soit une Story.
 * 2. implements IWorkFlow : On est obligé de coder changerStatut() et assignerA().
 * 3. implements Comparable : Tri automatique par priorité.
 * 4. implements Serializable : Pour la sauvegarde.
 */
public abstract class Tache implements IWorkFlow, Serializable, Comparable<Tache> {

    private static final long serialVersionUID = 1L;

    // Attributs protected pour les classes filles (Bug, Feature)
    protected String id;
    protected String titre;
    protected String description;
    protected LocalDate dateCreation;
    protected Status status; // Attention : Assurez-vous que l'Enum s'appelle bien "Status"
    protected Priorite priorite;
    
    // Relations
    protected Utilisateur reporter; // Qui a créé la tâche
    protected Developpeur assignee; // Qui travaille dessus

    // Gestion des commentaires (Chat)
    protected List<Commentaire> commentaires;

    // Constructeur
    public Tache(String titre, String description, Priorite priorite, Utilisateur reporter) {
        this.id = UUID.randomUUID().toString();
        this.titre = titre;
        this.description = description;
        this.priorite = priorite;
        this.reporter = reporter;
        
        // Valeurs par défaut
        this.dateCreation = LocalDate.now(); 
        this.status = Status.A_FAIRE;
        this.commentaires = new ArrayList<>(); // Initialisation propre de la liste
    }

    // --- Getters & Setters essentiels ---

    public void setId(String id) {
        this.id = id;
    }
    
    public String getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public Status getStatut() { return status; }
    public Priorite getPriorite() { return priorite; }
    public Developpeur getAssignee() { return assignee; }
    public List<Commentaire> getCommentaires() { return commentaires; }

    // --- Implémentation du contrat IWorkFlow ---

    @Override
    public void changerStatut(Status nouveauStatut) {
        this.status = nouveauStatut;
    }

    @Override
    public void assignerA(Developpeur dev) {
        this.assignee = dev;
    }

    @Override
    public boolean estTerminee() {
        return this.status == Status.TERMINE || this.status == Status.FERME;
    }

    // --- Méthode Abstraite (Polymorphisme) ---
    public abstract int calculerComplexite();

    // --- Implémentation de Comparable (Pour le tri) ---
    @Override
    public int compareTo(Tache autreTache) {
        // Tri par priorité décroissante (CRITIQUE en premier)
        if (this.priorite == null || autreTache.priorite == null) return 0;
        return autreTache.priorite.compareTo(this.priorite);
    }
    
    // --- GESTION DES COMMENTAIRES ---
    
    public void ajouterCommentaire(Commentaire c) {
        if (c != null) {
            this.commentaires.add(c);
        }
    }

    // --- ESSENTIEL POUR LES SPRINTS (Set<Tache>) ---
    // Sans ça, le Set<Tache> dans Sprint.java ne marchera pas correctement.

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tache tache = (Tache) o;
        return Objects.equals(id, tache.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "[" + status + "] " + titre + " (Prio: " + priorite + ")";
    }
}