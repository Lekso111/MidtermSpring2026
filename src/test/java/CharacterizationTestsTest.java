import org.junit.jupiter.api.Test;

/**
 * JUnit entry point that executes the existing characterization checks through
 * the build tool. The original {@link CharacterizationTests} suite is preserved
 * unchanged; this wrapper lets Maven (Surefire) run all of those checks via
 * {@code mvn test} without any manual classpath setup.
 */
public class CharacterizationTestsTest {

    @Test
    void allCharacterizationChecksPass() {
        // runAll() throws RuntimeException if any characterization check fails,
        // which JUnit reports as a failed test.
        CharacterizationTests.runAll();
    }
}
