package com.mavasbel.template.persistence.jpa;

import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.ports.outbound.PersistencePort;
import java.util.List;
import java.util.Optional;

public final class SpringDataPersistenceAdapter implements PersistencePort {

    private final GreetingSpringDataRepository repository;

    public SpringDataPersistenceAdapter(GreetingSpringDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public long save(String locale, String name, String greeting) {
        GreetingEntity entity = repository.save(new GreetingEntity(locale, name, greeting));
        return entity.getId();
    }

    @Override
    public Optional<GreetingRecord> findById(long id) {
        return repository.findById(id).map(SpringDataPersistenceAdapter::record);
    }

    @Override
    public List<GreetingRecord> findAll() {
        return repository.findAllByOrderByIdAsc().stream()
                .map(SpringDataPersistenceAdapter::record)
                .toList();
    }

    private static GreetingRecord record(GreetingEntity entity) {
        return new GreetingRecord(entity.getId(), entity.getLocale(), entity.getName(), entity.getGreeting());
    }
}
