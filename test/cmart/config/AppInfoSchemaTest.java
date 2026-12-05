package cmart.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Schema label / version bumped for Wave 3 desktop polish.
 */
public class AppInfoSchemaTest {

    @Test
    public void schemaVersionIsWave3() {
        assertEquals("8", AppInfo.SCHEMA_VERSION);
    }

    @Test
    public void appIdentityIsNonBlank() {
        assertFalse(AppInfo.APP_NAME.trim().isEmpty());
        assertTrue(AppInfo.SCHEMA_LABEL.toLowerCase().contains("pos"));
    }
}
