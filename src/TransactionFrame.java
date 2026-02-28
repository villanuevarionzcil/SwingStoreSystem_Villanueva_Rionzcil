import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * TransactionFrame.java — FRAME 1
 *
 * Store checkout: select product -> enter quantity -> compute -> confirm purchase.
 * On purchase: deducts StoreData.productStock[], writes to transaction log arrays.
 */
public class TransactionFrame extends JFrame {

    // ── Sibling frames (injected by Main) ─────────────────────────────────────
    private TransactionLogsFrame logsFrame;
    private InventoryFrame       inventoryFrame;

    // ── UI components ─────────────────────────────────────────────────────────
    private JTable            productTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> productCombo;
    private JTextField        qtyField;
    private JLabel            lblUnitPrice;
    private JLabel            lblSubtotal;
    private JLabel            lblTotal;
    private JButton           btnCompute;
    private JButton           btnBuy;
    private JButton           btnClear;
    private JButton           btnViewLogs;
    private JButton           btnViewInventory;
    private JLabel            statusBar;

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color C_BG       = new Color(240, 242, 245);
    private static final Color C_HEADER   = new Color(26,  32,  48);
    private static final Color C_CARD     = Color.WHITE;
    private static final Color C_BLUE     = new Color(37, 99, 235);
    private static final Color C_GREEN    = new Color(22, 163, 74);
    private static final Color C_INDIGO   = new Color(99, 102, 241);
    private static final Color C_TEAL     = new Color(13, 148, 136);
    private static final Color C_DANGER   = new Color(185, 28, 28);
    private static final Color C_MUTED    = new Color(100, 116, 139);
    private static final Color C_TEXT     = new Color(15,  23,  42);
    private static final Color C_BORDER   = new Color(203, 213, 225);
    private static final Color C_ROW_ALT  = new Color(248, 250, 252);
    private static final Color C_SEL      = new Color(219, 234, 254);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    private static final Font F_TITLE  = new Font("Segoe UI", Font.BOLD,  18);
    private static final Font F_SUB    = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_LABEL  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font F_BOLD   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_MONO   = new Font("Consolas",  Font.PLAIN, 13);
    private static final Font F_VALUE  = new Font("Consolas",  Font.BOLD,  16);
    private static final Font F_BTN    = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font F_TCOL   = new Font("Segoe UI", Font.BOLD,  12);

    // =========================================================================
    public TransactionFrame() {
        setTitle("Store Management System  -  Transaction");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(840, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(C_BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildStatus(), BorderLayout.SOUTH);

        wireListeners();
        refreshProductTable();
    }

    public void setLogsFrame(TransactionLogsFrame lf)   { logsFrame      = lf;  }
    public void setInventoryFrame(InventoryFrame   inv) { inventoryFrame  = inv; }

    // =========================================================================
    // HEADER
    // =========================================================================
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(C_HEADER);
        h.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Left: title block
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Store Transaction");
        title.setFont(F_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Select a product  |  Enter quantity  |  Compute  |  Confirm");
        sub.setFont(F_SUB);
        sub.setForeground(new Color(180, 190, 210));

        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(sub);

        // Right: nav buttons — use JButton with fully custom painting
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        btnViewLogs      = makeNavBtn("Logs",      C_INDIGO);
        btnViewInventory = makeNavBtn("Inventory", C_TEAL);

        right.add(btnViewLogs);
        right.add(btnViewInventory);

        h.add(left,  BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    // =========================================================================
    // CENTER
    // =========================================================================
    private JPanel buildCenter() {
        JPanel p = new JPanel(new GridLayout(1, 2, 16, 0));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(18, 18, 12, 18));
        p.add(buildProductCard());
        p.add(buildCheckoutCard());
        return p;
    }

    // ── LEFT: product table ───────────────────────────────────────────────────
    private JPanel buildProductCard() {
        JPanel card = makeCard();
        card.setLayout(new BorderLayout(0, 8));

        // Card title
        JLabel title = new JLabel("AVAILABLE PRODUCTS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(C_MUTED);
        card.add(title, BorderLayout.NORTH);

        // Table — reads from StoreData.productNames[], productPrices[], productStock[]
        String[] cols = { "#", "Product Name", "Unit Price (P)", "Stock" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        productTable = new JTable(tableModel);
        productTable.setFont(F_MONO);
        productTable.setRowHeight(32);
        productTable.setBackground(C_CARD);
        productTable.setForeground(C_TEXT);
        productTable.setSelectionBackground(C_SEL);
        productTable.setSelectionForeground(C_TEXT);
        productTable.setGridColor(C_BORDER);
        productTable.setShowVerticalLines(false);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setIntercellSpacing(new Dimension(0, 0));

        // Header styling
        JTableHeader th = productTable.getTableHeader();
        th.setFont(F_TCOL);
        th.setBackground(new Color(241, 245, 249));
        th.setForeground(new Color(71, 85, 105));
        th.setReorderingAllowed(false);

        // Column widths
        productTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(60);

        // Renderer: alternating rows + red text for low stock
        productTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? C_CARD : C_ROW_ALT);
                    boolean low = StoreData.productStock[row] <= StoreData.LOW_STOCK_THRESHOLD;
                    setForeground(col == 3 && low ? C_DANGER : C_TEXT);
                    setFont(col == 3 && low ? F_BOLD : F_MONO);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        // Row click syncs combo box
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = productTable.getSelectedRow();
                if (row >= 0) productCombo.setSelectedIndex(row);
            }
        });

        JScrollPane scroll = new JScrollPane(productTable);
        scroll.setBorder(new LineBorder(C_BORDER, 1));
        card.add(scroll, BorderLayout.CENTER);

        JLabel hint = new JLabel("  * RED = low stock ( <= " + StoreData.LOW_STOCK_THRESHOLD + " units)");
        hint.setFont(F_SMALL);
        hint.setForeground(C_MUTED);
        card.add(hint, BorderLayout.SOUTH);

        return card;
    }

