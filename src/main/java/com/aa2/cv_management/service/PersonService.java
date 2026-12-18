package com.aa2.cv_management.service;

import com.aa2.cv_management.dao.ActivityMatch;
import com.aa2.cv_management.dao.ActivityRepository;
import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.exception.AccountNotFoundException;
import com.aa2.cv_management.exception.EmailAlreadyUsedException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.InvalidFieldException;
import com.aa2.cv_management.exception.PersonNotFoundException;
import com.aa2.cv_management.model.dto.ValidationRules;
import com.aa2.cv_management.model.dto.person.MatchedActivityDTO;
import com.aa2.cv_management.model.dto.person.PersonCreateRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonResponseDTO;
import com.aa2.cv_management.model.dto.person.PersonSearchResultDTO;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.model.enums.SearchField;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PersonService {

    private final PersonRepository personRepository;
    private final ActivityRepository activityRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * Ajoute une personne par cooptation. Le mot de passe choisi par le membre connecté est provisoire :
     * la nouvelle personne devra le remplacer à sa première connexion.
     *
     * @throws AccountNotFoundException si le compte du membre connecté a été supprimé entre-temps
     */
    @Transactional
    public PersonResponseDTO createPerson(PersonCreateRequestDTO request, Long currentPersonId) {
        if (!personRepository.existsById(currentPersonId)) {
            throw new AccountNotFoundException();
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new InvalidFieldException("password", ValidationRules.PASSWORD_REQUIRED_MESSAGE);
        }
        checkPasswordLength(request.getPassword());
        if (personRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyUsedException(request.getEmail());
        }

        Person person = modelMapper.map(request, Person.class);
        person.setPassword(passwordEncoder.encode(request.getPassword()));
        person.setMustChangePassword(true);

        Person savedPerson = personRepository.save(person);
        return toResponse(savedPerson);
    }

    public PersonResponseDTO getPersonById(Long id) {
        return toResponse(findPersonById(id));
    }

    /**
     * Recherche dans l'annuaire selon le champ choisi. Sans recherche, aucune activité n'est lue.
     * Sinon, une seule requête supplémentaire récupère les activités correspondantes
     * des personnes de la page, ce qui évite le problème N+1.
     */
    public Page<PersonSearchResultDTO> searchPersons(String query, SearchField field, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return personRepository.findAll(pageable).map(person -> toSearchResult(person, List.of()));
        }
        String pattern = escapeLikePattern(query.trim());
        Page<Person> persons = switch (field) {
            case NAME -> personRepository.searchByName(pattern, pageable);
            case ACTIVITY -> personRepository.searchByActivityTitle(pattern, pageable);
            case ALL -> personRepository.search(pattern, pageable);
        };
        if (field == SearchField.NAME || persons.isEmpty()) {
            return persons.map(person -> toSearchResult(person, List.of()));
        }
        List<Long> personIds = persons.map(Person::getId).getContent();
        Map<Long, List<ActivityMatch>> matchesByPerson = activityRepository
                .findTitleMatches(personIds, pattern).stream()
                .collect(Collectors.groupingBy(ActivityMatch::personId));
        return persons.map(person -> toSearchResult(person, matchesByPerson.getOrDefault(person.getId(), List.of())));
    }

    /**
     * Modifie le profil de la personne connectée. Le mot de passe n'est jamais modifié ici :
     * seuls les champs de {@link PersonRequestDTO} sont copiés, même si la requête reçue est une sous-classe.
     */
    @Transactional
    public PersonResponseDTO updatePerson(Long id, PersonRequestDTO request, Long currentPersonId) {
        checkOwnership(id, currentPersonId);
        Person person = findPersonById(id);
        personRepository.findByEmail(request.getEmail())
                .filter(existingPerson -> !existingPerson.getId().equals(person.getId()))
                .ifPresent(existingPerson -> {
                    throw new EmailAlreadyUsedException(request.getEmail());
                });

        modelMapper.typeMap(PersonRequestDTO.class, Person.class).map(request, person);

        Person updatedPerson = personRepository.save(person);
        return toResponse(updatedPerson);
    }

    @Transactional
    public void deletePerson(Long id, Long currentPersonId) {
        checkOwnership(id, currentPersonId);
        Person person = findPersonById(id);
        personRepository.delete(person);
    }

    /**
     * Vérification faite ici et non dans le DTO, car la limite de BCrypt se compte en octets.
     */
    private void checkPasswordLength(String password) {
        if (ValidationRules.isPasswordTooLong(password)) {
            throw new InvalidFieldException("password", ValidationRules.PASSWORD_MAX_MESSAGE);
        }
    }

    private void checkOwnership(Long personId, Long currentPersonId) {
        if (!personId.equals(currentPersonId)) {
            throw new ForbiddenOperationException("You can only modify your own profile.");
        }
    }

    private Person findPersonById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new PersonNotFoundException("Person not found with id: " + id));
    }

    private PersonResponseDTO toResponse(Person person) {
        return modelMapper.map(person, PersonResponseDTO.class);
    }

    private PersonSearchResultDTO toSearchResult(Person person, List<ActivityMatch> matches) {
        PersonSearchResultDTO result = modelMapper.map(person, PersonSearchResultDTO.class);
        if (!matches.isEmpty()) {
            ActivityMatch mostRecent = matches.get(0);
            result.setMatchedActivity(new MatchedActivityDTO(mostRecent.title(), mostRecent.nature(), mostRecent.year()));
            result.setOtherMatchedActivities(matches.size() - 1);
        }
        return result;
    }

    /**
     * Fait chercher littéralement les caractères {@code %} et {@code _},
     * qui sont des jokers pour l'opérateur SQL {@code like}.
     */
    private static String escapeLikePattern(String query) {
        return query.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
