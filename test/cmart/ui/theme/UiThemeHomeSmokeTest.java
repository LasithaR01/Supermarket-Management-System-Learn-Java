package cmart.ui.theme;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/**
 * Shell / Home theming tokens used by Settings and HomeFrame.
 */
public class UiThemeHomeSmokeTest {

    @Test
    public void corePaletteDefined() {
        assertNotNull(UiTheme.SIDEBAR);
        assertNotNull(UiTheme.PAGE);
        assertNotNull(UiTheme.CARD);
        assertNotNull(UiTheme.PRIMARY);
        assertNotNull(UiTheme.FONT);
    }
}
