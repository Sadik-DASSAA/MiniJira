package models;

/**
 * Classe Developpeur.
 * Concept : HÉRITAGE (Chapitre 3).
 * * Le mot-clé 'extends' signifie que le Developpeur récupère tous les attributs
 * (nom, email, id...) et méthodes de la classe Utilisateur.
 * * Nous n'avons pas besoin de les réécrire !
 */
public class Developpeur extends Utilisateur {

    private static final long serialVersionUID = 1L;
    
    // Attribut spécifique au Dev (optionnel selon le diagramme)
    private String specialite; // Ex: "Java", "Angular", "Test"

    // Constructeur
    public Developpeur(String nom, String prenom, String email, String specialite) {
        // 1. D'abord, on construit la partie "Utilisateur" (le parent)
        // Le mot-clé 'super' appelle le constructeur de la classe mère.
        super(nom, prenom, email);
        
        // 2. Ensuite, on initialise la partie spécifique
        this.specialite = specialite;
    }

    // Getter spécifique
    public String getSpecialite() {
        return specialite;
    }
    
    public void setSpecialite(String nouvelleSpecialite) {
        this.specialite = nouvelleSpecialite;
    }
    
    // Nous ajouterons les méthodes "travailler()" plus tard
    // quand la classe Tache existera.
}