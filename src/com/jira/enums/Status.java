package com.jira.enums;

/**
 * Définit les étapes de vie d'une tâche.
 * Ceci empêche d'écrire n'importe quoi comme statut.
 */

public enum Status {
    A_FAIRE,
    EN_COURS,
    TERMINE, // Fait par le Dev
    FERME    // Validé par le Chef
}