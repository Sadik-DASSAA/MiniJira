package models;

import com.jira.enums.Priorite;

/**
 * Classe UserStory (Fonctionnalité).
 * * Hérite de Tache.
 * * Spécificité : Elle possède des "Story Points" (complexité estimée par l'équipe).
 */
public class UserStory extends Tache {

    private static final long serialVersionUID = 1L;

    // Estimation de la difficulté (ex: 1, 2, 3, 5, 8, 13...)
    private int storyPoints;

    public UserStory(String titre, String description, Priorite priorite, Utilisateur reporter, int storyPoints) {
        super(titre, description, priorite, reporter);
        this.storyPoints = storyPoints;
    }

    // --- Implémentation du Polymorphisme ---
    
    /**
     * Pour une Story, la complexité EST simplement le nombre de points.
     */
    @Override
    public int calculerComplexite() {
        return this.storyPoints;
    }

    @Override
    public String toString() {
        return "[STORY] " + super.toString() + " - Points: " + storyPoints;
    }
}