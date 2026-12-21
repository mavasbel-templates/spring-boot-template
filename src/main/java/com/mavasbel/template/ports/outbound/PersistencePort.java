package com.mavasbel.template.ports.outbound;

import com.mavasbel.template.domain.models.GreetingRecord;
import java.util.List;
import java.util.Optional;

public interface PersistencePort {
    long save(String locale, String name, String greeting);

    Optional<GreetingRecord> findById(long id);

    List<GreetingRecord> findAll();
}
