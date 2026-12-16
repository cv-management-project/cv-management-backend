package com.aa2.cv_management.repository;

import com.aa2.cv_management.entity.Activity;
import com.aa2.cv_management.enums.Nature;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByPersonId(Long personId);

    boolean existsByPersonIdAndYearAndNatureAndTitleIgnoreCase(
            Long personId, Integer year, Nature nature, String title);

    boolean existsByPersonIdAndYearAndNatureAndTitleIgnoreCaseAndIdNot(
            Long personId, Integer year, Nature nature, String title, Long id);
}