import javax.swing.SwingUtilities;

/**
 * Main.java — Application Entry Point
 *
 * Creates all three JFrames, wires their cross-references, then shows Frame 1.
 * IMPORTANT: Uses SwingUtilities.invokeLater to run on the Event Dispatch Thread.
 * Does NOT set a system Look & Feel — keeping the default Java L&F ensures our
 * custom button painting is always respected (no OS override of colours).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // Build all three frames
            TransactionFrame     frame1 = new TransactionFrame();
            TransactionLogsFrame frame2 = new TransactionLogsFrame();
            InventoryFrame       frame3 = new InventoryFrame();

            // Wire cross-navigation so each frame can show/hide the others
            frame1.setLogsFrame(frame2);
            frame1.setInventoryFrame(frame3);

            frame2.setTransactionFrame(frame1);
            frame2.setInventoryFrame(frame3);

            frame3.setTransactionFrame(frame1);
            frame3.setLogsFrame(frame2);

            // Start on Frame 1; Frame 2 and 3 remain hidden until navigated to
            frame1.setVisible(true);
        });
    }
}