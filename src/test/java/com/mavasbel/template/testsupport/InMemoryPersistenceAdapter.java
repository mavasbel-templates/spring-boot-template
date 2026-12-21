package com.mavasbel.template.testsupport;

import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.ports.outbound.PersistencePort;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryPersistenceAdapter implements PersistencePort {

    private final Map<Long, GreetingRecord> records = new HashMap<>();
    private long nextId = 1L;

    @Override
    public long save(String locale, String name, String greeting) {
        long id = nextId++;
        records.put(id, new GreetingRecord(id, locale, name, greeting));
        return id;
    }

    @Override
    public Optional<GreetingRecord> findById(long id) {
        return Optional.ofNullable(records.get(id));
    }

    @Override
    public List<GreetingRecord> findAll() {
        return records.values().stream()
                .sorted(Comparator.comparingLong(GreetingRecord::id))
                .toList();
    }
}
