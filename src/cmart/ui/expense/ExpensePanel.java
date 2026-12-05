package cmart.ui.expense;

import cmart.model.Expense;
import cmart.service.BusinessReportService;
import cmart.service.ExpenseService;
import cmart.ui.theme.UiTheme;
import cmart.util.CsvExporter;
import cmart.util.Money;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class ExpensePanel extends JPanel {

    private final ExpenseService service = new ExpenseService();
    private final JTextField dateField = new JTextField(BusinessReportService.today(), 10);
    private final JComboBox categoryBox = new JComboBox(new Object[] {
        "Rent", "Utilities", "Wages", "Transport", "Supplies", "Other"
    });
    private final JTextField amountField = new JTextField(10);
    private final JTextField noteField = new JTextField(18);
    private final JLabel totalLabel = new JLabel("Total: 0.00");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"ID", "Date", "Category", "Amount", "Note", "By"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    public ExpensePanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UiTheme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel title = new JLabel("Expenses");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiTheme.SIDEBAR);
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(true);
        form.setBackground(java.awt.Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.LINE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        row = addRow(form, gc, row, "Date (YYYY-MM-DD)", dateField);
        row = addRow(form, gc, row, "Category", categoryBox);
        row = addRow(form, gc, row, "Amount", amountField);
        row = addRow(form, gc, row, "Note", noteField);
        JButton add = new JButton("Add expense");
        add.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addExpense();
            }
        });
        JButton csv = new JButton("Export CSV");
        csv.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportCsv();
            }
        });
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                reload();
            }
        });
        gc.gridx = 0;
        gc.gridy = row;
        gc.gridwidth = 2;
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(add);
        buttons.add(csv);
        buttons.add(refresh);
        form.add(buttons, gc);
        gc.gridy = row + 1;
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(totalLabel, gc);
        add(form, BorderLayout.WEST);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        reload();
    }

    private int addRow(JPanel form, GridBagConstraints gc, int row, String caption, java.awt.Component field) {
        gc.gridwidth = 1;
        gc.gridx = 0;
        gc.gridy = row;
        form.add(new JLabel(caption), gc);
        gc.gridx = 1;
        form.add(field, gc);
        return row + 1;
    }

    private void addExpense() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            service.add(dateField.getText(), String.valueOf(categoryBox.getSelectedItem()), amount, noteField.getText());
            amountField.setText("");
            noteField.setText("");
            reload();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void reload() {
        model.setRowCount(0);
        try {
            List<Expense> list = service.listAll();
            if (list.isEmpty()) {
                model.addRow(new Object[] {"", "(no expenses yet)", "", "", "", ""});
                totalLabel.setText("Total: 0.00");
                return;
            }
            for (Expense e : list) {
                model.addRow(new Object[] {
                    Integer.valueOf(e.getId()), e.getExpenseDate(), e.getCategory(),
                    e.getAmount(), e.getNote(), e.getCreatedBy()
                });
            }
            totalLabel.setText("Total: " + Money.format(service.sumAmounts(list)));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void exportCsv() {
        try {
            List<Expense> list = service.listAll();
            List<String[]> rows = new ArrayList<String[]>();
            for (Expense e : list) {
                rows.add(new String[] {
                    String.valueOf(e.getId()), e.getExpenseDate(), e.getCategory(),
                    e.getAmount(), e.getNote(), e.getCreatedBy()
                });
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("expenses.csv"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            CsvExporter.write(chooser.getSelectedFile(),
                    new String[] {"ID", "Date", "Category", "Amount", "Note", "By"}, rows);
            JOptionPane.showMessageDialog(this, "CSV saved.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
