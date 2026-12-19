package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.GymClass;
import model.Member;
import service.GymService;

public class TransactionPanel extends JPanel {
    private final GymService service;
    private final Runnable onDataChanged;

    private final JComboBox<Member> memberCombo = new JComboBox<>();
    private final JComboBox<GymClass> classCombo = new JComboBox<>();
    private final JTextField topUpAmountField = new JTextField(12);
    private final JLabel balanceLabel = new JLabel("Saldo saat ini: -");
    private final JLabel classCostLabel = new JLabel("Biaya kelas: -");

    private boolean isRefreshing = false;

    public TransactionPanel(GymService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Member selector panel
        JPanel memberPanel = new JPanel(new GridBagLayout());
        memberPanel.setBorder(BorderFactory.createTitledBorder("1. Pilih Member"));
        GridBagConstraints mgbc = new GridBagConstraints();
        mgbc.insets = new Insets(8, 10, 8, 10);
        mgbc.anchor = GridBagConstraints.WEST;

        mgbc.gridx = 0; mgbc.gridy = 0;
        memberPanel.add(new JLabel("Member:"), mgbc);

        mgbc.gridx = 1; mgbc.fill = GridBagConstraints.HORIZONTAL; mgbc.weightx = 1.0;
        memberCombo.addActionListener(e -> {
            if (!isRefreshing) {
                updateBalanceLabel();
            }
        });
        memberPanel.add(memberCombo, mgbc);

        mgbc.gridx = 2; mgbc.fill = GridBagConstraints.NONE; mgbc.weightx = 0;
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        balanceLabel.setForeground(new Color(20, 90, 50));
        memberPanel.add(balanceLabel, mgbc);

        add(memberPanel, BorderLayout.NORTH);

        // Two action cards side by side
        JPanel actionsPanel = new JPanel(new GridLayout(1, 2, 16, 0));

        // Card A: Top-Up
        JPanel topUpPanel = new JPanel(new GridBagLayout());
        topUpPanel.setBorder(BorderFactory.createTitledBorder("2A. Beli Token (Top-Up)"));
        GridBagConstraints tgbc = new GridBagConstraints();
        tgbc.insets = new Insets(10, 10, 10, 10);
        tgbc.anchor = GridBagConstraints.WEST;

        tgbc.gridx = 0; tgbc.gridy = 0;
        topUpPanel.add(new JLabel("Jumlah Token:"), tgbc);

        tgbc.gridx = 1; tgbc.fill = GridBagConstraints.HORIZONTAL; tgbc.weightx = 1.0;
        topUpAmountField.addActionListener(e -> handleTopUp());
        topUpPanel.add(topUpAmountField, tgbc);

        JButton topUpButton = new JButton("Top-Up Token");
        topUpButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        topUpButton.setBackground(new Color(34, 120, 74));
        topUpButton.setForeground(Color.WHITE);
        topUpButton.addActionListener(e -> handleTopUp());

        tgbc.gridx = 0; tgbc.gridy = 1; tgbc.gridwidth = 2;
        tgbc.fill = GridBagConstraints.HORIZONTAL;
        topUpPanel.add(topUpButton, tgbc);

        // Spacer to align card contents neatly at top
        tgbc.gridy = 2; tgbc.weighty = 1.0;
        topUpPanel.add(new JLabel(""), tgbc);

        // Card B: Redeem
        JPanel redeemPanel = new JPanel(new GridBagLayout());
        redeemPanel.setBorder(BorderFactory.createTitledBorder("2B. Redeem Token (Daftar Kelas)"));
        GridBagConstraints rgbc = new GridBagConstraints();
        rgbc.insets = new Insets(10, 10, 10, 10);
        rgbc.anchor = GridBagConstraints.WEST;

        rgbc.gridx = 0; rgbc.gridy = 0;
        redeemPanel.add(new JLabel("Pilih Kelas:"), rgbc);

        rgbc.gridx = 1; rgbc.fill = GridBagConstraints.HORIZONTAL; rgbc.weightx = 1.0;
        classCombo.addActionListener(e -> {
            if (!isRefreshing) {
                updateClassCostLabel();
            }
        });
        redeemPanel.add(classCombo, rgbc);

        rgbc.gridx = 0; rgbc.gridy = 1; rgbc.gridwidth = 2;
        classCostLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        classCostLabel.setForeground(new Color(45, 75, 130));
        redeemPanel.add(classCostLabel, rgbc);

        JButton redeemButton = new JButton("Redeem Token");
        redeemButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        redeemButton.setBackground(new Color(37, 82, 150));
        redeemButton.setForeground(Color.WHITE);
        redeemButton.addActionListener(e -> handleRedeem());

        rgbc.gridy = 2; rgbc.fill = GridBagConstraints.HORIZONTAL;
        redeemPanel.add(redeemButton, rgbc);

        rgbc.gridy = 3; rgbc.weighty = 1.0;
        redeemPanel.add(new JLabel(""), rgbc);

        actionsPanel.add(topUpPanel);
        actionsPanel.add(redeemPanel);
        add(actionsPanel, BorderLayout.CENTER);
    }

