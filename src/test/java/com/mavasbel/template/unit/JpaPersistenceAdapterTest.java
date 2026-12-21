package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.persistence.jpa.GreetingEntity;
import com.mavasbel.template.persistence.jpa.JpaPersistenceAdapter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-GRET")
class JpaPersistenceAdapterTest {

    private final EntityManagerFactory factory = mock(EntityManagerFactory.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final EntityTransaction transaction = mock(EntityTransaction.class);
    private final JpaPersistenceAdapter adapter = new JpaPersistenceAdapter(factory);

    @Test
    void savesThroughRealTransactionAndReturnsGeneratedId() throws Exception {
        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);
        doAnswer(invocation -> {
                    GreetingEntity entity = invocation.getArgument(0);
                    Field id = GreetingEntity.class.getDeclaredField("id");
                    id.setAccessible(true);
                    id.set(entity, 7L);
                    return null;
                })
                .when(entityManager)
                .persist(any(GreetingEntity.class));
        assertEquals(7L, adapter.save("en", "Ada", "Hi, Ada!"));
        verify(transaction).begin();
        verify(entityManager).persist(any(GreetingEntity.class));
        verify(transaction).commit();
        verify(entityManager).close();
    }

    @Test
    void negativeCaseSaveFailureStillClosesEntityManager() {
        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);
        doThrow(new IllegalStateException("db down")).when(entityManager).persist(any(GreetingEntity.class));
        assertThrows(IllegalStateException.class, () -> adapter.save("en", "Ada", "Hi"));
        verify(entityManager).close();
    }

    @Test
    void negativeCaseFindFailureStillClosesEntityManager() {
        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.find(GreetingEntity.class, 3L)).thenThrow(new IllegalStateException("db down"));
        assertThrows(IllegalStateException.class, () -> adapter.findById(3L));
        verify(entityManager).close();
    }

    @Test
    void entityHasDefaultConstructorForOrm() {
        GreetingEntity entity = new GreetingEntity();
        assertTrue(entity.getId() == null);
    }

    @Test
    void findsExistingRecordAndClosesEntityManager() throws Exception {
        GreetingEntity entity = new GreetingEntity("es", "Ada", "Hola");
        Field id = GreetingEntity.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(entity, 3L);
        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.find(GreetingEntity.class, 3L)).thenReturn(entity);
        Optional<GreetingRecord> found = adapter.findById(3L);
        assertTrue(found.isPresent());
        assertEquals(3L, found.get().id());
        assertEquals("es", found.get().locale());
        assertEquals("Ada", found.get().name());
        assertEquals("Hola", found.get().greeting());
        verify(entityManager).close();
    }

    @Test
    void listsAllRecordsAndClosesEntityManager() throws Exception {
        GreetingEntity entity = new GreetingEntity("es", "Ada", "Hola");
        Field id = GreetingEntity.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(entity, 3L);
        @SuppressWarnings("unchecked")
        TypedQuery<GreetingEntity> query = mock(TypedQuery.class);
        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.createQuery("select g from GreetingEntity g order by g.id", GreetingEntity.class))
                .thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(entity));
        assertEquals(List.of(new GreetingRecord(3L, "es", "Ada", "Hola")), adapter.findAll());
        verify(entityManager).close();
    }

    @Test
    void negativeCaseListFailureStillClosesEntityManager() {
        @SuppressWarnings("unchecked")
        TypedQuery<GreetingEntity> query = mock(TypedQuery.class);
        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.createQuery("select g from GreetingEntity g order by g.id", GreetingEntity.class))
                .thenReturn(query);
        when(query.getResultList()).thenThrow(new IllegalStateException("db down"));
        assertThrows(IllegalStateException.class, () -> adapter.findAll());
        verify(entityManager).close();
    }

    @Test
    void negativeCaseMissingIdReturnsEmptyAndCloses() {
        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.find(GreetingEntity.class, 99L)).thenReturn(null);
        assertFalse(adapter.findById(99L).isPresent());
        verify(entityManager).close();
    }
}
