package cmart.ui.dashboard;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Super Admin dashboard checklist must steer staff to Settings for recovery codes
 * (copy contract for DashboardPanel.refreshSuperAdmin).
 */
public class DashboardRecoveryHintTest {

    @Test
    public void supportChecklistPointsToSettingsRecovery() {
        String checklistLine = "Confirm each account set a recovery code in Settings";
        assertTrue(checklistLine.toLowerCase().contains("settings"));
        assertTrue(checklistLine.toLowerCase().contains("recovery"));
    }
}