    private void handleTopUp() {
        Member selected = (Member) memberCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Belum ada member. Tambahkan member dulu di tab Member.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(topUpAmountField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah token harus berupa angka bulat positif!", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            topUpAmountField.requestFocusInWindow();
            return;
        }

        try {
            Member updated = service.topUpToken(selected.getId(), amount);
            topUpAmountField.setText("");
            onDataChanged.run();
            JOptionPane.showMessageDialog(
                    this,
                    "Top-Up berhasil!\nMember: " + updated.getName()
                            + "\nDitambahkan: +" + amount + " token"
                            + "\nSaldo baru: " + updated.getTokenBalance() + " token",
                    "Top-Up Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRedeem() {
        Member selectedMember = (Member) memberCombo.getSelectedItem();
        GymClass selectedClass = (GymClass) classCombo.getSelectedItem();

        if (selectedMember == null) {
            JOptionPane.showMessageDialog(this, "Belum ada member. Tambahkan member dulu di tab Member.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedClass == null) {
            JOptionPane.showMessageDialog(this, "Belum ada kelas. Tambahkan kelas dulu di tab Kelas.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Member updated = service.redeemToken(selectedMember, selectedClass);
            onDataChanged.run();
            JOptionPane.showMessageDialog(
                    this,
                    "Redeem berhasil!\nMember: " + updated.getName()
                            + "\nKelas: " + selectedClass.getClassName()
                            + "\nTerpakai: -" + selectedClass.getTokenCost() + " token"
                            + "\nSisa saldo: " + updated.getTokenBalance() + " token",
                    "Redeem Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Saldo Token Kurang", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBalanceLabel() {
        Member m = (Member) memberCombo.getSelectedItem();
        if (m == null) {
            balanceLabel.setText("Saldo saat ini: -");
            balanceLabel.setForeground(Color.DARK_GRAY);
        } else {
            balanceLabel.setText("Saldo saat ini: " + m.getTokenBalance() + " token");
            balanceLabel.setForeground(m.getTokenBalance() > 0 ? new Color(20, 90, 50) : new Color(165, 35, 35));
        }
    }

    private void updateClassCostLabel() {
        GymClass c = (GymClass) classCombo.getSelectedItem();
        if (c == null) {
            classCostLabel.setText("Biaya kelas: -");
        } else {
            classCostLabel.setText("Biaya kelas: " + c.getTokenCost() + " token");
        }
    }

    public void refreshData() {
        Member prevMember = (Member) memberCombo.getSelectedItem();
        GymClass prevClass = (GymClass) classCombo.getSelectedItem();
        int prevMemberId = prevMember != null ? prevMember.getId() : -1;
        int prevClassId = prevClass != null ? prevClass.getId() : -1;

        isRefreshing = true;
        try {
            memberCombo.removeAllItems();
            List<Member> members = service.getAllMembers();
            Member restoreMember = null;
            for (Member m : members) {
                memberCombo.addItem(m);
                if (m.getId() == prevMemberId) {
                    restoreMember = m;
                }
            }
            if (restoreMember != null) {
                memberCombo.setSelectedItem(restoreMember);
            }

            classCombo.removeAllItems();
            List<GymClass> classes = service.getAllClasses();
            GymClass restoreClass = null;
            for (GymClass c : classes) {
                classCombo.addItem(c);
                if (c.getId() == prevClassId) {
                    restoreClass = c;
                }
            }
            if (restoreClass != null) {
                classCombo.setSelectedItem(restoreClass);
            }
        } finally {
            isRefreshing = false;
        }

        updateBalanceLabel();
        updateClassCostLabel();
    }
}