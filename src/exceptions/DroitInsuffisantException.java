package exceptions;

/**
 * Erreur de sécurité (ex: un Dev veut valider une tâche).
 */
public class DroitInsuffisantException extends Exception {
    
    public DroitInsuffisantException(String message) {
        super(message);
    }
}