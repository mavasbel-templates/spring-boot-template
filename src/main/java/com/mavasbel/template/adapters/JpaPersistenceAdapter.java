package com.mavasbel.template.adapters;

import com.mavasbel.template.ports.GreetingRecord;
import com.mavasbel.template.ports.PersistencePort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Optional;

public final class JpaPersistenceAdapter implements PersistencePort {

    private final EntityManagerFactory entityManagerFactory;

    public JpaPersistenceAdapter(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Override
    public long save(String locale, String name, String greeting) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            GreetingEntity entity = new GreetingEntity(locale, name, greeting);
            entityManager.persist(entity);
            entityManager.getTransaction().commit();
            return entity.getId();
        } finally {
            entityManager.close();
        }
    }

    @Override
    public List<GreetingRecord> findAll() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            return entityManager
                    .createQuery("select g from GreetingEntity g order by g.id", GreetingEntity.class)
                    .getResultList()
                    .stream()
                    .map(found ->
                            new GreetingRecord(found.getId(), found.getLocale(), found.getName(), found.getGreeting()))
                    .toList();
        } finally {
            entityManager.close();
        }
    }

    @Override
    public Optional<GreetingRecord> findById(long id) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            GreetingEntity entity = entityManager.find(GreetingEntity.class, id);
            return Optional.ofNullable(entity)
                    .map(found ->
                            new GreetingRecord(found.getId(), found.getLocale(), found.getName(), found.getGreeting()));
        } finally {
            entityManager.close();
        }
    }
}
