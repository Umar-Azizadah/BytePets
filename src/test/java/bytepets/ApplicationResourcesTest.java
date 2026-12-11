package bytepets;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApplicationResourcesTest {
    @Test
    void stylesheetIsAvailableOnTheRuntimeClasspath() {
        // start() needs this resource; a misplaced file otherwise breaks window creation.
        assertNotNull(BytePetsApp.class.getResource("/bytepets/app.css"),
                "The JavaFX stylesheet must be packaged under bytepets/app.css");
    }
}
