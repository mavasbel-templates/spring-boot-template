package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.domain.errors.MissingError;
import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.ports.outbound.ClockPort;
import com.mavasbel.template.ports.outbound.LocalePort;
import com.mavasbel.template.ports.outbound.PersistencePort;
import com.mavasbel.template.ports.outbound.SecretsPort;
import com.mavasbel.template.services.GreetService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-GRET")
class GreetUseCaseTest {

    private final LocalePort locale = (tag, key) -> "{greeting}, {name}! ({date})";
    private final ClockPort clock = () -> LocalDate.of(2026, 12, 20);
    private final PersistencePort persistence = new com.mavasbel.template.testsupport.InMemoryPersistenceAdapter();

    @Test
    void greetsWithSecretWordDateAndName() {
        SecretsPort secrets = name -> "Hi";
        GreetService useCase = new GreetService(locale, secrets, clock, persistence);
        assertEquals("Hi, Ada! (2026-12-20)", useCase.greet("en", "Ada"));
    }

    @Test
    void negativeCaseBlankNameRejectedBeforeSecretLookup() {
        SecretsPort secrets = name -> {
            throw new AssertionError("secret must not be read");
        };
        GreetService useCase = new GreetService(locale, secrets, clock, persistence);
        assertThrows(BadInputError.class, () -> useCase.greet("en", " "));
        assertThrows(BadInputError.class, () -> useCase.greet("en", null));
    }

    @Test
    void negativeCaseMissingPersistedRecordFails() {
        PersistencePort missing = new PersistencePort() {
            @Override
            public long save(String locale, String name, String greeting) {
                return 42L;
            }

            @Override
            public Optional<GreetingRecord> findById(long id) {
                return Optional.empty();
            }

            @Override
            public List<GreetingRecord> findAll() {
                return List.of();
            }
        };
        GreetService useCase = new GreetService(locale, name -> "Hi", clock, missing);
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> useCase.greet("en", "Ada"));
        assertEquals("missing saved greeting: 42", error.getMessage());
    }

    @Test
    void negativeCaseMissingSecretPropagates() {
        SecretsPort secrets = name -> {
            throw new MissingError("error.missing_config", name);
        };
        GreetService useCase = new GreetService(locale, secrets, clock, persistence);
        assertThrows(MissingError.class, () -> useCase.greet("en", "Ada"));
    }
}
