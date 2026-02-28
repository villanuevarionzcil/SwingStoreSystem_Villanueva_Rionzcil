import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * InventoryFrame.java — FRAME 3
 *
 * Displays live inventory. Reads StoreData.productNames[], productPrices[],
 * productStock[]. Stock colours: green=OK, orange=LOW, red=OUT OF STOCK.
 */
public class InventoryFrame extends JFrame {

    private TransactionFrame     transactionFrame;
    private TransactionLogsFrame logsFrame;

    private JTable            invTable;
    private DefaultTableModel tableModel;
    private JLabel            lblTotal;
    private JLabel            lblInStock;
    private JLabel            lblOut;
    private JButton           btnBack;
    private JButton           btnRefresh;
    private JButton           btnLogs;

    private static final Color C_BG       = new Color(240, 242, 245);
    private static final Color C_HEADER   = new Color(15, 118, 110);   // dark teal
    private static final Color C_CARD     = Color.WHITE;
    private static final Color C_TEAL     = new Color(20, 184, 166);
    private static final Color C_INDIGO   = new Color(99, 102, 241);
    private static final Color C_SLATE    = new Color(51,  65,  85);
    private static final Color C_MUTED    = new Color(100, 116, 139);
    private static final Color C_TEXT     = new Color(15,  23,  42);
    private static final Color C_BORDER   = new Color(203, 213, 225);
    private static final Color C_ROWALT   = new Color(248, 250, 252);

    private static final Color C_OK_BG    = new Color(220, 252, 231);
    private static final Color C_OK_FG    = new Color(22,  163,  74);
    private static final Color C_LOW_BG   = new Color(255, 237, 213);
    private static final Color C_LOW_FG   = new Color(194,  65,  12);
    private static final Color C_OUT_BG   = new Color(254, 226, 226);
    private static final Color C_OUT_FG   = new Color(185,  28,  28);

    private static final Font F_TITLE  = new Font("Segoe UI", Font.BOLD,  18);
    private static final Font F_SUB    = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_BOLD   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_MONO   = new Font("Consolas",  Font.PLAIN, 13);
    private static final Font F_BTN    = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font F_STAT   = new Font("Consolas",  Font.BOLD,  28);
    private static final Font F_TCOL   = new Font("Segoe UI", Font.BOLD,  12);

    
    public InventoryFrame() {
        setTitle("Store Management System  -  Inventory");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(760, 570);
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
    public void setLogsFrame(TransactionLogsFrame   lf) { logsFrame         = lf; }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(C_HEADER);
        h.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Inventory Monitor");
        title.setFont(F_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Live stock levels — updates automatically after every purchase.");
        sub.setFont(F_SUB);
        sub.setForeground(new Color(167, 243, 208));

        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        btnRefresh = makeNavBtn("Refresh",     new Color(13, 100, 90));
        btnLogs    = makeNavBtn("Logs",        C_INDIGO);
        btnBack    = makeNavBtn("Transaction", C_SLATE);

        right.add(btnRefresh);
        right.add(btnLogs);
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
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 95));

        JPanel c1 = makeStatCard("TOTAL PRODUCTS");
        lblTotal = new JLabel(String.valueOf(StoreData.PRODUCT_COUNT));
        lblTotal.setFont(F_STAT);
        lblTotal.setForeground(C_TEAL);
        lblTotal.setHorizontalAlignment(SwingConstants.CENTER);
        c1.add(lblTotal, BorderLayout.CENTER);

        JPanel c2 = makeStatCard("IN STOCK");
        lblInStock = new JLabel("—");
        lblInStock.setFont(F_STAT);
        lblInStock.setForeground(C_OK_FG);
        lblInStock.setHorizontalAlignment(SwingConstants.CENTER);
        c2.add(lblInStock, BorderLayout.CENTER);

        JPanel c3 = makeStatCard("OUT OF STOCK");
        lblOut = new JLabel("—");
        lblOut.setFont(F_STAT);
        lblOut.setForeground(C_OUT_FG);
        lblOut.setHorizontalAlignment(SwingConstants.CENTER);
        c3.add(lblOut, BorderLayout.CENTER);

        row.add(c1); row.add(c2); row.add(c3);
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

