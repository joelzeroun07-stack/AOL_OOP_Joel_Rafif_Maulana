package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.TokenTransaction;
import service.GymService;

public class HistoryPanel extends JPanel {
    private final GymService service;
    private final DefaultTableModel tableModel;
    private final JLabel countLabel = new JLabel("Total Transaksi: 0");

    public HistoryPanel(GymService service) {
        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topBar = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Riwayat Transaksi TOPUP & REDEEM");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable());

        topBar.add(title, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Tanggal", "Member", "Tipe", "Keterangan", "Jumlah Token"}, 0
        ) {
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
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setPreferredWidth(145);
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        add(countLabel, BorderLayout.SOUTH);
    }

    public void refreshTable() {
        List<TokenTransaction> transactions = service.getTransactions();
        tableModel.setRowCount(0);
        for (TokenTransaction tx : transactions) {
            // Polymorphic calls on TokenTransaction subclasses
            tableModel.addRow(new Object[]{
                    tx.getTxId(),
                    tx.getDate(),
                    tx.getMemberName() + " (#" + tx.getMemberId() + ")",
                    tx.getTransactionType(),
                    tx.getDescription(),
                    tx.getSignedAmount()
            });
        }
        countLabel.setText("Total Transaksi: " + transactions.size());
    }
}