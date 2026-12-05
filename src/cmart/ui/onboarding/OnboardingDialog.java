package cmart.ui.onboarding;

import cmart.config.SettingKeys;
import cmart.service.SettingService;
import cmart.ui.theme.UiTheme;
import cmart.util.ThemeMode;
import cmart.util.Validation;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * First-run shop setup when shop name is blank / onboarding not done.
 */
public class OnboardingDialog extends JDialog {

    private final SettingService settingService = new SettingService();
    private final JTextField shopName = new JTextField(20);
    private final JTextField currency = new JTextField("Rs", 8);
    private final JTextField taxRate = new JTextField("0", 8);
    private final JCheckBox taxEnabled = new JCheckBox("Enable tax", false);
    private boolean completed;

    public OnboardingDialog(Frame owner) {
        super(owner, "Welcome — set up your shop", true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.setBackground(UiTheme.PAGE);

        JLabel title = new JLabel("First-run setup");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(UiTheme.SIDEBAR);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setOpaque(false);
        form.add(new JLabel("Shop name"));
        form.add(shopName);
        form.add(new JLabel("Currency symbol"));
        form.add(currency);
        form.add(new JLabel("Tax rate %"));
        form.add(taxRate);
        form.add(new JLabel(""));
        form.add(taxEnabled);
        root.add(form, BorderLayout.CENTER);

        JButton save = new JButton("Save & continue");
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                save();
            }
        });
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(save);
        JLabel hint = new JLabel("Tip: set your recovery code later in Settings.");
        hint.setForeground(UiTheme.MUTED);
        south.add(hint);
        root.add(south, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
        try {
            shopName.setText(settingService.get(SettingKeys.SHOP_NAME));
            currency.setText(settingService.get(SettingKeys.CURRENCY_SYMBOL));
            taxRate.setText(settingService.get(SettingKeys.TAX_RATE_PERCENT));
            taxEnabled.setSelected(settingService.getBoolean(SettingKeys.TAX_ENABLED));
        } catch (SQLException ignored) {
        }
    }

    private void save() {
        if (Validation.isBlank(shopName.getText())) {
            JOptionPane.showMessageDialog(this, "Shop name is required.");
            return;
        }
        try {
            Map values = new LinkedHashMap();
            values.put(SettingKeys.SHOP_NAME, shopName.getText().trim());
            values.put(SettingKeys.CURRENCY_SYMBOL,
                    Validation.isBlank(currency.getText()) ? "Rs" : currency.getText().trim());
            values.put(SettingKeys.TAX_RATE_PERCENT,
                    Validation.isBlank(taxRate.getText()) ? "0" : taxRate.getText().trim());
            values.put(SettingKeys.TAX_ENABLED, taxEnabled.isSelected() ? "true" : "false");
            values.put(SettingKeys.ONBOARDING_DONE, "true");
            values.put(SettingKeys.UI_THEME, ThemeMode.LIGHT);
            settingService.save(values);
            completed = true;
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public boolean isCompleted() {
        return completed;
    }

    public static boolean needsOnboarding(SettingService settings) throws SQLException {
        if (settings.getBoolean(SettingKeys.ONBOARDING_DONE)) {
            return false;
        }
        String name = settings.get(SettingKeys.SHOP_NAME);
        return Validation.isBlank(name) || "CMart".equalsIgnoreCase(name.trim());
    }
}
