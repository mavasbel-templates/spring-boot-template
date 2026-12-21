package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mavasbel.template.adapters.locale.ResourceLocaleAdapter;
import com.mavasbel.template.adapters.time.SystemClockAdapter;
import com.mavasbel.template.domain.errors.BadInputError;
import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-GRET")
class AdaptersUnitTest {

    private final ResourceLocaleAdapter locale = new ResourceLocaleAdapter();

    @Test
    void readsEveryEnglishKey() {
        assertEquals("{greeting}, {name}! ({date})", locale.text("en", "greeting"));
        assertEquals("missing configuration: {name}", locale.text("en", "error.missing_config"));
        assertEquals("invalid configuration: {name}", locale.text("en", "error.config_invalid"));
    }

    @Test
    void readsSpanishInvalidConfigurationKey() {
        assertEquals("configuración no válida: {name}", locale.text("es", "error.config_invalid"));
    }

    @Test
    void negativeCaseUnknownLocaleRejected() {
        BadInputError error = assertThrows(BadInputError.class, () -> locale.text("fr", "greeting"));
        assertEquals("LOCALE", error.name());
    }

    @Test
    void negativeCaseMissingKeyRejected() {
        assertThrows(NullPointerException.class, () -> locale.text("en", "absent.key"));
    }

    @Test
    void systemClockReturnsUtcToday() {
        assertNotNull(new SystemClockAdapter().today());
        assertEquals(LocalDate.now(Clock.systemUTC()), new SystemClockAdapter().today());
    }
}
