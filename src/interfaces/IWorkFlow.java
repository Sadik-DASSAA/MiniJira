package interfaces;

import com.jira.enums.Status;
import models.Developpeur;

/**
 * Interface IWorkFlow.
 * * Chapitre 3 : Interfaces.
 * * Une interface définit un comportement commun.
 * * Toute classe qui implémente IWorkFlow "promet" de savoir changer de statut
 * * et de pouvoir être assignée à un développeur.
 */
public interface IWorkFlow {

    /**
     * Change l'état d'avancement (ex: passer de A_FAIRE à EN_COURS).
     * @param nouveauStatut Le statut cible.
     */
    void changerStatut(Status nouveauStatut);

    /**
     * Assigne la responsabilité à un développeur.
     * @param dev L'objet Developpeur responsable.
     */
    void assignerA(Developpeur dev);

    /**
     * Vérifie si le travail est fini.
     * @return true si le statut est TERMINE ou FERME.
     */
    boolean estTerminee();
}