package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import service.GymService;

public class MainFrame extends JFrame {
    private final GymService service;
    private final JTabbedPane tabbedPane;
    private final MemberPanel memberPanel;
    private final ClassPanel classPanel;
    private final TransactionPanel transactionPanel;
    private final HistoryPanel historyPanel;

    public MainFrame() {
        this.service = new GymService();
        this.tabbedPane = new JTabbedPane();

        setTitle("TokGym - Sistem Reservasi Kelas Gym Berbasis Token");
        setSize(900, 620);
        setMinimumSize(new java.awt.Dimension(760, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header banner
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(28, 45, 72));
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel titleLabel = new JLabel("TokGym");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Sistem Reservasi Kelas Gym Berbasis Token (Simple MVP)");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(205, 220, 240));

        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subtitleLabel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        Runnable refreshAll = this::refreshAllTabs;
        this.memberPanel = new MemberPanel(service, refreshAll);
        this.classPanel = new ClassPanel(service, refreshAll);
        this.transactionPanel = new TransactionPanel(service, refreshAll);
        this.historyPanel = new HistoryPanel(service);

        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        tabbedPane.addTab("Member", memberPanel);
        tabbedPane.addTab("Kelas", classPanel);
        tabbedPane.addTab("Top-Up & Redeem", transactionPanel);
        tabbedPane.addTab("Riwayat Transaksi", historyPanel);

        tabbedPane.addChangeListener(e -> refreshAllTabs());

        add(tabbedPane, BorderLayout.CENTER);
        refreshAllTabs();
    }

    private void refreshAllTabs() {
        memberPanel.refreshTable();
        classPanel.refreshTable();
        transactionPanel.refreshData();
        historyPanel.refreshTable();
    }
}