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
    void domainDependsOnlyOnJavaAndDomain() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.domain..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages("java..", "com.mavasbel.template.domain..")
                .check(classes);
    }

    @Test
    void portsDependOnlyOnJavaPortsAndDomain() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.ports..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages("java..", "com.mavasbel.template.ports..", "com.mavasbel.template.domain..")
                .check(classes);
    }

    @Test
    void servicesDependOnlyOnJavaPortsAndDomain() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.services..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages(
                        "java..",
                        "com.mavasbel.template.services..",
                        "com.mavasbel.template.ports..",
                        "com.mavasbel.template.domain..")
                .check(classes);
    }

    @Test
    void adaptersDependOnlyOnJavaAdaptersPortsAndDomain() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.adapters..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages(
                        "java..",
                        "com.mavasbel.template.adapters..",
                        "com.mavasbel.template.ports..",
                        "com.mavasbel.template.domain..")
                .check(classes);
    }

    @Test
    void persistenceDependsOnlyOnJavaPersistencePortsDomainJpaAndSpring() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.persistence..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages(
                        "java..",
                        "com.mavasbel.template.persistence..",
                        "com.mavasbel.template.ports..",
                        "com.mavasbel.template.domain..",
                        "jakarta..",
                        "org.springframework..")
                .check(classes);
    }

    @Test
    void controllersDependOnPortsDomainAndWebFrameworkOnly() {
        noClasses()
                .that()
                .resideInAPackage("com.mavasbel.template.controllers..")
                .should()
                .dependOnClassesThat()
                .resideOutsideOfPackages(
                        "java..",
                        "com.mavasbel.template.controllers..",
                        "com.mavasbel.template.ports..",
                        "com.mavasbel.template.domain..",
                        "jakarta.validation..",
                        "org.springframework..")
                .check(classes);
    }
}
