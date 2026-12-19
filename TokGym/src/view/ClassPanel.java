package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.GymClass;
import service.GymService;

public class ClassPanel extends JPanel {
    private final GymService service;
    private final Runnable onDataChanged;

    private final JTextField classNameField = new JTextField(20);
    private final JTextField tokenCostField = new JTextField(8);
    private final DefaultTableModel tableModel;
    private final JLabel countLabel = new JLabel("Total Kelas: 0");

    public ClassPanel(GymService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Add class form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Tambah Kelas Gym Baru"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nama Kelas:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(classNameField, gbc);

        gbc.gridx = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Biaya Token:"), gbc);
        gbc.gridx = 3; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 0.4;
        formPanel.add(tokenCostField, gbc);

        JButton addButton = new JButton("Tambah Kelas");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        addButton.addActionListener(e -> handleAddClass());
        classNameField.addActionListener(e -> handleAddClass());
        tokenCostField.addActionListener(e -> handleAddClass());

        gbc.gridx = 4; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(addButton, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Classes table
        tableModel = new DefaultTableModel(new Object[]{"ID", "Nama Kelas", "Biaya Token"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Kelas Gym"));
        add(scrollPane, BorderLayout.CENTER);

        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        add(countLabel, BorderLayout.SOUTH);
    }

    private void handleAddClass() {
        String costText = tokenCostField.getText().trim();
        int cost;
        try {
            cost = Integer.parseInt(costText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Biaya token harus berupa angka bulat positif!", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            tokenCostField.requestFocusInWindow();
            return;
        }

        try {
            GymClass gymClass = service.addClass(classNameField.getText(), cost);
            classNameField.setText("");
            tokenCostField.setText("");
            classNameField.requestFocusInWindow();
            onDataChanged.run();
            JOptionPane.showMessageDialog(
                    this,
                    "Kelas berhasil ditambahkan!\nID: " + gymClass.getId()
                            + "\nNama: " + gymClass.getClassName()
                            + "\nBiaya: " + gymClass.getTokenCost() + " token",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshTable() {
        List<GymClass> classes = service.getAllClasses();
        tableModel.setRowCount(0);
        for (GymClass c : classes) {
            tableModel.addRow(new Object[]{c.getId(), c.getClassName(), c.getTokenCost()});
        }
        countLabel.setText("Total Kelas: " + classes.size());
    }
}