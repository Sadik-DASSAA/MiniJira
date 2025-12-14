package exceptions;

/**
 * Erreur levée quand on cherche un ID qui n'existe pas.
 * Hérite de Exception (Chapitre 6).
 */
public class TacheIntrouvableException extends Exception {
    
    // Constructeur pour passer le message d'erreur
    public TacheIntrouvableException(String message) {
        super(message);
    }
}