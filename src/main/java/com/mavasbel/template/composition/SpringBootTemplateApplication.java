package com.mavasbel.template.composition;

import com.mavasbel.template.controllers.cli.ApplicationResult;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.mavasbel.template")
public class SpringBootTemplateApplication {

    public static void main(String[] args) {
        ApplicationResult result = Application.run(args);
        if (result.exitCode() == 0) {
            System.out.println(result.message());
        } else {
            System.err.println(result.message());
        }
        System.exit(result.exitCode());
    }
}
