package com.jira.enums;

/**
 * Définit l'urgence.
 * L'ordre est important : BASSE=0, CRITIQUE=3.
 * Utile pour trier les listes automatiquement.
 */

public enum Priorite {
    BASSE,
    MOYENNE,
    HAUTE,
    CRITIQUE
}