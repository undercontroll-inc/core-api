package com.undercontroll.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArchitectureTest {

    private static final String BASE = "com.undercontroll.";
    private static final JavaClasses PRODUCTION = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.undercontroll");

    @Test
    void generatedAndHandwrittenProductionTypesAreTopLevel() {
        for (JavaClass type : PRODUCTION) {
            assertTrue(type.isTopLevelClass() || type.isAnonymousClass() || type.reflect().isSynthetic(),
                    type::getName);
        }
    }

    @Test
    void dependencyRule() {
        classes().that().resideInAPackage(BASE + "domain..").should()
                .onlyDependOnClassesThat().resideInAnyPackage("java..", BASE + "domain..").check(PRODUCTION);
        noClasses().that().resideInAPackage(BASE + "application..").should().dependOnClassesThat()
                .resideInAnyPackage(BASE + "infrastructure..", BASE + "presentation..", "jakarta.persistence..",
                        "com.fasterxml.jackson..", "org.springframework.http..", "org.springframework.web..")
                .check(PRODUCTION);
        noClasses().that().resideInAPackage(BASE + "presentation..").should().dependOnClassesThat()
                .resideInAnyPackage(BASE + "domain.repository..", BASE + "domain.model..", BASE + "domain.service..",
                        BASE + "domain.support..", BASE + "application.usecase..", BASE + "infrastructure..").check(PRODUCTION);
    }

    @Test
    void persistenceAndWebTypes() {
        classes().that().areAnnotatedWith(Entity.class).should()
                .resideInAPackage(BASE + "infrastructure.persistence.entity").check(PRODUCTION);
        classes().that().areAnnotatedWith(RestController.class).should()
                .haveSimpleNameEndingWith("Controller").check(PRODUCTION);
    }

    @Test
    void transactionsBelongToApplication() {
        classes().that().areAnnotatedWith(org.springframework.transaction.annotation.Transactional.class)
                .should().resideInAPackage(BASE + "application..").check(PRODUCTION);
        com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods().that()
                .areAnnotatedWith(org.springframework.transaction.annotation.Transactional.class)
                .should().beDeclaredInClassesThat().resideInAPackage(BASE + "application..").check(PRODUCTION);
    }

    @Test
    void portsAndImplementationsDeclareTheirRole() {
        for (JavaClass type : PRODUCTION) {
            String pkg = type.getPackageName();
            if (pkg.startsWith(BASE + "application.port.in.") && type.isInterface()
                    && !type.getName().equals(BASE + "application.port.in.chat.ChatStreamSink")) {
                assertTrue(type.getSimpleName().endsWith("UseCase"), type::getName);
            }
            if (type.isInterface()) {
                continue;
            }
            for (JavaClass port : type.getRawInterfaces()) {
                if (port.getPackageName().startsWith(BASE + "application.port.in.")
                        && port.getSimpleName().endsWith("UseCase")) {
                    assertTrue(type.getSimpleName().equals(port.getSimpleName().replaceFirst("UseCase$", "Service")), type::getName);
                }
                if (pkg.startsWith(BASE + "infrastructure.") && (port.getPackageName().equals(BASE + "domain.repository")
                        || port.getPackageName().equals(BASE + "application.port.out"))) {
                    assertTrue(type.getSimpleName().endsWith("Adapter"), type::getName);
                }
            }
        }
    }
}
