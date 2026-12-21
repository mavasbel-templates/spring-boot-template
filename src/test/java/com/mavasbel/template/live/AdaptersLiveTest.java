package com.mavasbel.template.live;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mavasbel.template.adapters.locale.ResourceLocaleAdapter;
import com.mavasbel.template.adapters.secrets.EnvSecretsAdapter;
import com.mavasbel.template.adapters.time.SystemClockAdapter;
import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.domain.errors.MissingError;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("live")
@Tag("UC-GRET")
class AdaptersLiveTest {

    @Test
    void readsEnglishAndSpanishBundles() {
        ResourceLocaleAdapter adapter = new ResourceLocaleAdapter();
        assertEquals("{greeting}, {name}! ({date})", adapter.text("en", "greeting"));
        assertEquals("¡{greeting}, {name}! ({date})", adapter.text("es", "greeting"));
        assertEquals("missing configuration: {name}", adapter.text("en", "error.missing_config"));
        assertEquals("falta la configuración: {name}", adapter.text("es", "error.missing_config"));
    }

    @Test
    void negativeCaseUnknownLocaleRejected() {
        ResourceLocaleAdapter adapter = new ResourceLocaleAdapter();
        BadInputError error = assertThrows(BadInputError.class, () -> adapter.text("fr", "greeting"));
        assertEquals("error.config_invalid", error.key());
        assertEquals("LOCALE", error.name());
    }

    @Test
    void readsRealProcessEnvironmentWhenAllowed() {
        EnvSecretsAdapter adapter = new EnvSecretsAdapter(System.getenv(), Set.of("PATH"));
        assertEquals(System.getenv("PATH"), adapter.require("PATH"));
    }

    @Test
    void negativeCaseDenyByDefaultWithRealEnvironment() {
        EnvSecretsAdapter adapter = new EnvSecretsAdapter(System.getenv(), Set.of());
        assertThrows(MissingError.class, () -> adapter.require("PATH"));
    }

    @Test
    void systemClockReturnsUtcToday() {
        LocalDate today = new SystemClockAdapter().today();
        assertEquals(LocalDate.now(Clock.systemUTC()), today);
    }
}
