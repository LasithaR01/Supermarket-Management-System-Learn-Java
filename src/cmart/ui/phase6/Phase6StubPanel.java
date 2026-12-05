package cmart.ui.phase6;

import cmart.ui.theme.UiTheme;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * Honest placeholder hub for Phase 6 features (not real apps/APIs).
 */
public class Phase6StubPanel extends JPanel {

    private final JTextArea detail = new JTextArea(10, 40);

    public Phase6StubPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UiTheme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        putClientProperty(UiTheme.KEEP, Boolean.TRUE);

        JLabel title = new JLabel("Smart extras (Phase 6)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UiTheme.SIDEBAR);
        add(title, BorderLayout.NORTH);

        JPanel tiles = new JPanel(new GridLayout(0, 2, 10, 10));
        tiles.setOpaque(false);
        tiles.add(tile("Owner mobile app",
                "Native phone app for owners to see sales/stock remotely.",
                "Needs a separate mobile codebase + authenticated API — not this Swing POS."));
        tiles.add(tile("WhatsApp / SMS bill",
                "Send receipt links or payment reminders by message.",
                "Needs Twilio/WhatsApp Business credentials and message templates."));
        tiles.add(tile("Multi-store",
                "Run several shops from one owner account.",
                "Needs store_id on every table + switching UI — schema redesign."));
        tiles.add(tile("Cloud sync",
                "Backup and multi-device sync over the internet.",
                "Needs a cloud backend and conflict rules — not local MySQL alone."));
        tiles.add(tile("Loyalty points",
                "Points per purchase and redeem at till.",
                "Needs customer ledger rules and till redeem UX."));
        tiles.add(tile("Bought-together",
                "Suggest products often sold with the cart.",
                "Needs historical basket analytics."));
        tiles.add(tile("Demand forecast",
                "Suggest reorder quantities from past sales.",
                "Needs time-series sales history and a forecast model."));
        tiles.add(tile("Web admin",
                "Browser dashboard for owners/support.",
                "Needs a web stack separate from this desktop app."));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(tiles, BorderLayout.NORTH);

        detail.setEditable(false);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        detail.setText("Select a tile. These screens are roadmap placeholders only — desktop Waves 1–3 remain the real product.");
        center.add(new JScrollPane(detail), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JLabel footer = new JLabel("PLACEHOLDER — no APIs, no fake sync, no mobile build");
        footer.setFont(new Font("Segoe UI", Font.BOLD, 12));
        footer.setForeground(UiTheme.DANGER);
        footer.setHorizontalAlignment(SwingConstants.LEFT);
        add(footer, BorderLayout.SOUTH);
    }

    private JButton tile(final String name, final String summary, final String why) {
        JButton b = new JButton("<html><b>" + name + "</b><br><span style='font-weight:normal'>Stub</span></html>");
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                detail.setText(name + "\n\n" + summary + "\n\nWhy stub only:\n" + why
                        + "\n\nStatus: not implemented. Do not treat this tile as a working feature.");
            }
        });
        return b;
    }
}
