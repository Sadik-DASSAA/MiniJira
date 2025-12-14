package models;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Commentaire implements Serializable {

    private static final long serialVersionUID = 1L;

    private String auteur;
    private String message;
    private LocalDateTime dateCreation;

    // Constructeur
    public Commentaire(String auteur, String message) {
        this.auteur = auteur;
        this.message = message;
        this.dateCreation = LocalDateTime.now(); // Date actuelle par défaut
    }

    // --- GETTERS (C'est ce qui vous manquait !) ---

    public String getAuteur() {
        return auteur;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    // Setter pour la date (utile si on charge depuis la BDD plus tard)
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    @Override
    public String toString() {
        return auteur + ": " + message;
    }
}