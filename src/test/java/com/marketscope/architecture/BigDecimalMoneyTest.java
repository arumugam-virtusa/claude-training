package com.marketscope.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

/**
 * NFR-01: price, quantity, and P&L values are computed in BigDecimal — never float/double.
 * This test enforces the rule at the field level across the modules where money/quantity/P&L
 * data lives. (Local variables inside method bodies are not visible to ArchUnit's field-level
 * rules; the bigdecimal-money-check.sh pre-commit hook provides the complementary diff-level
 * check for those, per .claude/hooks/bigdecimal-money-check.sh.)
 */
class BigDecimalMoneyTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.marketscope");
    }

    @Test
    void noFloatOrDoubleFieldsInDomainPackage() {
        ArchRule rule = noFields()
                .that().areDeclaredInClassesThat().resideInAPackage("com.marketscope.domain..")
                .should().haveRawType(float.class)
                .orShould().haveRawType(double.class)
                .orShould().haveRawType(Float.class)
                .orShould().haveRawType(Double.class);

        rule.check(importedClasses);
    }

    @Test
    void noFloatOrDoubleFieldsInOrderOrPortfolioEntities() {
        ArchRule rule = noFields()
                .that().areDeclaredInClassesThat().resideInAnyPackage(
                        "com.marketscope.order", "com.marketscope.portfolio..", "com.marketscope.catalog")
                .should().haveRawType(float.class)
                .orShould().haveRawType(double.class)
                .orShould().haveRawType(Float.class)
                .orShould().haveRawType(Double.class);

        rule.check(importedClasses);
    }
}
