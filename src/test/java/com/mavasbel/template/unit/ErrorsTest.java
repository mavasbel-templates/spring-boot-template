package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.domain.errors.MissingError;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-ERR")
class ErrorsTest {

    @Test
    void missingErrorCarriesKeyNameAndExit3() {
        MissingError error = new MissingError("error.missing_config", "GREETING_WORD");
        assertEquals("error.missing_config", error.key());
        assertEquals("GREETING_WORD", error.name());
        assertEquals(3, error.exitCode());
        assertEquals("error.missing_config:GREETING_WORD", error.getMessage());
    }

    @Test
    void negativeCaseBadInputCarriesExit2() {
        BadInputError error = new BadInputError("error.config_invalid", "name");
        assertEquals(2, error.exitCode());
        assertEquals("name", error.name());
    }
}
