package com.mavasbel.template.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mavasbel.template.composition.ApiApplication;
import com.mavasbel.template.composition.EnvironmentValues;
import com.mavasbel.template.controllers.web.GreetingController;
import com.mavasbel.template.controllers.web.GreetingExceptionHandler;
import com.mavasbel.template.controllers.web.GreetingNotFound;
import com.mavasbel.template.controllers.web.GreetingRequest;
import com.mavasbel.template.controllers.web.GreetingResponse;
import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.domain.errors.MissingError;
import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.persistence.jpa.JpaPersistenceAdapter;
import jakarta.persistence.EntityManagerFactory;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@Tag("e2e")
@Tag("UC-GRET-API")
class GreetingApiE2ETest {

    @Test
    void positiveApiAndPersistenceFlow() {
        Map<String, String> env = Map.of("SECRETS_ALLOWED_PATHS", "GREETING_WORD", "GREETING_WORD", "Hello");
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(ApiApplication.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .initializers(
                        ctx -> ctx.getBeanFactory().registerSingleton("environmentValues", new EnvironmentValues(env)))
                .run()) {
            GreetingController controller = context.getBean(GreetingController.class);
            GreetingResponse created =
                    controller.create(new GreetingRequest("Ada", "en")).getBody();
            assertTrue(created.greeting().startsWith("Hello, Ada!"));
            assertEquals("en", created.locale());
            assertEquals(created, controller.get(created.id()));
            assertTrue(controller.list().contains(created));
            assertEquals("ok", controller.health());
            assertEquals(
                    "en",
                    controller.create(new GreetingRequest("Ada", " ")).getBody().locale());
            JpaPersistenceAdapter jpa = new JpaPersistenceAdapter(context.getBean(EntityManagerFactory.class));
            long id = jpa.save("en", "Ada", "Hello");
            GreetingRecord record = jpa.findById(id).orElseThrow();
            assertEquals("Ada", record.name());
            assertTrue(jpa.findById(id + 999L).isEmpty());
            assertTrue(jpa.findAll().stream().anyMatch(item -> item.name().equals("Ada")));
        }
    }

    @Test
    void negativeCasesInvalidNameMissingConfigAndNotFound() {
        Map<String, String> env = Map.of();
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(ApiApplication.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .initializers(
                        ctx -> ctx.getBeanFactory().registerSingleton("environmentValues", new EnvironmentValues(env)))
                .run()) {
            GreetingController controller = context.getBean(GreetingController.class);
            assertThrows(BadInputError.class, () -> controller.create(new GreetingRequest(" ", null)));
            assertThrows(MissingError.class, () -> controller.create(new GreetingRequest("Ada", "en")));
            assertThrows(GreetingNotFound.class, () -> controller.get(404L));
            GreetingExceptionHandler handler = new GreetingExceptionHandler();
            assertEquals(
                    400,
                    handler.badInput(new BadInputError("error.config_invalid", "name"))
                            .getStatusCode()
                            .value());
            assertEquals(
                    503,
                    handler.missing(new MissingError("error.missing_config", "GREETING_WORD"))
                            .getStatusCode()
                            .value());
            assertEquals(
                    404,
                    handler.notFound(new GreetingNotFound(7L)).getStatusCode().value());
            assertTrue(new GreetingNotFound(7L).getMessage().contains("7"));
        }
    }
}
