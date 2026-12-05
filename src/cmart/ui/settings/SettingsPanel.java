package cmart.ui.settings;

import cmart.config.SettingKeys;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.service.AuthService;
import cmart.service.SettingService;
import cmart.ui.theme.UiTheme;
import cmart.util.ThemeMode;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Settings screen: personal recovery code for every user, plus shop options for managers.
 */
public class SettingsPanel extends JPanel {

    private final SettingService settingService = new SettingService();
    private final AuthService authService = new AuthService();
    private final boolean canEditShop = SessionContext.can(Permission.SETTINGS);

    private final JTextField shopNameField = new JTextField(24);
    private final JTextField taglineField = new JTextField(24);
    private final JTextField receiptFooterField = new JTextField(24);
    private final JTextField currencyField = new JTextField(8);
    private final JTextField taxRateField = new JTextField(8);
    private final JTextField lowStockField = new JTextField(8);
    private final JCheckBox taxEnabledBox = new JCheckBox("Enable tax on bills");
    private final JCheckBox allowNegativeStockBox = new JCheckBox("Allow selling below stock (not recommended)");
    private final JCheckBox darkThemeBox = new JCheckBox("Dark theme");
    private final JCheckBox secondDisplayBox = new JCheckBox("Open customer second display from Sales");

    private final JLabel recoveryStatus = new JLabel(" ");
    private final JPasswordField accountPasswordField = new JPasswordField(18);
    private final JTextField recoveryCodeField = new JTextField(18);
    private final JTextField recoveryConfirmField = new JTextField(18);

