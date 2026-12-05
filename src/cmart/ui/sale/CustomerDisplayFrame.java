package cmart.ui.sale;

import cmart.ui.theme.UiTheme;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Simple customer-facing second display for till total / last line.
 */
public class CustomerDisplayFrame extends JFrame {

    private final JLabel totalLabel = new JLabel("0.00", SwingConstants.CENTER);
    private final JLabel lineLabel = new JLabel(" ", SwingConstants.CENTER);

    public CustomerDisplayFrame() {
        setTitle("Customer display");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 240);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiTheme.PAGE);
        setLayout(new BorderLayout(8, 8));
        ((javax.swing.JComponent) getContentPane()).setBorder(
                BorderFactory.createEmptyBorder(24, 24, 24, 24));
        lineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lineLabel.setForeground(UiTheme.MUTED);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        totalLabel.setForeground(UiTheme.PRIMARY);
        add(lineLabel, BorderLayout.NORTH);
        add(totalLabel, BorderLayout.CENTER);
    }

    public void updateDisplay(String lastLine, String total) {
        lineLabel.setText(lastLine == null ? " " : lastLine);
        totalLabel.setText(total == null ? "0.00" : total);
    }
}
