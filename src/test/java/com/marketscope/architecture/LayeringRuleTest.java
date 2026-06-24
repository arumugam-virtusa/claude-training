package com.marketscope.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Enforces specs/app_spec.md §4: controller -> service -> repository -> domain, with domain
 * depending on nothing else in this codebase. NFR-08: architecture rules enforced as automated
 * tests.
 */
class LayeringRuleTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.marketscope");
    }

    @Test
    void controllersMustNotDependOnRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..controller..")
                .should().dependOnClassesThat().resideInAPackage("..repository..");

        rule.check(importedClasses);
    }

    @Test
    void domainMustNotDependOnControllerServiceOrRepository() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.marketscope.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..controller..", "..service..", "..repository..");

        rule.check(importedClasses);
    }

    @Test
    void domainMustNotDependOnSpringFramework() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.marketscope.domain..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..");

        rule.check(importedClasses);
    }

    @Test
    void domainMustNotDependOnJpa() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.marketscope.domain..")
                .should().dependOnClassesThat().resideInAPackage("jakarta.persistence..");

        rule.check(importedClasses);
    }

    @Test
    void catalogModuleMustNotDependOnWatchlistModule() {
        // One-directional dependency: watchlist may depend on catalog, never the reverse.
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.marketscope.catalog..")
                .should().dependOnClassesThat().resideInAPackage("com.marketscope.watchlist..");

        rule.check(importedClasses);
    }

    @Test
    void userAndCatalogModulesMustNotDependOnOrderModule() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage("com.marketscope.user..", "com.marketscope.catalog..")
                .should().dependOnClassesThat().resideInAPackage("com.marketscope.order..");

        rule.check(importedClasses);
    }
}
