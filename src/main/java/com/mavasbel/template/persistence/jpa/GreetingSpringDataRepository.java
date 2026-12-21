package com.mavasbel.template.persistence.jpa;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GreetingSpringDataRepository extends JpaRepository<GreetingEntity, Long> {
    List<GreetingEntity> findAllByOrderByIdAsc();
}
