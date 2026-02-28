/**
 * StoreData.java
 * Central data class. All fields are static so every frame shares the same arrays
 * without needing to pass objects between constructors.
 *
 * CONSTRAINT: Only fixed-size arrays used — no ArrayList, Vector, or Collections.
 */
public class StoreData {

    // ── Product arrays (index i is the same product across all three arrays) ──
    public static final int PRODUCT_COUNT = 4;

    public static final String[] productNames  = { "Rice", "Sugar", "Coffee", "Milk" };
    public static final double[] productPrices  = { 52.00,  62.00,  135.00,   78.00 };
    public static       int[]    productStock   = {    20,     20,      20,      20  };

    // ── Transaction log arrays (Frame 1 writes, Frame 2 reads) ───────────────
    public static final int MAX_TRANSACTIONS = 500;

    public static String[] txnProductName = new String[MAX_TRANSACTIONS];
    public static int[]    txnQuantity    = new int   [MAX_TRANSACTIONS];
    public static double[] txnTotal       = new double[MAX_TRANSACTIONS];

    /** Next available write index; also equals the number of completed transactions. */
    public static int txnCount = 0;

    // ── Threshold below which stock is flagged LOW ────────────────────────────
    public static final int LOW_STOCK_THRESHOLD = 3;
}