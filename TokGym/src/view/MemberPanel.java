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
import model.Member;
import service.GymService;

public class MemberPanel extends JPanel {
    private final GymService service;
    private final Runnable onDataChanged;

    private final JTextField nameField = new JTextField(20);
    private final JTextField whatsappField = new JTextField(16);
    private final DefaultTableModel tableModel;
    private final JLabel countLabel = new JLabel("Total Member: 0");

    public MemberPanel(GymService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Registration form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Registrasi Member Baru"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nama Member:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(nameField, gbc);

        gbc.gridx = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Nomor WhatsApp:"), gbc);
        gbc.gridx = 3; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(whatsappField, gbc);

        JButton addButton = new JButton("Tambah Member");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        addButton.addActionListener(e -> handleAddMember());
        nameField.addActionListener(e -> handleAddMember());
        whatsappField.addActionListener(e -> handleAddMember());

        gbc.gridx = 4; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(addButton, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Members table
        tableModel = new DefaultTableModel(new Object[]{"ID", "Nama Member", "Nomor WhatsApp", "Saldo Token"}, 0) {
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
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Member"));
        add(scrollPane, BorderLayout.CENTER);

        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        add(countLabel, BorderLayout.SOUTH);
    }

    private void handleAddMember() {
        try {
            Member member = service.registerMember(nameField.getText(), whatsappField.getText());
            nameField.setText("");
            whatsappField.setText("");
            nameField.requestFocusInWindow();
            onDataChanged.run();
            JOptionPane.showMessageDialog(
                    this,
                    "Member berhasil didaftarkan!\nID: " + member.getId()
                            + "\nNama: " + member.getName()
                            + "\nSaldo awal: " + member.getTokenBalance() + " token",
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
        List<Member> members = service.getAllMembers();
        tableModel.setRowCount(0);
        for (Member m : members) {
            tableModel.addRow(new Object[]{m.getId(), m.getName(), m.getWhatsapp(), m.getTokenBalance()});
        }
        countLabel.setText("Total Member: " + members.size());
    }
}