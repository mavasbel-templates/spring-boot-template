package com.mavasbel.template;

import com.mavasbel.template.composition.Application;
import com.mavasbel.template.composition.ApplicationResult;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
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
