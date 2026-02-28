import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * TransactionLogsFrame.java — FRAME 2
 *
 * Read-only view of all completed transactions.
 * Reads: StoreData.txnProductName[], txnQuantity[], txnTotal[], txnCount.
 */
public class TransactionLogsFrame extends JFrame {

    private TransactionFrame     transactionFrame;
    private InventoryFrame       inventoryFrame;

    private JTable            logTable;
    private DefaultTableModel tableModel;
    private JLabel            lblTxnCount;
    private JLabel            lblRevenue;
    private JButton           btnBack;
    private JButton           btnRefresh;
    private JButton           btnInventory;

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color C_BG     = new Color(240, 242, 245);
    private static final Color C_HEADER = new Color(67,  56, 202);   // deep indigo
    private static final Color C_CARD   = Color.WHITE;
    private static final Color C_INDIGO = new Color(99, 102, 241);
    private static final Color C_GREEN  = new Color(22, 163,  74);
    private static final Color C_TEAL   = new Color(13, 148, 136);
    private static final Color C_SLATE  = new Color(51,  65,  85);
    private static final Color C_MUTED  = new Color(100, 116, 139);
    private static final Color C_TEXT   = new Color(15,  23,  42);
    private static final Color C_BORDER = new Color(203, 213, 225);
    private static final Color C_ROWALT = new Color(248, 250, 252);

    private static final Font F_TITLE  = new Font("Segoe UI", Font.BOLD,  18);
    private static final Font F_SUB    = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_BOLD   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_MONO   = new Font("Consolas",  Font.PLAIN, 13);
    private static final Font F_BTN    = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font F_STAT   = new Font("Consolas",  Font.BOLD,  28);
    private static final Font F_TCOL   = new Font("Segoe UI", Font.BOLD,  12);

