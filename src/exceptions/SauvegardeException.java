package exceptions;

/**
 * Erreur technique lors de l'écriture du fichier (Chapitre 7).
 */
public class SauvegardeException extends Exception {

    public SauvegardeException(String message) {
        super(message);
    }
    
    // Constructeur pour garder la trace de l'erreur d'origine
    public SauvegardeException(String message, Throwable cause) {
        super(message, cause);
    }
}