package com.marketscope.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * AC-03: stock symbols are never hard-deleted. No class outside StockRepository's own
 * inherited JpaRepository surface may call delete()/deleteById()/deleteAll() against a Stock —
 * StockService.softDelete() exclusively uses Stock.markDeleted() + save().
 */
class SoftDeleteOnlyTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.marketscope");
    }

    @Test
    void noClassMayCallHardDeleteOnStockRepository() {
        ArchRule rule = noClasses()
                .should().callMethod(com.marketscope.catalog.repository.StockRepository.class, "delete",
                        Object.class)
                .orShould().callMethod(com.marketscope.catalog.repository.StockRepository.class, "deleteById",
                        Object.class)
                .orShould().callMethod(com.marketscope.catalog.repository.StockRepository.class, "deleteAll");

        rule.check(importedClasses);
    }
}
