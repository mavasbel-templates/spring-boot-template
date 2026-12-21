package com.mavasbel.template.live;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.persistence.jpa.GreetingEntity;
import com.mavasbel.template.persistence.jpa.JpaPersistenceAdapter;
import jakarta.persistence.EntityManagerFactory;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("live")
@Tag("UC-GRET")
class JpaPersistenceAdapterLiveTest {

    private EntityManagerFactory h2Factory() {
        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.connection.url", "jdbc:h2:mem:livepersistence;DB_CLOSE_DELAY=-1")
                .applySetting("hibernate.connection.driver_class", "org.h2.Driver")
                .applySetting("hibernate.connection.username", "sa")
                .applySetting("hibernate.connection.password", "")
                .applySetting("hibernate.hbm2ddl.auto", "create-drop")
                .applySetting("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .build();
        SessionFactory factory = new MetadataSources(registry)
                .addAnnotatedClass(GreetingEntity.class)
                .buildMetadata()
                .buildSessionFactory();
        return factory;
    }

    @Test
    void persistsAndReloadsThroughRealHibernateAndH2() {
        EntityManagerFactory factory = h2Factory();
        try {
            JpaPersistenceAdapter adapter = new JpaPersistenceAdapter(factory);
            long id = adapter.save("en", "Ada", "Hi, Ada!");
            Optional<GreetingRecord> found = adapter.findById(id);
            assertTrue(found.isPresent());
            GreetingRecord record = found.get();
            assertEquals(id, record.id());
            assertEquals("en", record.locale());
            assertEquals("Ada", record.name());
            assertEquals("Hi, Ada!", record.greeting());
            assertFalse(adapter.findById(id + 1000L).isPresent());
        } finally {
            factory.close();
        }
    }

    @Test
    void negativeCaseClosedFactoryFails() {
        EntityManagerFactory factory = h2Factory();
        factory.close();
        JpaPersistenceAdapter adapter = new JpaPersistenceAdapter(factory);
        assertNotNull(assertThrows(IllegalStateException.class, () -> adapter.save("en", "Ada", "Hi")));
    }
}
