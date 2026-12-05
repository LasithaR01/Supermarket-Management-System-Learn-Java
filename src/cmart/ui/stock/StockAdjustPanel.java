package cmart.ui.stock;

import cmart.model.StockAdjustment;
import cmart.service.StockAdjustService;
import cmart.ui.theme.UiTheme;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class StockAdjustPanel extends JPanel {

    private final StockAdjustService service = new StockAdjustService();
    private final JTextField barcodeField = new JTextField(14);
    private final JTextField qtyField = new JTextField(8);
    private final JTextField noteField = new JTextField(20);
    private final JComboBox reasonBox = new JComboBox(new Object[] {
        StockAdjustService.DAMAGE,
        StockAdjustService.EXPIRE,
        StockAdjustService.RECOUNT_IN,
        StockAdjustService.RECOUNT_OUT
    });
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"ID", "Barcode", "Product", "Delta", "Reason", "By", "When"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    public StockAdjustPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UiTheme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel title = new JLabel("Stock adjustment");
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
        row = addRow(form, gc, row, "Barcode", barcodeField);
        row = addRow(form, gc, row, "Qty", qtyField);
        row = addRow(form, gc, row, "Reason", reasonBox);
        row = addRow(form, gc, row, "Note", noteField);
        JButton apply = new JButton("Apply adjustment");
        apply.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                applyAdjust();
            }
        });
        gc.gridx = 0;
        gc.gridy = row;
        gc.gridwidth = 2;
        form.add(apply, gc);
        add(form, BorderLayout.WEST);

        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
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

    private void applyAdjust() {
        try {
            double qty = Double.parseDouble(qtyField.getText().trim());
            service.adjust(barcodeField.getText(), qty, String.valueOf(reasonBox.getSelectedItem()), noteField.getText());
            JOptionPane.showMessageDialog(this, "Stock updated.");
            qtyField.setText("");
            noteField.setText("");
            refresh();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void refresh() {
        model.setRowCount(0);
        try {
            List<StockAdjustment> rows = service.recent(50);
            for (StockAdjustment row : rows) {
                model.addRow(new Object[] {
                    Integer.valueOf(row.getId()), row.getBarcode(), row.getProductName(),
                    row.getQtyDelta(), row.getReason(), row.getCreatedBy(), row.getCreatedAt()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
