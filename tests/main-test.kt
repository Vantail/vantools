import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Smoke tests for the application entry point helpers.
 */
internal class MainTest {
    /**
     * Verifies that the application greeting matches the expected value.
     */
    @Test
    fun createsExpectedGreeting() {
        assertEquals("vantools", createGreeting())
    }
}
