package com.aa2.cv_management.service;

import com.aa2.cv_management.dao.ActivityRepository;
import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.exception.ActivityNotFoundException;
import com.aa2.cv_management.exception.ActivityOwnershipException;
import com.aa2.cv_management.exception.DuplicateActivityException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.InvalidFieldException;
import com.aa2.cv_management.exception.PersonNotFoundException;
import com.aa2.cv_management.model.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.model.dto.activity.ActivityResponseDTO;
import com.aa2.cv_management.model.entity.Activity;
import com.aa2.cv_management.model.entity.Person;
import java.time.Year;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestion des activités d'un CV. Seule la personne connectée peut modifier son propre CV,
 * et un CV ne peut pas contenir deux fois la même activité (même année, même nature et même titre,
 * sans tenir compte des majuscules).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ModelMapper modelMapper;
    private final PersonRepository personRepository;

    public ActivityResponseDTO getActivityById(Long personId, Long activityId) {
        return toResponse(findActivityOfPerson(personId, activityId));
    }

    public List<ActivityResponseDTO> getActivitiesByPersonId(Long personId) {
        findPersonById(personId);
        return activityRepository.findByPersonId(personId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ActivityResponseDTO createActivity(Long personId, ActivityRequestDTO request, Long currentPersonId) {
        checkCvOwnership(personId, currentPersonId);
        checkYearNotInFuture(request.getYear());
        Person person = findPersonById(personId);
        if (activityRepository.existsByPersonIdAndYearAndNatureAndTitleIgnoreCase(
                personId, request.getYear(), request.getNature(), request.getTitle())) {
            throw new DuplicateActivityException();
        }

        Activity activity = modelMapper.map(request, Activity.class);
        activity.setPerson(person);

        Activity savedActivity = activityRepository.save(activity);
        return toResponse(savedActivity);
    }

    @Transactional
    public ActivityResponseDTO updateActivity(Long personId, Long activityId, ActivityRequestDTO request,
                                              Long currentPersonId) {
        checkCvOwnership(personId, currentPersonId);
        checkYearNotInFuture(request.getYear());
        Activity activity = findActivityOfPerson(personId, activityId);
        if (activityRepository.existsByPersonIdAndYearAndNatureAndTitleIgnoreCaseAndIdNot(
                personId, request.getYear(), request.getNature(), request.getTitle(), activityId)) {
            throw new DuplicateActivityException();
        }

        modelMapper.map(request, activity);

        Activity savedActivity = activityRepository.save(activity);
        return toResponse(savedActivity);
    }

    @Transactional
    public void deleteActivity(Long personId, Long activityId, Long currentPersonId) {
        checkCvOwnership(personId, currentPersonId);
        Activity activity = findActivityOfPerson(personId, activityId);
        activityRepository.delete(activity);
    }

    private void checkYearNotInFuture(Integer year) {
        if (year != null && year > Year.now().getValue()) {
            throw new InvalidFieldException("year", ActivityRequestDTO.YEAR_MESSAGE);
        }
    }

    private void checkCvOwnership(Long personId, Long currentPersonId) {
        if (!personId.equals(currentPersonId)) {
            throw new ForbiddenOperationException("You can only modify your own CV.");
        }
    }

    private Activity findActivityOfPerson(Long personId, Long activityId) {
        findPersonById(personId);
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ActivityNotFoundException("Activity not found with id: " + activityId));
        if (!activity.getPerson().getId().equals(personId)) {
            throw new ActivityOwnershipException("This activity does not belong to this person.");
        }
        return activity;
    }

    private Person findPersonById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new PersonNotFoundException("Person not found with id: " + id));
    }

    private ActivityResponseDTO toResponse(Activity activity) {
        return modelMapper.map(activity, ActivityResponseDTO.class);
    }
}
