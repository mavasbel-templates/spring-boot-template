package com.mavasbel.template.adapters.locale;

import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.ports.outbound.LocalePort;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.Collectors;

public final class ResourceLocaleAdapter implements LocalePort {

    @Override
    public String text(String locale, String key) {
        Map<String, String> properties = load(locale);
        return Objects.requireNonNull(properties.get(key), key);
    }

    private Map<String, String> load(String locale) {
        InputStream stream = getClass().getResourceAsStream("/locales/" + locale + ".properties");
        if (stream == null) {
            throw new BadInputError("error.config_invalid", "LOCALE");
        }
        try (Scanner scanner = new Scanner(stream, StandardCharsets.UTF_8)) {
            scanner.useDelimiter("\\A");
            return scanner.next()
                    .lines()
                    .collect(Collectors.toMap(
                            line -> line.substring(0, line.indexOf('=')),
                            line -> line.substring(line.indexOf('=') + 1)));
        }
    }
}
