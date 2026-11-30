package app;

import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class DemoRelatedPapersNavigatorTest {
    @Test
    void examplesUseExactIdsAndCanBelongToMoreThanOneGene() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DemoRelatedPapersNavigator navigator = new DemoRelatedPapersNavigator(() -> "Alice");
            JPanel a = navigator.buildPreview("DEMO-A", "Gene A");
            JPanel b = navigator.buildPreview("DEMO-B", "Deliberately different label");
            assertEquals(2, rows(a).getModel().getSize());
            assertEquals(1, rows(b).getModel().getSize());
            assertEquals(details(a).getText(), details(b).getText(), "The same example belongs to A and B");
            assertEquals(0, rows(navigator.buildPreview("DEMO-F", "Gene A")).getModel().getSize());
            assertEquals(0, rows(navigator.buildPreview("demo-a", "Gene A")).getModel().getSize());
            assertEquals(0, rows(navigator.buildPreview(null, null)).getModel().getSize());
            rows(a).setSelectedIndex(1);
            assertTrue(details(a).getText().contains("Example paper 02"));
        });
    }

    @Test
    void previewLabelsFictionalDataAndRendersExternalGeneLabelsAsPlainText() throws Exception {
        AtomicReference<JPanel> root = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            DemoRelatedPapersNavigator navigator = new DemoRelatedPapersNavigator(() -> null);
            JPanel markup = navigator.buildPreview("DEMO-A", "<html><b>Gene A</b></html>");
            JTextArea gene = (JTextArea) find(markup, "relatedPapers.gene");
            assertTrue(gene.getText().startsWith("<html><b>Gene A</b></html>"));
            JTextArea notice = (JTextArea) find(markup, "relatedPapers.notice");
            assertTrue(notice.getText().contains("Fictional papers; this is not your saved library."));
            navigator.openForGene("DEMO-A", "Gene A"); // A signed-out session never opens a window.
            root.set(navigator.buildPreview("DEMO-A", "Gene A"));
        });
        BufferedImage image = new BufferedImage(740, 480, BufferedImage.TYPE_INT_RGB);
        SwingUtilities.invokeAndWait(() -> {
            root.get().setSize(740, 480);
            layout(root.get());
            Graphics2D graphics = image.createGraphics();
            root.get().printAll(graphics);
            graphics.dispose();
        });
        Path folder = Path.of("target", "graph-previews");
        Files.createDirectories(folder);
        ImageIO.write(image, "png", folder.resolve("related-papers-demo.png").toFile());
    }

    private static JList<?> rows(JPanel panel) { return (JList<?>) find(panel, "relatedPapers.list"); }
    private static JTextArea details(JPanel panel) { return (JTextArea) find(panel, "relatedPapers.details"); }
    private static Component find(Component parent, String name) {
        if (name.equals(parent.getName())) { return parent; }
        if (parent instanceof Container) {
            for (Component child : ((Container) parent).getComponents()) {
                Component found = find(child, name);
                if (found != null) { return found; }
            }
        }
        return null;
    }
    private static void layout(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) {
            if (child instanceof Container) { layout((Container) child); }
        }
    }
}
