package com.aa2.cv_management.service;

import com.aa2.cv_management.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.dto.activity.ActivityResponseDTO;
import com.aa2.cv_management.entity.Activity;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.exception.ActivityNotFoundException;
import com.aa2.cv_management.exception.ActivityOwnershipException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.PersonNotFoundException;
import com.aa2.cv_management.repository.ActivityRepository;
import com.aa2.cv_management.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final ModelMapper modelMapper;
    private final PersonRepository personRepository;

    public ActivityResponseDTO getActivityById(Long personId,Long id){
        findPersonById(personId);
        Activity activity=findActivityById(id);

        if(!activity.getPerson().getId().equals(personId)){
            throw new ActivityOwnershipException("This activity does not belong to this person.");
        }
        return modelMapper.map(activity,ActivityResponseDTO.class);
    }

    public List<ActivityResponseDTO> getActivitiesByPersonId(Long personId){
        findPersonById(personId);
        return activityRepository.findByPersonId(personId).stream()
                .map(activity -> modelMapper.map(activity, ActivityResponseDTO.class))
                .toList();
    }

    public ActivityResponseDTO createActivity(Long personId, ActivityRequestDTO activityRequestDTO, Long currentPersonId){
        checkCvOwnership(personId, currentPersonId);
        Person person=findPersonById(personId);
        Activity activity=modelMapper.map(activityRequestDTO,Activity.class);
        activity.setPerson(person);

        Activity savedActivity = activityRepository.save(activity);
        return modelMapper.map(savedActivity, ActivityResponseDTO.class);


    }

    public ActivityResponseDTO updateActivity(Long personId, Long activityId, ActivityRequestDTO activityRequestDTO, Long currentPersonId){
        checkCvOwnership(personId, currentPersonId);
        Person person=findPersonById(personId);
        Activity activity=findActivityById(activityId);
        if(!activity.getPerson().getId().equals(person.getId())){
            throw new ActivityOwnershipException("This activity does not belong to this person.");
        }
        modelMapper.map(activityRequestDTO, activity);
        Activity activitySaved=activityRepository.save(activity);
         return modelMapper.map(activitySaved,ActivityResponseDTO.class);
    }

    public void deleteActivity(Long personId, Long activityId, Long currentPersonId){
        checkCvOwnership(personId, currentPersonId);
        findPersonById(personId);
        Activity activity=findActivityById(activityId);
        if (!activity.getPerson().getId().equals(personId)){
            throw new ActivityOwnershipException("This activity does not belong to this person.");
        }
        activityRepository.delete(activity);
    }


    private void checkCvOwnership(Long personId, Long currentPersonId) {
        if (!personId.equals(currentPersonId)) {
            throw new ForbiddenOperationException("You can only modify your own CV.");
        }
    }

    private Person findPersonById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new PersonNotFoundException("Person not found with id: " + id));
    }

    private  Activity findActivityById(Long id){
        return activityRepository.findById(id).orElseThrow(()-> new ActivityNotFoundException("Activity not found with id: " + id));
    }


}
