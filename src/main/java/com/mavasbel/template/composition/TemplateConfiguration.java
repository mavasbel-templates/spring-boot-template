package com.mavasbel.template.composition;

import com.mavasbel.template.adapters.locale.ResourceLocaleAdapter;
import com.mavasbel.template.adapters.secrets.EnvSecretsAdapter;
import com.mavasbel.template.adapters.time.SystemClockAdapter;
import com.mavasbel.template.controllers.cli.GreetingCli;
import com.mavasbel.template.persistence.jpa.GreetingSpringDataRepository;
import com.mavasbel.template.persistence.jpa.SpringDataPersistenceAdapter;
import com.mavasbel.template.ports.inbound.GreetUseCase;
import com.mavasbel.template.ports.outbound.ClockPort;
import com.mavasbel.template.ports.outbound.LocalePort;
import com.mavasbel.template.ports.outbound.PersistencePort;
import com.mavasbel.template.ports.outbound.SecretsPort;
import com.mavasbel.template.services.GreetService;
import java.util.Set;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.mavasbel.template.persistence.jpa")
@EntityScan(basePackages = "com.mavasbel.template.persistence.jpa")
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
        return new GreetService(locale, secrets, clock, persistence);
    }

    @Bean
    public GreetingCli greetingCli(GreetUseCase useCase, LocalePort locale) {
        return new GreetingCli(useCase, locale);
    }
}
