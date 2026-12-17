package com.aa2.cv_management.model.dto.person;

import lombok.Getter;
import lombok.Setter;

/**
 * Personne de l'annuaire, avec l'activité la plus récente qui explique sa présence
 * dans les résultats lorsqu'elle a été trouvée par un titre d'activité.
 */
@Getter
@Setter
public class PersonSearchResultDTO extends PersonResponseDTO {

    private MatchedActivityDTO matchedActivity;
    private int otherMatchedActivities;
}
