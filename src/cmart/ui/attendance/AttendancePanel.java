package cmart.ui.attendance;

import cmart.model.Attendance;
import cmart.model.Employee;
import cmart.service.AttendanceService;
import cmart.service.EmployeeService;
import cmart.ui.theme.UiTheme;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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

public class AttendancePanel extends JPanel {

    private final AttendanceService attendanceService = new AttendanceService();
    private final EmployeeService employeeService = new EmployeeService();
    private final JComboBox employeeBox = new JComboBox();
    private final JTextField noteField = new JTextField(16);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"ID", "Employee", "User", "In", "Out", "Note"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Employee> employees = new ArrayList<Employee>();

    public AttendancePanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UiTheme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        putClientProperty(UiTheme.KEEP, Boolean.TRUE);

        JLabel title = new JLabel("Attendance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiTheme.SIDEBAR);
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.setOpaque(false);
        form.add(new JLabel("Employee"));
        form.add(employeeBox);
        form.add(new JLabel("Note"));
        form.add(noteField);
        JButton clockIn = new JButton("Clock in");
        clockIn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doClockIn(); }
        });
        JButton clockOut = new JButton("Clock out");
        clockOut.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doClockOut(); }
        });
        JButton refresh = new JButton("Refresh today");
        refresh.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { reload(); }
        });
        form.add(clockIn);
        form.add(clockOut);
        form.add(refresh);

        table.setRowHeight(28);
        add(form, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadEmployees();
        reload();
    }

    private void loadEmployees() {
        try {
            employees = employeeService.listAll();
            Vector names = new Vector();
            for (Employee emp : employees) {
                names.add(emp.getId() + " — " + emp.getName());
            }
            employeeBox.setModel(new DefaultComboBoxModel(names));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private String selectedEmployeeId() {
        int idx = employeeBox.getSelectedIndex();
        if (idx < 0 || idx >= employees.size()) {
            return null;
        }
        return employees.get(idx).getId();
    }

    private void doClockIn() {
        try {
            attendanceService.clockIn(selectedEmployeeId(), noteField.getText());
            noteField.setText("");
            reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void doClockOut() {
        try {
            attendanceService.clockOut(selectedEmployeeId());
            reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void reload() {
        try {
            model.setRowCount(0);
            List<Attendance> rows = attendanceService.listToday();
            if (rows.isEmpty()) {
                model.addRow(new Object[] {"", "(no clock-ins today)", "", "", "", ""});
                return;
            }
            for (Attendance a : rows) {
                model.addRow(new Object[] {
                    Integer.valueOf(a.getId()), a.getEmployeeName(), a.getUsername(),
                    a.getClockIn(), a.getClockOut(), a.getNote()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