    public TransactionLogsFrame() {
        setTitle("Store Management System  -  Transaction Logs");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(780, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(C_BG);
        setLayout(new BorderLayout());

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);

        wireListeners();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { goBack(); }
        });
    }

    public void setTransactionFrame(TransactionFrame tf) { transactionFrame = tf; }
    public void setInventoryFrame(InventoryFrame   inv) { inventoryFrame   = inv; }

 
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(C_HEADER);
        h.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Transaction Logs");
        title.setFont(F_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Complete history of all processed purchases — read only.");
        sub.setFont(F_SUB);
        sub.setForeground(new Color(196, 181, 253));

        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        btnRefresh   = makeNavBtn("Refresh",     new Color(55, 48, 163));
        btnInventory = makeNavBtn("Inventory",   C_TEAL);
        btnBack      = makeNavBtn("Transaction", C_SLATE);

        right.add(btnRefresh);
        right.add(btnInventory);
        right.add(btnBack);

        h.add(left,  BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JPanel buildCenter() {
        JPanel c = new JPanel(new BorderLayout(0, 14));
        c.setBackground(C_BG);
        c.setBorder(new EmptyBorder(18, 18, 10, 18));
        c.add(buildStatCards(), BorderLayout.NORTH);
        c.add(buildTable(),     BorderLayout.CENTER);
        return c;
    }

    private JPanel buildStatCards() {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 95));

        // Card 1 — transaction count
        JPanel c1 = makeStatCard("TOTAL TRANSACTIONS");
        lblTxnCount = new JLabel("0");
        lblTxnCount.setFont(F_STAT);
        lblTxnCount.setForeground(C_INDIGO);
        lblTxnCount.setHorizontalAlignment(SwingConstants.CENTER);
        c1.add(lblTxnCount, BorderLayout.CENTER);

        // Card 2 — total revenue (sum of txnTotal[] double array)
        JPanel c2 = makeStatCard("TOTAL REVENUE");
        lblRevenue = new JLabel("P 0.00");
        lblRevenue.setFont(new Font("Consolas", Font.BOLD, 24));
        lblRevenue.setForeground(C_GREEN);
        lblRevenue.setHorizontalAlignment(SwingConstants.CENTER);
        c2.add(lblRevenue, BorderLayout.CENTER);

        row.add(c1); row.add(c2);
        return row;
    }

    private JPanel makeStatCard(String title) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(C_CARD);
        p.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(12, 16, 12, 16)
        ));
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(C_MUTED);
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    private JPanel buildTable() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(C_CARD);
        card.setBorder(new LineBorder(C_BORDER, 1));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(241, 245, 249));
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(10, 16, 10, 16)
        ));
        JLabel barLbl = new JLabel("Transaction History  (chronological order — oldest first)");
        barLbl.setFont(F_BOLD);
        barLbl.setForeground(C_TEXT);
        bar.add(barLbl, BorderLayout.WEST);

        // Table
        String[] cols = { "TXN #", "Product Name", "Qty", "Total (P)" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        logTable = new JTable(tableModel);
        logTable.setFont(F_MONO);
        logTable.setRowHeight(32);
        logTable.setBackground(C_CARD);
        logTable.setForeground(C_TEXT);
        logTable.setGridColor(C_BORDER);
        logTable.setShowVerticalLines(false);
        logTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        logTable.setSelectionBackground(new Color(224, 231, 255));
        logTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = logTable.getTableHeader();
        th.setFont(F_TCOL);
        th.setBackground(new Color(241, 245, 249));
        th.setForeground(new Color(71, 85, 105));
        th.setReorderingAllowed(false);

        logTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        logTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        logTable.getColumnModel().getColumn(2).setPreferredWidth(65);
        logTable.getColumnModel().getColumn(3).setPreferredWidth(130);

        logTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? C_CARD : C_ROWALT);
                setForeground(C_TEXT);
                setFont(F_MONO);
                setHorizontalAlignment(col == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(logTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        card.add(bar,    BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFooter() {
        JPanel f = new JPanel(new BorderLayout());
        f.setBackground(new Color(241, 245, 249));
        f.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, C_BORDER),
            new EmptyBorder(8, 18, 8, 18)
        ));
        JLabel lbl = new JLabel("Data persists for the session duration.  Arrays hold up to "
            + StoreData.MAX_TRANSACTIONS + " transactions.");
        lbl.setFont(F_SMALL);
        lbl.setForeground(C_MUTED);
        f.add(lbl, BorderLayout.WEST);
        return f;
    }

    private void wireListeners() {
        btnBack.addActionListener(e -> goBack());

        btnRefresh.addActionListener(e -> {
            refreshTable();
            JOptionPane.showMessageDialog(this,
                "Logs refreshed. Showing " + StoreData.txnCount + " transaction(s).",
                "Refreshed", JOptionPane.INFORMATION_MESSAGE);
        });

        btnInventory.addActionListener(e -> {
            if (inventoryFrame != null) {
                inventoryFrame.refreshTable();
                inventoryFrame.setVisible(true);
            }
            setVisible(false);
        });
    }

    /**
     * Reads StoreData.txnProductName[], txnQuantity[], txnTotal[]
     * from index 0 to txnCount-1 and rebuilds the JTable.
     * Called every time this frame becomes visible.
     */
    public void refreshTable() {
        tableModel.setRowCount(0);
        double revenue = 0.0;

        // Iterate only filled slots (0 .. txnCount-1)
        for (int i = 0; i < StoreData.txnCount; i++) {
            revenue += StoreData.txnTotal[i];   // sum double[]
            tableModel.addRow(new Object[]{
                i + 1,
                StoreData.txnProductName[i],                      // String[]
                StoreData.txnQuantity[i],                         // int[]
                String.format("P %.2f", StoreData.txnTotal[i])   // double[]
            });
        }

        lblTxnCount.setText(String.valueOf(StoreData.txnCount));
        lblRevenue .setText(String.format("P %.2f", revenue));

        // Scroll to the newest (bottom) row
        if (logTable.getRowCount() > 0) {
            int last = logTable.getRowCount() - 1;
            logTable.scrollRectToVisible(logTable.getCellRect(last, 0, true));
        }
    }

    private void goBack() {
        if (transactionFrame != null) {
            transactionFrame.refreshProductTable();
            transactionFrame.setVisible(true);
        }
        setVisible(false);
    }

    private JButton makeNavBtn(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()  ? bg.darker().darker() :
                            getModel().isRollover() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setText(text);
        b.setFont(F_BTN);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(130, 36));
        return b;
    }
}