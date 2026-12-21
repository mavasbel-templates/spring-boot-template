package com.mavasbel.template.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mavasbel.template.composition.Application;
import com.mavasbel.template.controllers.cli.ApplicationResult;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("e2e")
@Tag("UC-GRET")
class GreetingE2ETest {

    private static final Map<String, String> ALLOWED = Map.of(
            "SECRETS_ALLOWED_PATHS", "GREETING_WORD,OTHER",
            "GREETING_WORD", "Hello");

    @Test
    void positiveEnglishGreeting() {
        ApplicationResult result = Application.run(new String[] {"en", "Ada"}, ALLOWED);
        assertEquals(0, result.exitCode());
        assertTrue(result.message().matches("Hello, Ada! \\(\\d{4}-\\d{2}-\\d{2}\\)"));
    }

    @Test
    void positiveSpanishGreeting() {
        ApplicationResult result = Application.run(new String[] {"es", "Ada"}, ALLOWED);
        assertEquals(0, result.exitCode());
        assertTrue(result.message().startsWith("¡Hello, Ada! ("));
    }

    @Test
    void negativeCaseMissingAllowList() {
        ApplicationResult result = Application.run(new String[] {"en", "Ada"}, Map.of("GREETING_WORD", "Hello"));
        assertEquals(3, result.exitCode());
        assertEquals("error: missing configuration: GREETING_WORD", result.message());
    }

    @Test
    void negativeCaseAllowListDoesNotIncludeName() {
        ApplicationResult result = Application.run(
                new String[] {"en", "Ada"}, Map.of("SECRETS_ALLOWED_PATHS", "OTHER", "GREETING_WORD", "Hello"));
        assertEquals(3, result.exitCode());
        assertEquals("error: missing configuration: GREETING_WORD", result.message());
    }

    @Test
    void negativeCaseAllowedButValueMissing() {
        ApplicationResult result =
                Application.run(new String[] {"en", "Ada"}, Map.of("SECRETS_ALLOWED_PATHS", "GREETING_WORD"));
        assertEquals(3, result.exitCode());
        assertEquals("error: missing configuration: GREETING_WORD", result.message());
    }

    @Test
    void negativeCaseAllowedButValueBlank() {
        ApplicationResult result = Application.run(
                new String[] {"en", "Ada"}, Map.of("SECRETS_ALLOWED_PATHS", "GREETING_WORD", "GREETING_WORD", " "));
        assertEquals(3, result.exitCode());
        assertEquals("error: missing configuration: GREETING_WORD", result.message());
    }

    @Test
    void negativeCaseUnknownLocale() {
        ApplicationResult result = Application.run(new String[] {"fr", "Ada"}, ALLOWED);
        assertEquals(2, result.exitCode());
        assertEquals("error: invalid configuration: LOCALE", result.message());
    }

    @Test
    void negativeCaseBlankName() {
        ApplicationResult result = Application.run(new String[] {"en", " "}, ALLOWED);
        assertEquals(2, result.exitCode());
        assertEquals("error: invalid configuration: name", result.message());
    }

    @Test
    void negativeCaseSpanishMissingSecret() {
        ApplicationResult result = Application.run(new String[] {"es", "Ada"}, Map.of());
        assertEquals(3, result.exitCode());
        assertEquals("error: falta la configuración: GREETING_WORD", result.message());
    }

    @Test
    void negativeCaseSpanishBlankName() {
        ApplicationResult result = Application.run(new String[] {"es", " "}, ALLOWED);
        assertEquals(2, result.exitCode());
        assertEquals("error: configuración no válida: name", result.message());
    }

    @Test
    void negativeCaseNullName() {
        ApplicationResult result = Application.run(new String[] {"en", null}, ALLOWED);
        assertEquals(2, result.exitCode());
        assertEquals("error: invalid configuration: name", result.message());
    }

    @Test
    void negativeCaseWrongArgumentCount() {
        ApplicationResult result = Application.run(new String[] {"en"}, ALLOWED);
        assertEquals(2, result.exitCode());
        assertEquals("error: invalid configuration: ARGS", result.message());
    }

    @Test
    void negativeCaseNoArgumentsThroughSystemEnvironmentEntry() {
        ApplicationResult result = Application.run(new String[] {});
        assertEquals(2, result.exitCode());
        assertEquals("error: invalid configuration: ARGS", result.message());
    }
}
