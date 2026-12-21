package com.mavasbel.template.unit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.mavasbel.template");

    @Test
    void coreDependsOnlyOnJavaAndCore() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.core..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages("java..", "com.mavasbel.template.core..", "com.mavasbel.template.ports..")
                .check(classes);
    }

    @Test
    void portsDependOnlyOnJava() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.ports..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages("java..", "com.mavasbel.template.ports..")
                .check(classes);
    }

    @Test
    void adaptersDoNotDependOnSpringOrComposition() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.adapters..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages(
                        "java..",
                        "com.mavasbel.template.adapters..",
                        "com.mavasbel.template.ports..",
                        "com.mavasbel.template.core..",
                        "jakarta..",
                        "org.springframework..")
                .check(classes);
    }
}
