package app;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Standalone entry point that launches the gene management workspace in a demo window.
 */
public class GeneManagementDemo {

    /**
     * Launches the standalone gene management demo application on the Swing event dispatch thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            Path dataDirectory = Path.of(
                    System.getProperty("user.home"),
                    ".csc207-gene-demo");
            GeneWorkspace workspace = GeneWorkspace.forDemo(dataDirectory);
            JFrame frame = new JFrame("Gene Management");

            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent event) {
                    workspace.sessionChanged(null);
                }
            });
            frame.setContentPane(workspace);
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
