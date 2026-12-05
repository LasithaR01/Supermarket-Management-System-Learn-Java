package cmart.ui.report;

import cmart.service.BusinessReportService;
import cmart.service.CustomerService;
import cmart.service.PayablesService;
import cmart.ui.theme.UiTheme;
import cmart.util.CsvExporter;
import cmart.util.Money;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Daily / weekly / monthly / EOD / profit + CSV (complements Jasper ReportsPanel).
 */
public class BusinessOpsPanel extends JPanel {

    private final BusinessReportService reports = new BusinessReportService();
    private final CustomerService customerService = new CustomerService();
    private final PayablesService payablesService = new PayablesService();
    private final JTextField fromField = new JTextField(BusinessReportService.daysAgo(7), 10);
    private final JTextField toField = new JTextField(BusinessReportService.today(), 10);
    private final JTextArea output = new JTextArea(16, 60);

    public BusinessOpsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UiTheme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel title = new JLabel("Business reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiTheme.SIDEBAR);

        JPanel filters = new JPanel();
        filters.setOpaque(false);
        filters.add(new JLabel("From"));
        filters.add(fromField);
        filters.add(new JLabel("To"));
        filters.add(toField);

        JPanel buttons = new JPanel(new GridLayout(3, 3, 8, 8));
        buttons.setOpaque(false);
        buttons.add(btn("Today EOD", new ActionListener() {
            public void actionPerformed(ActionEvent e) { showEod(BusinessReportService.today()); }
        }));
        buttons.add(btn("Range sales", new ActionListener() {
            public void actionPerformed(ActionEvent e) { showRange(); }
        }));
        buttons.add(btn("Profit", new ActionListener() {
            public void actionPerformed(ActionEvent e) { showProfit(); }
        }));
        buttons.add(btn("This week", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fromField.setText(BusinessReportService.daysAgo(7));
                toField.setText(BusinessReportService.today());
                showRange();
            }
        }));
        buttons.add(btn("This month", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fromField.setText(BusinessReportService.daysAgo(30));
                toField.setText(BusinessReportService.today());
                showRange();
            }
        }));
        buttons.add(btn("Export CSV", new ActionListener() {
            public void actionPerformed(ActionEvent e) { exportCsv(); }
        }));
        buttons.add(btn("Outstanding CSV", new ActionListener() {
            public void actionPerformed(ActionEvent e) { exportOutstanding(); }
        }));
        buttons.add(btn("Payables CSV", new ActionListener() {
            public void actionPerformed(ActionEvent e) { exportPayables(); }
        }));

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(title, BorderLayout.NORTH);
        north.add(filters, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        output.setFont(new Font("Consolas", Font.PLAIN, 13));
        output.setEditable(false);
        add(new JScrollPane(output), BorderLayout.CENTER);
    }

    private JButton btn(String text, ActionListener listener) {
        JButton b = new JButton(text);
        b.addActionListener(listener);
        return b;
    }

    private void showEod(String day) {
        try {
            output.setText(reports.endOfDaySummary(day));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void showRange() {
        try {
            String from = fromField.getText().trim();
            String to = toField.getText().trim();
            StringBuilder sb = new StringBuilder();
            sb.append("Sales ").append(from).append(" → ").append(to).append('\n');
            sb.append("Total: ").append(Money.format(reports.totalSales(from, to))).append('\n');
            sb.append("Discounts: ").append(Money.format(reports.totalDiscounts(from, to))).append('\n');
            sb.append("Expenses: ").append(Money.format(reports.expensesBetween(from, to))).append('\n');
            Map<String, Double> byPay = reports.salesByPayMethod(from, to);
            sb.append("By pay method:\n");
            for (Map.Entry<String, Double> e : byPay.entrySet()) {
                sb.append("  ").append(e.getKey()).append(": ").append(Money.format(e.getValue())).append('\n');
            }
            output.setText(sb.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void showProfit() {
        try {
            String from = fromField.getText().trim();
            String to = toField.getText().trim();
            double profit = reports.estimatedProfit(from, to);
            output.setText("Estimated profit " + from + " → " + to + "\n"
                    + Money.format(profit)
                    + "\n(Set product cost prices for accuracy.)");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void exportCsv() {
        try {
            String from = fromField.getText().trim();
            String to = toField.getText().trim();
            List<String[]> rows = reports.salesRowsForCsv(from, to);
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("sales-" + from + "-to-" + to + ".csv"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            CsvExporter.write(chooser.getSelectedFile(),
                    new String[] {"Invoice", "Customer", "Bill", "Status", "Pay", "Discount", "Paid", "Created"},
                    rows);
            JOptionPane.showMessageDialog(this, "CSV saved.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void exportOutstanding() {
        try {
            List<String[]> rows = customerService.outstandingCsvRows();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("customer-outstanding.csv"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            CsvExporter.write(chooser.getSelectedFile(),
                    new String[] {"ID", "Customer", "Phone", "Credit due"}, rows);
            JOptionPane.showMessageDialog(this, "Outstanding CSV saved (" + rows.size() + ").");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void exportPayables() {
        try {
            List<String[]> rows = payablesService.openPayablesRows();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("supplier-payables.csv"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            CsvExporter.write(chooser.getSelectedFile(),
                    new String[] {"PO", "Supplier", "Status", "Estimate", "Created"}, rows);
            StringBuilder sb = new StringBuilder("Open POs (payables estimate)\n");
            for (String[] row : rows) {
                sb.append(" #").append(row[0]).append(" ").append(row[1])
                        .append(" — ").append(row[3]).append('\n');
            }
            output.setText(sb.toString());
            JOptionPane.showMessageDialog(this, "Payables CSV saved (" + rows.size() + ").");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
