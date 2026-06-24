package com.marketscope.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * NFR-02 / AC-07: executed orders are append-only. Only Order.java itself (the entity) and
 * OrderLifecyclePolicy may construct an Order status transition; no other class may call
 * Order.transitionTo(...) directly. (Order.transitionTo itself is intentionally not
 * "calling" anything — this rule targets external callers.)
 *
 * This complements (does not replace) the runtime unit test in OrderServiceTest asserting
 * InvalidOrderStateException is actually thrown for illegal transitions.
 */
class ExecutedOrderImmutabilityTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.marketscope");
    }

    @Test
    void onlyOrderServiceMayCallOrderTransitionTo() {
        ArchRule rule = noClasses()
                .that().resideOutsideOfPackage("com.marketscope.order..")
                .should().callMethod(com.marketscope.order.Order.class, "transitionTo",
                        com.marketscope.domain.order.OrderStatus.class, java.math.BigDecimal.class);

        rule.check(importedClasses);
    }

    @Test
    void controllerAndRepositoryLayersMustNotCallOrderTransitionDirectly() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage("com.marketscope.order.controller..", "com.marketscope.order.repository..")
                .should().callMethod(com.marketscope.order.Order.class, "transitionTo",
                        com.marketscope.domain.order.OrderStatus.class, java.math.BigDecimal.class);

        rule.check(importedClasses);
    }
}
