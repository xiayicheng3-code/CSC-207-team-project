package view;

import interface_adapter.visualize_genes.GeneGraphViewModel.Edge;
import interface_adapter.visualize_genes.GeneGraphViewModel.Node;
import org.junit.jupiter.api.Test;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class GeneGraphPanelTest {
    @Test
    void clickDragAndResetKeepTheSameGeneSelectable() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicReference<String> selected = new AtomicReference<>();
            GeneGraphPanel panel = graph(selected);
            Point before = findNode(panel, "Gene A (a)");
            mouse(panel, MouseEvent.MOUSE_PRESSED, before, MouseEvent.BUTTON1);
            assertEquals("a", selected.get());
            Point after = new Point(before.x + 60, before.y + 45);
            mouse(panel, MouseEvent.MOUSE_DRAGGED, after, MouseEvent.NOBUTTON);
            mouse(panel, MouseEvent.MOUSE_RELEASED, after, MouseEvent.BUTTON1);
            assertTrue(tooltip(panel, after).startsWith(" Gene A (a)"));
            panel.resetLayout();
            assertTrue(tooltip(panel, before).startsWith(" Gene A (a)"));
            mouse(panel, MouseEvent.MOUSE_PRESSED, new Point(2, 2), MouseEvent.BUTTON1);
            mouse(panel, MouseEvent.MOUSE_DRAGGED, new Point(42, 27), MouseEvent.NOBUTTON);
            mouse(panel, MouseEvent.MOUSE_RELEASED, new Point(42, 27), MouseEvent.BUTTON1);
            assertEquals("a", selected.get(), "Panning must preserve the selected gene");
            assertTrue(tooltip(panel, new Point(before.x + 40, before.y + 25)).startsWith(" Gene A (a)"));
            mouse(panel, MouseEvent.MOUSE_PRESSED, new Point(2, 2), MouseEvent.BUTTON1);
            assertEquals("a", selected.get(), "Background press does not deselect before a possible drag");
            mouse(panel, MouseEvent.MOUSE_RELEASED, new Point(2, 2), MouseEvent.BUTTON1);
            assertNull(selected.get());
        });
    }

    @Test
    void springSimulationSettlesWithinItsBudgetAndReheatsAfterADrag() {
        ForceDirectedLayout layout = new ForceDirectedLayout(
                List.of(new Node("a", "A", ""), new Node("b", "B", ""), new Node("c", "C", "")),
                List.of(new Edge("ab", "a", "b", "relation", false)));
        for (int tick = 0; tick < 601 && layout.isMoving(); tick++) { layout.step(); }
        assertFalse(layout.isMoving(), "Simulation must stop without an endless timer");
        assertTrue(Double.isFinite(layout.position("c").x));
        layout.move("a", new java.awt.geom.Point2D.Double(210, 130));
        layout.pin("a");
        layout.reheat();
        assertTrue(layout.isMoving());
        layout.step();
        assertEquals(210, layout.position("a").x, .0001, "The dragged node stays under the pointer");
        assertEquals(130, layout.position("a").y, .0001);
        layout.pin(null);
        for (int tick = 0; tick < 361 && layout.isMoving(); tick++) { layout.step(); }
        assertFalse(layout.isMoving());
    }

    @Test
    void loopsAndParallelArrowsRenderAfterZoomAndClearToAnEmptyGraph() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraphPanel panel = graph(new AtomicReference<>());
            panel.setSelectedNode("a");
            panel.zoom(1.3);
            panel.fitToView();
            BufferedImage image = new BufferedImage(480, 440, BufferedImage.TYPE_INT_RGB);
            Graphics2D painter = image.createGraphics();
            assertDoesNotThrow(() -> panel.printAll(painter));
            assertNotNull(findNode(panel, "Gene B (b)"));
            panel.setGraph(List.of(), List.of());
            assertNull(tooltip(panel, new Point(240, 220)));
            assertDoesNotThrow(() -> panel.printAll(painter));
            painter.dispose();
        });
    }

    private GeneGraphPanel graph(AtomicReference<String> selected) {
        GeneGraphPanel panel = new GeneGraphPanel(selected::set);
        panel.setSize(480, 440);
        panel.setGraph(List.of(new Node("a", "Gene A", "First fictional gene"),
                        new Node("b", "Gene B", "Second fictional gene")),
                List.of(new Edge("ab", "a", "b", "First relation", true),
                        new Edge("ba", "b", "a", "Return relation", true),
                        new Edge("aa", "a", "a", "Self relation", true)));
        return panel;
    }

    private Point findNode(GeneGraphPanel panel, String prefix) {
        for (int y = 0; y < panel.getHeight(); y += 4) {
            for (int x = 0; x < panel.getWidth(); x += 4) {
                Point point = new Point(x, y);
                String tip = tooltip(panel, point);
                if (tip != null && tip.startsWith(" " + prefix)) { return point; }
            }
        }
        throw new AssertionError("No visible selectable node: " + prefix);
    }

    private String tooltip(GeneGraphPanel panel, Point point) {
        return panel.getToolTipText(new MouseEvent(panel, MouseEvent.MOUSE_MOVED,
                1, 0, point.x, point.y, 0, false));
    }

    private void mouse(GeneGraphPanel panel, int event, Point point, int button) {
        panel.dispatchEvent(new MouseEvent(panel, event, 1, 0, point.x, point.y, 1, false, button));
    }
}
