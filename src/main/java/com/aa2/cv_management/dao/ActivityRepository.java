package com.aa2.cv_management.dao;

import com.aa2.cv_management.model.entity.Activity;
import com.aa2.cv_management.model.enums.Nature;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByPersonId(Long personId);

    boolean existsByPersonIdAndYearAndNatureAndTitleIgnoreCase(
            Long personId, Integer year, Nature nature, String title);

    boolean existsByPersonIdAndYearAndNatureAndTitleIgnoreCaseAndIdNot(
            Long personId, Integer year, Nature nature, String title, Long id);

    /**
     * Activités dont le titre correspond à la recherche, pour les seules personnes
     * de la page affichée, en une requête et de la plus récente à la plus ancienne.
     */
    @Query("""
            select new com.aa2.cv_management.dao.ActivityMatch(a.person.id, a.title, a.nature, a.year)
            from Activity a
            where a.person.id in :personIds
              and lower(a.title) like lower(concat('%', :query, '%')) escape '\\'
            order by a.year desc, a.id desc
            """)
    List<ActivityMatch> findTitleMatches(@Param("personIds") Collection<Long> personIds,
                                         @Param("query") String query);
}