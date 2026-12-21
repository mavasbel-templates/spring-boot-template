package com.mavasbel.template.composition;

import com.mavasbel.template.controllers.cli.ApplicationResult;
import com.mavasbel.template.controllers.cli.GreetingCli;
import java.util.Map;
import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public final class Application {

    private Application() {}

    public static ApplicationResult run(String[] args) {
        return run(args, System.getenv());
    }

    public static ApplicationResult run(String[] args, Map<String, String> environment) {
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(SpringBootTemplateApplication.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .initializers(applicationContext -> applicationContext
                        .getBeanFactory()
                        .registerSingleton("environmentValues", new EnvironmentValues(environment)))
                .run()) {
            return context.getBean(GreetingCli.class).execute(args);
        }
    }
}
