package cmart.ui.purchase;

import cmart.model.CartItem;
import cmart.model.Product;
import cmart.model.Supplier;
import cmart.service.ProductService;
import cmart.service.PurchaseService;
import cmart.service.SupplierService;
import cmart.ui.NonNegativeNumberFilter;
import cmart.ui.theme.UiTheme;
import cmart.util.ReceiveMath;
import cmart.util.Validation;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PurchasePanel extends JPanel {

    private final PurchaseService purchaseService = new PurchaseService();
    private final SupplierService supplierService = new SupplierService();
    private final ProductService productService = new ProductService();

    private final JComboBox supplierBox = new JComboBox();
    private final JComboBox productBox = new JComboBox();
    private final JTextField qtyField = new JTextField("1", 6);
    private final JTextField unitCostField = new JTextField("0", 8);
    private final DefaultTableModel linesModel = new DefaultTableModel(
            new Object[] {"Product", "Barcode", "Qty", "Unit cost"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable linesTable = new JTable(linesModel);
    private final DefaultTableModel ordersModel = new DefaultTableModel(
            new Object[] {"PO", "Supplier", "Status", "By", "Created"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable ordersTable = new JTable(ordersModel);
    private final DefaultTableModel receiveModel = new DefaultTableModel(
            new Object[] {"Barcode", "Product", "Ordered", "Received", "Left"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable receiveTable = new JTable(receiveModel);
    private List<Supplier> suppliers = new ArrayList<Supplier>();
    private List<Product> products = new ArrayList<Product>();

    public PurchasePanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UiTheme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        putClientProperty(UiTheme.KEEP, Boolean.TRUE);
        JLabel title = new JLabel("Purchase");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiTheme.SIDEBAR);
        add(title, BorderLayout.NORTH);

        JPanel create = new JPanel(new GridLayout(0, 1, 6, 6));
        create.setOpaque(false);
        create.add(new JLabel("Supplier"));
        create.add(supplierBox);
        create.add(new JLabel("Product"));
        create.add(productBox);
        create.add(new JLabel("Qty"));
        create.add(qtyField);
        create.add(new JLabel("Unit cost"));
        create.add(unitCostField);
        JButton addLine = new JButton("Add line");
        addLine.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { addLine(); }
        });
        JButton savePo = new JButton("Create PO");
        savePo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { createPo(); }
        });
        JButton receiveAll = new JButton("Receive remaining (all lines)");
        receiveAll.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { receivePo(); }
        });
        JButton receivePartial = new JButton("Partial receive selected line");
        receivePartial.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { receivePartial(); }
        });
        JButton refresh = new JButton("Refresh open POs");
        refresh.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { reloadOrders(); }
        });
        JButton loadLines = new JButton("Load PO lines");
        loadLines.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadReceiveLines(); }
        });
        create.add(addLine);
        create.add(savePo);
        create.add(receiveAll);
        create.add(receivePartial);
        create.add(loadLines);
        create.add(refresh);

        JPanel center = new JPanel(new GridLayout(1, 3, 8, 8));
        center.setOpaque(false);
        linesTable.setRowHeight(28);
        ordersTable.setRowHeight(28);
        receiveTable.setRowHeight(28);
        center.add(new JScrollPane(linesTable));
        center.add(new JScrollPane(ordersTable));
        center.add(new JScrollPane(receiveTable));
        add(create, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        NonNegativeNumberFilter.install(qtyField);
        NonNegativeNumberFilter.install(unitCostField);
        productBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { syncUnitCost(); }
        });
        loadLookups();
        reloadOrders();
    }

    private void syncUnitCost() {
        Product match = selectedProduct();
        if (match != null) {
            String cost = match.getCostPrice();
            if (cost == null || cost.trim().isEmpty()) {
                cost = match.getPrice();
            }
            unitCostField.setText(cost == null ? "0" : cost);
        }
    }

    private Product selectedProduct() {
        if (productBox.getSelectedItem() == null) {
            return null;
        }
        String name = productBox.getSelectedItem().toString();
        for (Product p : products) {
            if (name.equals(p.getName())) {
                return p;
            }
        }
        return null;
    }

    private void loadLookups() {
        try {
            suppliers = supplierService.listAll();
            Vector names = new Vector();
            for (Supplier s : suppliers) {
                names.add(s.getName());
            }
            supplierBox.setModel(new DefaultComboBoxModel(names));
            products = productService.listAll();
            Vector pnames = new Vector();
            for (Product p : products) {
                pnames.add(p.getName());
            }
            productBox.setModel(new DefaultComboBoxModel(pnames));
            syncUnitCost();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addLine() {
        Product match = selectedProduct();
        if (match == null) {
            return;
        }
        String qty = qtyField.getText() == null ? "" : qtyField.getText().trim();
        if (!Validation.isPositiveNumber(qty)) {
            JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.");
            qtyField.requestFocus();
            return;
        }
        String cost = unitCostField.getText() == null || unitCostField.getText().trim().isEmpty()
                ? "0" : unitCostField.getText().trim();
        linesModel.addRow(new Object[] { match.getName(), match.getBarcode(), qty, cost });
    }

    private void createPo() {
        try {
            if (supplierBox.getSelectedItem() == null) {
                throw new IllegalArgumentException("Select supplier");
            }
            String sName = supplierBox.getSelectedItem().toString();
            String sid = "";
            for (Supplier s : suppliers) {
                if (sName.equals(s.getName())) {
                    sid = s.getId();
                    break;
                }
            }
            List<CartItem> lines = new ArrayList<CartItem>();
            for (int i = 0; i < linesModel.getRowCount(); i++) {
                CartItem line = new CartItem();
                line.setProductName(String.valueOf(linesModel.getValueAt(i, 0)));
                line.setBarcode(String.valueOf(linesModel.getValueAt(i, 1)));
                line.setQty(String.valueOf(linesModel.getValueAt(i, 2)));
                line.setUnitPrice(String.valueOf(linesModel.getValueAt(i, 3)));
                lines.add(line);
            }
            int id = purchaseService.createOrder(sid, sName, lines);
            JOptionPane.showMessageDialog(this, "Purchase order #" + id + " created.");
            linesModel.setRowCount(0);
            reloadOrders();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private int selectedPoId() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return Integer.parseInt(String.valueOf(ordersModel.getValueAt(row, 0)));
    }

    private void receivePo() {
        int poId = selectedPoId();
        if (poId < 0) {
            JOptionPane.showMessageDialog(this, "Select an open PO.");
            return;
        }
        try {
            purchaseService.receive(poId);
            JOptionPane.showMessageDialog(this, "Remaining qty received — stock updated.");
            reloadOrders();
            loadReceiveLinesFor(poId);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void receivePartial() {
        int poId = selectedPoId();
        if (poId < 0) {
            JOptionPane.showMessageDialog(this, "Select an open PO.");
            return;
        }
        int lineRow = receiveTable.getSelectedRow();
        if (lineRow < 0) {
            JOptionPane.showMessageDialog(this, "Load PO lines and select a line.");
            return;
        }
        String barcode = String.valueOf(receiveModel.getValueAt(lineRow, 0));
        String leftText = String.valueOf(receiveModel.getValueAt(lineRow, 4));
        String qtyText = JOptionPane.showInputDialog(this, "Receive qty (left " + leftText + ")", leftText);
        if (qtyText == null || qtyText.trim().isEmpty()) {
            return;
        }
        try {
            double qty = Double.parseDouble(qtyText.trim());
            purchaseService.receivePartial(poId, barcode, qty);
            JOptionPane.showMessageDialog(this, "Partial receive recorded.");
            reloadOrders();
            loadReceiveLinesFor(poId);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadReceiveLines() {
        int poId = selectedPoId();
        if (poId < 0) {
            JOptionPane.showMessageDialog(this, "Select an open PO.");
            return;
        }
        loadReceiveLinesFor(poId);
    }

    private void loadReceiveLinesFor(int poId) {
        try {
            receiveModel.setRowCount(0);
            for (Object[] line : purchaseService.listLines(poId)) {
                double ordered = Double.parseDouble(String.valueOf(line[2]));
                double received = Double.parseDouble(String.valueOf(line[4]));
                receiveModel.addRow(new Object[] {
                    line[0], line[1], line[2], line[4],
                    String.valueOf(ReceiveMath.remaining(ordered, received))
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void reloadOrders() {
        try {
            ordersModel.setRowCount(0);
            for (Object[] row : purchaseService.listOpen()) {
                ordersModel.addRow(new Object[] { row[0], row[2], row[3], row[4], row[5] });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
