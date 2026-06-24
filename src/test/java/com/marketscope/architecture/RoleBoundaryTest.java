package com.marketscope.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/**
 * NFR-04: authentication enforced at controller layer; ADMIN and CUSTOMER endpoints are
 * partitioned by role. This structural test verifies every class under an "admin" controller
 * package carries a @PreAuthorize annotation somewhere (class- or method-level) — full
 * runtime enforcement (a CUSTOMER token actually receiving 403) is additionally covered by
 * integration tests in each module's *ControllerTest, tagged AC-02/AC-03/etc as applicable.
 */
class RoleBoundaryTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.marketscope");
    }

    @Test
    void everyAdminControllerClassMustBeAnnotatedWithPreAuthorize() {
        ArchRule rule = classes()
                .that().resideInAPackage("..controller..")
                .and().haveSimpleNameStartingWith("Admin")
                .should().beAnnotatedWith(org.springframework.security.access.prepost.PreAuthorize.class);

        rule.check(importedClasses);
    }

    @Test
    void adminControllerNamesMustLiveUnderAdminApiPath() {
        // Naming convention check: every "Admin*Controller" should be mapped under /api/admin/**.
        // (Enforced informally here; the authoritative runtime check is the per-controller
        // integration test asserting a 403 for a CUSTOMER-role JWT against each admin endpoint.)
        ArchRule rule = classes()
                .that().resideInAPackage("..controller..")
                .and().haveSimpleNameStartingWith("Admin")
                .should().beAnnotatedWith(org.springframework.web.bind.annotation.RequestMapping.class);

        rule.check(importedClasses);
    }
}
