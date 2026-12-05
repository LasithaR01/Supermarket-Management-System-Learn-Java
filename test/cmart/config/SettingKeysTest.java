package cmart.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Settings keys stay stable for SettingDao / SettingsPanel persistence.
 */
public class SettingKeysTest {

    @Test
    public void shopKeysAreNamespaced() {
        assertTrue(SettingKeys.SHOP_NAME.startsWith("shop."));
        assertTrue(SettingKeys.RECEIPT_FOOTER.startsWith("receipt."));
    }

    @Test
    public void legacyRecoveryPinKeysRemainForOldRows() {
        assertEquals("security.recovery.pin.hash", SettingKeys.RECOVERY_PIN_HASH);
        assertEquals("security.recovery.pin.salt", SettingKeys.RECOVERY_PIN_SALT);
    }

    @Test
    public void schemaSettingKeysPresent() {
        assertEquals("schema.version", SettingKeys.SCHEMA_VERSION);
        assertEquals("schema.migrate.last", SettingKeys.SCHEMA_LAST_MIGRATE);
    }

    @Test
    public void wave3UiSettingKeysPresent() {
        assertEquals("ui.theme", SettingKeys.UI_THEME);
        assertEquals("ui.second.display", SettingKeys.UI_SECOND_DISPLAY);
        assertEquals("onboarding.done", SettingKeys.ONBOARDING_DONE);
    }
}
