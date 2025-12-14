package models;

import com.jira.enums.Priorite;
import com.jira.enums.TypeBug;

/**
 * Classe Bug.
 * Hérite de Tache.
 * Spécificité : Elle possède un "TypeBug" (Frontend, Backend...) et une version.
 */
public class Bug extends Tache {

    private static final long serialVersionUID = 1L;

    // Attributs spécifiques au Bug
    private String versionDetectee;
    private TypeBug type;

    // Constructeur
    public Bug(String titre, String description, Priorite priorite, Utilisateur reporter, String versionDetectee, TypeBug type) {
        // 1. On initialise la partie "Tache" (Parent)
        super(titre, description, priorite, reporter);
        
        // 2. On initialise la partie "Bug" (Enfant)
        this.versionDetectee = versionDetectee;
        this.type = type;
    }

    // --- Implémentation du Polymorphisme ---
    
    /**
     * Calcule la complexité d'un bug.
     * Ici, on décide arbitrairement que la complexité dépend de la Priorité.
     * CRITIQUE vaut plus cher que BASSE.
     */
    @Override
    public int calculerComplexite() {
        // ordinal() renvoie la position dans l'enum (BASSE=0, MOYENNE=1, HAUTE=2, CRITIQUE=3)
        // On multiplie par 10 pour avoir un score.
        // Exemple : CRITIQUE (3) -> (3 + 1) * 10 = 40 points.
        if (this.priorite == null) return 10;
        return (this.priorite.ordinal() + 1) * 10;
    }

    @Override
    public String toString() {
        return "[BUG] " + super.toString() + " - Version: " + versionDetectee;
    }
    
    // --- Getters & Setters Complets ---
    
    public String getVersionDetectee() {
        return versionDetectee;
    }

    public void setVersionDetectee(String versionDetectee) {
        this.versionDetectee = versionDetectee;
    }

    public TypeBug getType() {
        return type;
    }

    public void setType(TypeBug type) {
        this.type = type;
    }
}