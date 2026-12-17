package com.aa2.cv_management.dao;

import com.aa2.cv_management.model.enums.Nature;

/**
 * Projection d'une activité dont le titre correspond à la recherche :
 * seules les colonnes affichées dans l'annuaire sont lues.
 */
public record ActivityMatch(Long personId, String title, Nature nature, Integer year) {
}