    // ── RIGHT: checkout form ──────────────────────────────────────────────────
    private JPanel buildCheckoutCard() {
        JPanel card = makeCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Card title
        JLabel title = new JLabel("CHECKOUT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(C_MUTED);
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(14));

        // Product selector label
        JLabel selLbl = new JLabel("Select Product");
        selLbl.setFont(F_BOLD);
        selLbl.setForeground(C_TEXT);
        selLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(selLbl);
        card.add(Box.createVerticalStrut(6));

        // JComboBox populated from StoreData.productNames[] (String array)
        productCombo = new JComboBox<>(StoreData.productNames);
        productCombo.setFont(F_MONO);
        productCombo.setForeground(C_TEXT);
        productCombo.setBackground(Color.WHITE);
        productCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        productCombo.setAlignmentX(LEFT_ALIGNMENT);
        card.add(productCombo);
        card.add(Box.createVerticalStrut(16));

        // Quantity label
        JLabel qtyLbl = new JLabel("Quantity");
        qtyLbl.setFont(F_BOLD);
        qtyLbl.setForeground(C_TEXT);
        qtyLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(qtyLbl);
        card.add(Box.createVerticalStrut(6));

        qtyField = new JTextField("1");
        qtyField.setFont(F_MONO);
        qtyField.setForeground(C_TEXT);
        qtyField.setBackground(Color.WHITE);
        qtyField.setCaretColor(C_BLUE);
        qtyField.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(7, 10, 7, 10)
        ));
        qtyField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        qtyField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(qtyField);
        card.add(Box.createVerticalStrut(20));

        // Divider
        card.add(makeSep());
        card.add(Box.createVerticalStrut(14));

        // Cost summary heading
        JLabel sumLbl = new JLabel("COST SUMMARY");
        sumLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        sumLbl.setForeground(C_MUTED);
        sumLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(sumLbl);
        card.add(Box.createVerticalStrut(12));

        // Key-value rows — returns the value label for later updates
        lblUnitPrice = addValueRow(card, "Unit Price :");
        lblSubtotal  = addValueRow(card, "Subtotal   :");
        lblTotal     = addValueRow(card, "TOTAL      :");
        lblTotal.setFont(new Font("Consolas", Font.BOLD, 20));
        lblTotal.setForeground(C_BLUE);

        card.add(Box.createVerticalStrut(22));
        card.add(makeSep());
        card.add(Box.createVerticalStrut(16));

        // Action buttons
        btnCompute = makeActionBtn("Compute Total",    C_BLUE,  Color.WHITE);
        btnBuy     = makeActionBtn("Confirm Purchase", C_GREEN, Color.WHITE);
        btnClear   = makeActionBtn("Clear",            new Color(226, 232, 240), C_TEXT);

        card.add(btnCompute); card.add(Box.createVerticalStrut(8));
        card.add(btnBuy);     card.add(Box.createVerticalStrut(6));
        card.add(btnClear);
        card.add(Box.createVerticalGlue());

        return card;
    }

    // ── STATUS BAR ────────────────────────────────────────────────────────────
    private JPanel buildStatus() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(241, 245, 249));
        bar.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, C_BORDER),
            new EmptyBorder(7, 18, 7, 18)
        ));
        statusBar = new JLabel("Ready — select a product to begin.");
        statusBar.setFont(F_SMALL);
        statusBar.setForeground(C_MUTED);
        bar.add(statusBar, BorderLayout.WEST);
        return bar;
    }

    // =========================================================================
    // LISTENERS
    // =========================================================================
    private void wireListeners() {

        // Combo → sync table row selection
        productCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                int idx = productCombo.getSelectedIndex();
                productTable.setRowSelectionInterval(idx, idx);
                resetLabels();
            }
        });

        btnCompute.addActionListener(e -> handleCompute());
        btnBuy    .addActionListener(e -> handlePurchase());
        btnClear  .addActionListener(e -> clearForm());

        btnViewLogs.addActionListener(e -> {
            if (logsFrame != null) { logsFrame.refreshTable(); logsFrame.setVisible(true); }
            setVisible(false);
        });

        btnViewInventory.addActionListener(e -> {
            if (inventoryFrame != null) { inventoryFrame.refreshTable(); inventoryFrame.setVisible(true); }
            setVisible(false);
        });
    }

    // =========================================================================
    // CORE LOGIC
    // =========================================================================

    /**
     * COMPUTE: reads productPrices[idx] (double[]) and qty, shows cost preview.
     * Does NOT modify any array.
     */
    private void handleCompute() {
        int qty = parseQty();
        if (qty < 0) return;

        int    idx   = productCombo.getSelectedIndex();
        double price = StoreData.productPrices[idx];   // read from double[]
        double sub   = price * qty;

        lblUnitPrice.setText(String.format("P %.2f", price));
        lblSubtotal .setText(String.format("P %.2f", sub));
        lblTotal    .setText(String.format("P %.2f", sub));

        setStatus("Preview: " + qty + " x " + StoreData.productNames[idx]
                + " = P" + String.format("%.2f", sub));
    }

    /**
     * PURCHASE:
     *  1. Validate qty > 0 and qty <= productStock[idx]
     *  2. Deduct:  productStock[idx] -= qty
     *  3. Record:  txnProductName[txnCount] = name
     *              txnQuantity   [txnCount] = qty
     *              txnTotal      [txnCount] = total
     *              txnCount++
     *  4. Show confirmation, refresh table, clear form.
     */
    private void handlePurchase() {
        int qty = parseQty();
        if (qty < 0) return;

        int    idx   = productCombo.getSelectedIndex();
        String name  = StoreData.productNames[idx];    // String[]
        double price = StoreData.productPrices[idx];   // double[]
        double total = price * qty;

        // Validate: check stock from int[]
        if (qty > StoreData.productStock[idx]) {
            JOptionPane.showMessageDialog(this,
                "Not enough stock for \"" + name + "\".\n\n"
                + "  Requested : " + qty + " units\n"
                + "  Available : " + StoreData.productStock[idx] + " units",
                "Insufficient Stock", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate: log capacity
        if (StoreData.txnCount >= StoreData.MAX_TRANSACTIONS) {
            JOptionPane.showMessageDialog(this,
                "Transaction log is full. Cannot record more purchases.",
                "Log Full", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Deduct from inventory array
        StoreData.productStock[idx] -= qty;

        // Write to log arrays at current txnCount index
        StoreData.txnProductName[StoreData.txnCount] = name;
        StoreData.txnQuantity   [StoreData.txnCount] = qty;
        StoreData.txnTotal      [StoreData.txnCount] = total;
        StoreData.txnCount++;  // advance index counter

        // Refresh product table to show updated stock
        refreshProductTable();

        // Confirmation dialog
        JOptionPane.showMessageDialog(this,
            "Purchase Successful!\n\n"
            + "  Product     : " + name + "\n"
            + "  Quantity    : " + qty + "\n"
            + "  Unit Price  : P" + String.format("%.2f", price) + "\n"
            + "  Total Paid  : P" + String.format("%.2f", total) + "\n\n"
            + "  Remaining Stock: " + StoreData.productStock[idx] + " units",
            "Purchase Complete", JOptionPane.INFORMATION_MESSAGE);

        setStatus("TXN #" + StoreData.txnCount + " recorded — " + name + " x" + qty);
        clearForm();
    }

    /**
     * Parse quantity field. Returns value if valid (> 0 integer), else -1 + shows error.
     */
    private int parseQty() {
        String raw = qtyField.getText().trim();
        int qty;
        try {
            qty = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "\"" + raw + "\" is not a valid quantity.\nPlease enter a whole number (e.g. 1, 5, 10).",
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
            qtyField.selectAll();
            qtyField.requestFocus();
            return -1;
        }
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this,
                "Quantity must be greater than zero.",
                "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
            qtyField.selectAll();
            qtyField.requestFocus();
            return -1;
        }
        return qty;
    }

    // =========================================================================
    // TABLE REFRESH
    // =========================================================================
    /**
     * Rebuilds the product JTable from StoreData arrays.
     * Called on startup and after every purchase.
     */
    public void refreshProductTable() {
        tableModel.setRowCount(0);
        for (int i = 0; i < StoreData.PRODUCT_COUNT; i++) {
            tableModel.addRow(new Object[]{
                i + 1,
                StoreData.productNames[i],                           // String[]
                String.format("P %.2f", StoreData.productPrices[i]), // double[]
                StoreData.productStock[i]                             // int[]
            });
        }
    }

    // =========================================================================
    // UI HELPERS
    // =========================================================================

    /** White card panel */
    private JPanel makeCard() {
        JPanel p = new JPanel();
        p.setBackground(C_CARD);
        p.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(18, 18, 18, 18)
        ));
        return p;
    }

    /** Horizontal separator */
    private JSeparator makeSep() {
        JSeparator s = new JSeparator();
        s.setForeground(C_BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        s.setAlignmentX(LEFT_ALIGNMENT);
        return s;
    }

    /**
     * Adds a label + value row to the panel.
     * Returns the VALUE JLabel so callers can call setText() to update it.
     */
    private JLabel addValueRow(JPanel parent, String key) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        row.setAlignmentX(LEFT_ALIGNMENT);

        JLabel kLbl = new JLabel(key);
        kLbl.setFont(F_LABEL);
        kLbl.setForeground(C_MUTED);

        JLabel vLbl = new JLabel("—");
        vLbl.setFont(F_VALUE);
        vLbl.setForeground(C_TEXT);

        row.add(kLbl, BorderLayout.WEST);
        row.add(vLbl, BorderLayout.EAST);
        parent.add(row);
        parent.add(Box.createVerticalStrut(6));
        return vLbl;
    }

    /**
     * Full-width action button with guaranteed visible text.
     * Uses UIManager override to bypass system L&F color stripping.
     */
    private JButton makeActionBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                // Fill background manually so L&F cannot override it
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()  ? bg.darker() :
                            getModel().isRollover() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setText(text);
        b.setFont(F_BTN);
        b.setForeground(fg);
        b.setBackground(bg);
        b.setOpaque(false);           // let our paintComponent handle the fill
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.CENTER);
        return b;
    }

    /**
     * Header navigation button — custom paint ensures text is always visible
     * regardless of the system look-and-feel.
     */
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
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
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

    private void resetLabels() {
        lblUnitPrice.setText("—");
        lblSubtotal .setText("—");
        lblTotal    .setText("—");
    }

    private void clearForm() {
        qtyField.setText("1");
        resetLabels();
    }

    private void setStatus(String msg) {
        statusBar.setText(msg);
        statusBar.setForeground(C_TEXT);
        new Timer(4000, e -> {
            statusBar.setText("Ready — select a product to begin.");
            statusBar.setForeground(C_MUTED);
        }) {{ setRepeats(false); start(); }};
    }
}