    public SettingsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UiTheme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        buildUi();
        loadValues();
        refreshRecoveryStatus();
    }

    private void buildUi() {
        JLabel title = new JLabel("Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiTheme.SIDEBAR);
        add(title, BorderLayout.NORTH);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(buildRecoveryCard());
        stack.add(Box.createVerticalStrut(12));
        stack.add(buildShopCard());

        JScrollPane scroll = new JScrollPane(stack);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UiTheme.PAGE);
        scroll.setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildRecoveryCard() {
        JPanel card = cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;

        JLabel section = new JLabel("Account — my recovery code");
        section.setFont(new Font("Segoe UI", Font.BOLD, 14));
        section.setForeground(UiTheme.SIDEBAR);
        card.add(section, gc);

        gc.gridy = 1;
        JLabel help = new JLabel(
                "<html><body style='width:420px;color:#5C6B73'>"
                        + "Private to your login. Used on the login screen for Forgot password. "
                        + "The code is never shown on this page — view requires your password."
                        + "</body></html>");
        help.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        card.add(help, gc);

        gc.gridy = 2;
        recoveryStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        recoveryStatus.setForeground(UiTheme.PRIMARY);
        card.add(recoveryStatus, gc);

        gc.gridwidth = 1;
        int row = 3;
        row = addRow(card, gc, row, "Login password", accountPasswordField);
        row = addRow(card, gc, row, "New recovery code", recoveryCodeField);
        row = addRow(card, gc, row, "Confirm code", recoveryConfirmField);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        JButton saveCode = new JButton("Save recovery code");
        saveCode.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveCode.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveRecoveryCode();
            }
        });
        JButton viewCode = new JButton("View code…");
        viewCode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        viewCode.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewRecoveryCode();
            }
        });
        JButton clearCode = new JButton("Clear code");
        clearCode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clearCode.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearRecoveryCode();
            }
        });
        actions.add(saveCode);
        actions.add(viewCode);
        actions.add(clearCode);

        gc.gridx = 0;
        gc.gridy = row;
        gc.gridwidth = 2;
        card.add(actions, gc);
        return card;
    }

    private JPanel buildShopCard() {
        JPanel card = cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        int row = 0;
        gc.gridx = 0;
        gc.gridy = row++;
        gc.gridwidth = 2;
        JLabel section = new JLabel("Shop options");
        section.setFont(new Font("Segoe UI", Font.BOLD, 14));
        section.setForeground(UiTheme.SIDEBAR);
        card.add(section, gc);

        if (!canEditShop) {
            gc.gridy = row++;
            JLabel locked = new JLabel("View only — Store Owner / Super Admin can change shop options.");
            locked.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            locked.setForeground(UiTheme.MUTED);
            card.add(locked, gc);
        }

        gc.gridwidth = 1;
        row = addRow(card, gc, row, "Shop name", shopNameField);
        row = addRow(card, gc, row, "Tagline", taglineField);
        row = addRow(card, gc, row, "Receipt footer", receiptFooterField);
        row = addRow(card, gc, row, "Currency symbol", currencyField);
        row = addRow(card, gc, row, "Tax rate %", taxRateField);
        row = addRow(card, gc, row, "Low-stock alert at qty ≤", lowStockField);

        gc.gridx = 0;
        gc.gridy = row++;
        gc.gridwidth = 2;
        card.add(taxEnabledBox, gc);
        gc.gridy = row++;
        card.add(allowNegativeStockBox, gc);
        gc.gridy = row++;
        card.add(darkThemeBox, gc);
        gc.gridy = row++;
        card.add(secondDisplayBox, gc);

        JButton save = new JButton("Save shop settings");
        save.setFont(new Font("Segoe UI", Font.BOLD, 14));
        save.setEnabled(canEditShop);
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveValues();
            }
        });
        gc.gridy = row;
        card.add(save, gc);

        setShopFieldsEnabled(canEditShop);
        return card;
    }

    private JPanel cardPanel() {
        JPanel card = new JPanel();
        card.setOpaque(true);
        card.setBackground(Color.WHITE);
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UiTheme.LINE, 1, true),
                new EmptyBorder(16, 16, 16, 16)));
        return card;
    }

    private void setShopFieldsEnabled(boolean enabled) {
        shopNameField.setEditable(enabled);
        taglineField.setEditable(enabled);
        receiptFooterField.setEditable(enabled);
        currencyField.setEditable(enabled);
        taxRateField.setEditable(enabled);
        lowStockField.setEditable(enabled);
        taxEnabledBox.setEnabled(enabled);
        allowNegativeStockBox.setEnabled(enabled);
        darkThemeBox.setEnabled(enabled);
        secondDisplayBox.setEnabled(enabled);
    }

    private int addRow(JPanel form, GridBagConstraints gc, int row, String caption, java.awt.Component field) {
        gc.gridwidth = 1;
        gc.gridx = 0;
        gc.gridy = row;
        JLabel label = new JLabel(caption);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(label, gc);
        gc.gridx = 1;
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(field, gc);
        return row + 1;
    }

    private void refreshRecoveryStatus() {
        try {
            if (authService.hasOwnRecoveryCode()) {
                recoveryStatus.setText("Status: configured (hidden). Use View code… with your password.");
            } else {
                recoveryStatus.setText("Status: not set — save a code so Forgot password works for you.");
            }
        } catch (SQLException e) {
            recoveryStatus.setText("Status: could not load (" + e.getMessage() + ")");
        }
    }

    private void saveRecoveryCode() {
        char[] password = accountPasswordField.getPassword();
        char[] code = recoveryCodeField.getText().toCharArray();
        char[] confirm = recoveryConfirmField.getText().toCharArray();
        try {
            if (!Arrays.equals(code, confirm)) {
                JOptionPane.showMessageDialog(this, "Recovery code and confirmation do not match.");
                return;
            }
            authService.setOwnRecoveryCode(password, code);
            wipeRecoveryInputs();
            refreshRecoveryStatus();
            JOptionPane.showMessageDialog(this,
                    "Recovery code saved.\nKeep a private copy offline — it is not shown on this page.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not save code: " + e.getMessage());
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(code, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    private void viewRecoveryCode() {
        char[] password = promptPassword("Enter your login password to view your recovery code.");
        if (password == null) {
            return;
        }
        try {
            String code = authService.viewOwnRecoveryCode(password);
            JPasswordField reveal = new JPasswordField(code == null ? "" : code);
            reveal.setEchoChar((char) 0);
            reveal.setEditable(false);
            JOptionPane.showMessageDialog(this, reveal, "Your recovery code", JOptionPane.INFORMATION_MESSAGE);
            reveal.setText("");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load code: " + e.getMessage());
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void clearRecoveryCode() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove your recovery code? Forgot password will not work until you set a new one.",
                "Clear recovery code",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        char[] password = promptPassword("Enter your login password to clear your recovery code.");
        if (password == null) {
            return;
        }
        try {
            authService.clearOwnRecoveryCode(password);
            wipeRecoveryInputs();
            refreshRecoveryStatus();
            JOptionPane.showMessageDialog(this, "Recovery code cleared.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not clear code: " + e.getMessage());
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private char[] promptPassword(String message) {
        JPasswordField field = new JPasswordField(18);
        int result = JOptionPane.showConfirmDialog(this, new Object[] {message, field},
                "Confirm password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            field.setText("");
            return null;
        }
        char[] password = field.getPassword();
        field.setText("");
        return password;
    }

    private void wipeRecoveryInputs() {
        accountPasswordField.setText("");
        recoveryCodeField.setText("");
        recoveryConfirmField.setText("");
    }

    private void loadValues() {
        try {
            Map<String, String> all = settingService.loadAll();
            shopNameField.setText(all.get(SettingKeys.SHOP_NAME));
            taglineField.setText(all.get(SettingKeys.SHOP_TAGLINE));
            receiptFooterField.setText(all.get(SettingKeys.RECEIPT_FOOTER));
            currencyField.setText(all.get(SettingKeys.CURRENCY_SYMBOL));
            taxRateField.setText(all.get(SettingKeys.TAX_RATE_PERCENT));
            lowStockField.setText(all.get(SettingKeys.STOCK_LOW_THRESHOLD));
            taxEnabledBox.setSelected(Boolean.parseBoolean(all.get(SettingKeys.TAX_ENABLED)));
            allowNegativeStockBox.setSelected(Boolean.parseBoolean(all.get(SettingKeys.ALLOW_NEGATIVE_STOCK)));
            darkThemeBox.setSelected(ThemeMode.isDark(all.get(SettingKeys.UI_THEME)));
            secondDisplayBox.setSelected(Boolean.parseBoolean(all.get(SettingKeys.UI_SECOND_DISPLAY)));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load settings: " + e.getMessage());
        }
    }

    private void saveValues() {
        if (!canEditShop) {
            JOptionPane.showMessageDialog(this, "You do not have permission to change shop settings.");
            return;
        }
        Map<String, String> values = new LinkedHashMap<String, String>();
        values.put(SettingKeys.SHOP_NAME, shopNameField.getText());
        values.put(SettingKeys.SHOP_TAGLINE, taglineField.getText());
        values.put(SettingKeys.RECEIPT_FOOTER, receiptFooterField.getText());
        values.put(SettingKeys.CURRENCY_SYMBOL, currencyField.getText());
        values.put(SettingKeys.TAX_RATE_PERCENT, taxRateField.getText());
        values.put(SettingKeys.STOCK_LOW_THRESHOLD, lowStockField.getText());
        values.put(SettingKeys.TAX_ENABLED, String.valueOf(taxEnabledBox.isSelected()));
        values.put(SettingKeys.ALLOW_NEGATIVE_STOCK, String.valueOf(allowNegativeStockBox.isSelected()));
        values.put(SettingKeys.UI_THEME, darkThemeBox.isSelected() ? ThemeMode.DARK : ThemeMode.LIGHT);
        values.put(SettingKeys.UI_SECOND_DISPLAY, String.valueOf(secondDisplayBox.isSelected()));
        try {
            settingService.save(values);
            UiTheme.applyThemeMode(darkThemeBox.isSelected());
            JOptionPane.showMessageDialog(this, "Shop settings saved. Re-open screens to refresh theme/name.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }
}
