package com.aa2.cv_management.dao;

import com.aa2.cv_management.model.entity.Person;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonRepository extends JpaRepository<Person, Long> {

    boolean existsByEmail(String email);

    Optional<Person> findByEmail(String email);

    /**
     * Recherche sans tenir compte des majuscules dans le nom, le prénom
     * et les titres des activités de chaque personne.
     * Le sous-select {@code exists} évite de renvoyer plusieurs fois la même personne.
     * Le paramètre doit déjà être échappé : {@code \} est le caractère d'échappement de {@code %} et {@code _}.
     */
    @Query("""
            select p from Person p
            where lower(p.lastName) like lower(concat('%', :query, '%')) escape '\\'
               or lower(p.firstName) like lower(concat('%', :query, '%')) escape '\\'
               or exists (
                    select a.id from Activity a
                    where a.person = p
                      and lower(a.title) like lower(concat('%', :query, '%')) escape '\\'
               )
            """)
    Page<Person> search(@Param("query") String query, Pageable pageable);

    @Query("""
            select p from Person p
            where lower(p.lastName) like lower(concat('%', :query, '%')) escape '\\'
               or lower(p.firstName) like lower(concat('%', :query, '%')) escape '\\'
            """)
    Page<Person> searchByName(@Param("query") String query, Pageable pageable);

    @Query("""
            select p from Person p
            where exists (
                    select a.id from Activity a
                    where a.person = p
                      and lower(a.title) like lower(concat('%', :query, '%')) escape '\\'
            )
            """)
    Page<Person> searchByActivityTitle(@Param("query") String query, Pageable pageable);

    /**
     * Remplace le mot de passe provisoire en une seule requête, seulement s'il n'a pas déjà été changé.
     * La base verrouille la ligne : en cas de demandes simultanées, une seule modifie le compte.
     *
     * @return 1 si le mot de passe a été remplacé, 0 s'il l'avait déjà été
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Person p
            set p.password = :password, p.mustChangePassword = false
            where p.id = :id and p.mustChangePassword = true
            """)
    int replaceProvisionalPassword(@Param("id") Long id, @Param("password") String password);
}
