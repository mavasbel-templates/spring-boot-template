package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mavasbel.template.controllers.web.GreetingController;
import com.mavasbel.template.controllers.web.GreetingExceptionHandler;
import com.mavasbel.template.controllers.web.GreetingNotFound;
import com.mavasbel.template.controllers.web.GreetingRequest;
import com.mavasbel.template.controllers.web.GreetingResponse;
import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.domain.errors.MissingError;
import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.persistence.jpa.GreetingEntity;
import com.mavasbel.template.persistence.jpa.GreetingSpringDataRepository;
import com.mavasbel.template.persistence.jpa.SpringDataPersistenceAdapter;
import com.mavasbel.template.ports.inbound.GreetUseCase;
import com.mavasbel.template.ports.outbound.PersistencePort;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-GRET-API")
class WebAndSpringDataTest {

    private static GreetingEntity entity(long id) throws Exception {
        GreetingEntity entity = new GreetingEntity("en", "Ada", "Hello, Ada!");
        Field field = GreetingEntity.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(entity, id);
        return entity;
    }

    @Test
    void springDataAdapterMapsAllOperations() throws Exception {
        GreetingSpringDataRepository repository = mock(GreetingSpringDataRepository.class);
        SpringDataPersistenceAdapter adapter = new SpringDataPersistenceAdapter(repository);
        when(repository.save(any(GreetingEntity.class))).thenReturn(entity(5L));
        when(repository.findById(5L)).thenReturn(Optional.of(entity(5L)));
        when(repository.findById(6L)).thenReturn(Optional.empty());
        when(repository.findAllByOrderByIdAsc()).thenReturn(List.of(entity(5L)));
        GreetingRecord expected = new GreetingRecord(5L, "en", "Ada", "Hello, Ada!");
        assertEquals(5L, adapter.save("en", "Ada", "Hello, Ada!"));
        assertEquals(Optional.of(expected), adapter.findById(5L));
        assertEquals(Optional.empty(), adapter.findById(6L));
        assertEquals(List.of(expected), adapter.findAll());
    }

    @Test
    void controllerHandlesAllRoutesAndErrors() {
        GreetUseCase useCase = mock(GreetUseCase.class);
        PersistencePort persistence = mock(PersistencePort.class);
        GreetingRecord record = new GreetingRecord(1L, "en", "Ada", "Hello, Ada!");
        when(useCase.greetAndSave("en", "Ada")).thenReturn(record);
        when(useCase.greetAndSave("es", "Ada")).thenReturn(new GreetingRecord(2L, "es", "Ada", "Hola"));
        when(persistence.findById(1L)).thenReturn(Optional.of(record));
        when(persistence.findById(2L)).thenReturn(Optional.empty());
        when(persistence.findAll()).thenReturn(List.of(record));
        GreetingController controller = new GreetingController(useCase, persistence);
        assertEquals(
                201,
                controller
                        .create(new GreetingRequest("Ada", null))
                        .getStatusCode()
                        .value());
        assertEquals(
                "en",
                controller.create(new GreetingRequest("Ada", " ")).getBody().locale());
        assertEquals(
                "es",
                controller.create(new GreetingRequest("Ada", "es")).getBody().locale());
        assertEquals("Hello, Ada!", controller.get(1L).greeting());
        assertThrows(GreetingNotFound.class, () -> controller.get(2L));
        assertEquals(List.of(GreetingResponse.from(record)), controller.list());
        assertEquals("ok", controller.health());
    }

    @Test
    void exceptionHandlerMapsStatusesAndBodies() {
        GreetingExceptionHandler handler = new GreetingExceptionHandler();
        assertEquals(
                400,
                handler.badInput(new BadInputError("error.config_invalid", "name"))
                        .getStatusCode()
                        .value());
        assertEquals(
                503,
                handler.missing(new MissingError("error.missing_config", "x"))
                        .getStatusCode()
                        .value());
        assertEquals(
                404, handler.notFound(new GreetingNotFound(9L)).getStatusCode().value());
        assertEquals(
                "error.not_found",
                handler.notFound(new GreetingNotFound(9L)).getBody().get("error"));
    }
}
