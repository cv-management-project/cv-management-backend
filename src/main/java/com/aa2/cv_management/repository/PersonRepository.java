package com.aa2.cv_management.repository;

import com.aa2.cv_management.entity.Person;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonRepository extends JpaRepository<Person, Long> {

    boolean existsByEmail(String email);

    Optional<Person> findByEmail(String email);

    @Query("""
            select p from Person p
            where lower(p.lastName) like lower(concat('%', :query, '%'))
               or lower(p.firstName) like lower(concat('%', :query, '%'))
               or exists (
                    select a.id from Activity a
                    where a.person = p
                      and lower(a.title) like lower(concat('%', :query, '%'))
               )
            """)
    Page<Person> search(@Param("query") String query, Pageable pageable);
}
