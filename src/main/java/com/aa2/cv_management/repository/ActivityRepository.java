package com.aa2.cv_management.repository;

import com.aa2.cv_management.entity.Activity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByPersonId(Long personId);
}