        // Top bar
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(240, 253, 250));
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(10, 16, 10, 16)
        ));
        JLabel barLbl = new JLabel("Product Inventory  (auto-updates after each purchase)");
        barLbl.setFont(F_BOLD);
        barLbl.setForeground(C_TEXT);
        bar.add(barLbl, BorderLayout.WEST);

        // Table: # | Product | Price | Remaining | Status
        String[] cols = { "#", "Product Name", "Unit Price (P)", "Remaining Stock", "Status" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        invTable = new JTable(tableModel);
        invTable.setFont(F_MONO);
        invTable.setRowHeight(34);
        invTable.setBackground(C_CARD);
        invTable.setForeground(C_TEXT);
        invTable.setGridColor(C_BORDER);
        invTable.setShowVerticalLines(false);
        invTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        invTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = invTable.getTableHeader();
        th.setFont(F_TCOL);
        th.setBackground(new Color(240, 253, 250));
        th.setForeground(new Color(71, 85, 105));
        th.setReorderingAllowed(false);

        invTable.getColumnModel().getColumn(0).setPreferredWidth(32);
        invTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        invTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        invTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        invTable.getColumnModel().getColumn(4).setPreferredWidth(110);

        invTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);

                int stock = StoreData.productStock[row];   // read int[]

                if (!sel) {
                    if (stock == 0) {
                        setBackground(C_OUT_BG);
                        setForeground(C_OUT_FG);
                    } else if (stock <= StoreData.LOW_STOCK_THRESHOLD) {
                        setBackground(C_LOW_BG);
                        setForeground(C_LOW_FG);
                    } else {
                        setBackground(row % 2 == 0 ? C_CARD : C_ROWALT);
                        setForeground(C_TEXT);
                    }
                }
                setFont(F_MONO);
                setHorizontalAlignment(col == 4 ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(invTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        card.add(bar,    BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFooter() {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        f.setBackground(new Color(241, 245, 249));
        f.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, C_BORDER),
            new EmptyBorder(8, 10, 8, 10)
        ));

        f.add(legendDot(C_OK_BG,  C_OK_FG,  "OK (> " + StoreData.LOW_STOCK_THRESHOLD + " units)"));
        f.add(legendDot(C_LOW_BG, C_LOW_FG, "Low Stock (<= " + StoreData.LOW_STOCK_THRESHOLD + ")"));
        f.add(legendDot(C_OUT_BG, C_OUT_FG, "Out of Stock (0)"));
        return f;
    }

    private JPanel legendDot(Color bg, Color fg, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setBackground(bg);
        dot.setBorder(new LineBorder(fg, 1));
        dot.setPreferredSize(new Dimension(14, 14));
        JLabel lbl = new JLabel(text);
        lbl.setFont(F_SMALL);
        lbl.setForeground(C_MUTED);
        p.add(dot); p.add(lbl);
        return p;
    }

    private void wireListeners() {
        btnBack.addActionListener(e -> goBack());

        btnRefresh.addActionListener(e -> {
            refreshTable();
            JOptionPane.showMessageDialog(this,
                "Inventory refreshed with latest stock data.",
                "Refreshed", JOptionPane.INFORMATION_MESSAGE);
        });

        btnLogs.addActionListener(e -> {
            if (logsFrame != null) {
                logsFrame.refreshTable();
                logsFrame.setVisible(true);
            }
            setVisible(false);
        });
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        int inStock = 0, outCount = 0;

        for (int i = 0; i < StoreData.PRODUCT_COUNT; i++) {
            int stock = StoreData.productStock[i];   // int[]
            String status;

            if (stock == 0) {
                status = "OUT OF STOCK";
                outCount++;
            } else if (stock <= StoreData.LOW_STOCK_THRESHOLD) {
                status = "LOW STOCK";
                inStock++;
            } else {
                status = "OK";
                inStock++;
            }

            tableModel.addRow(new Object[]{
                i + 1,
                StoreData.productNames[i],                            // String[]
                String.format("P %.2f", StoreData.productPrices[i]), // double[]
                stock,                                                 // int[]
                status
            });
        }

        lblTotal  .setText(String.valueOf(StoreData.PRODUCT_COUNT));
        lblInStock.setText(String.valueOf(inStock));
        lblOut    .setText(String.valueOf(outCount));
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