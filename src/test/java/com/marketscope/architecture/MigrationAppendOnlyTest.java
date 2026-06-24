package com.marketscope.architecture;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * NFR-05: database migrations are append-only. Scans every committed migration file under
 * src/main/resources/db/migration for destructive SQL (DROP TABLE, DROP COLUMN, TRUNCATE, or a
 * DELETE statement) and fails if any is found. This is a plain JUnit test (not ArchUnit, since
 * the rule concerns file contents, not bytecode), but lives alongside the other structural
 * tests under tests/architecture per specs/app_spec.md §4.
 */
class MigrationAppendOnlyTest {

    private static final Path MIGRATION_DIR = Paths.get("src/main/resources/db/migration");

    private static final List<Pattern> DESTRUCTIVE_PATTERNS = List.of(
            Pattern.compile("(?i)\\bDROP\\s+TABLE\\b"),
            Pattern.compile("(?i)\\bDROP\\s+COLUMN\\b"),
            Pattern.compile("(?i)\\bTRUNCATE\\b"),
            Pattern.compile("(?i)\\bDELETE\\s+FROM\\b")
    );

    static Stream<Path> migrationFiles() throws IOException {
        if (!Files.exists(MIGRATION_DIR)) {
            return Stream.empty();
        }
        return Files.list(MIGRATION_DIR).filter(p -> p.toString().endsWith(".sql"));
    }

    @Test
    void migrationDirectoryExists() {
        assertTrue(Files.exists(MIGRATION_DIR), "Expected migration directory at " + MIGRATION_DIR);
    }

    @ParameterizedTest
    @MethodSource("migrationFiles")
    void migrationFileContainsNoDestructiveStatements(Path migrationFile) throws IOException {
        String content = Files.readString(migrationFile);
        for (Pattern pattern : DESTRUCTIVE_PATTERNS) {
            assertFalse(pattern.matcher(content).find(),
                    "Destructive statement matching " + pattern.pattern() + " found in " + migrationFile.getFileName()
                            + " — migrations must be append-only (NFR-05).");
        }
    }
}
