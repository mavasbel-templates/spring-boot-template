package com.mavasbel.template.composition;

import com.mavasbel.template.adapters.EnvSecretsAdapter;
import com.mavasbel.template.adapters.GreetingSpringDataRepository;
import com.mavasbel.template.adapters.ResourceLocaleAdapter;
import com.mavasbel.template.adapters.SpringDataPersistenceAdapter;
import com.mavasbel.template.adapters.SystemClockAdapter;
import com.mavasbel.template.core.GreetUseCase;
import com.mavasbel.template.ports.ClockPort;
import com.mavasbel.template.ports.LocalePort;
import com.mavasbel.template.ports.PersistencePort;
import com.mavasbel.template.ports.SecretsPort;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemplateConfiguration {

    @Bean
    public LocalePort localePort() {
        return new ResourceLocaleAdapter();
    }

    @Bean
    public SecretsPort secretsPort(EnvironmentValues environment) {
        String raw = environment.values().getOrDefault("SECRETS_ALLOWED_PATHS", "");
        Set<String> allowed = raw.isBlank() ? Set.of() : Set.of(raw.split(","));
        return new EnvSecretsAdapter(environment.values(), allowed);
    }

    @Bean
    public ClockPort clockPort() {
        return new SystemClockAdapter();
    }

    @Bean
    public PersistencePort persistencePort(GreetingSpringDataRepository repository) {
        return new SpringDataPersistenceAdapter(repository);
    }

    @Bean
    public GreetUseCase greetUseCase(
            LocalePort locale, SecretsPort secrets, ClockPort clock, PersistencePort persistence) {
        return new GreetUseCase(locale, secrets, clock, persistence);
    }

    @Bean
    public GreetingCli greetingCli(GreetUseCase useCase, LocalePort locale) {
        return new GreetingCli(useCase, locale);
    }
}
