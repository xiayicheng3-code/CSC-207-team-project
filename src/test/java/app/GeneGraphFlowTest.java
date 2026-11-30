package app;

import data_access.DemoGeneGraphDataAccessObject;
import data_access.FileCommentDataAccessObject;
import data_access.FileGeneGraphCache;
import data_access.FileUserDataAccessObject;
import data_access.GeneDataAccessObject;
import data_access.GeneInteractionDataAccessObject;
import data_access.TeamGeneGraphDataAccessObject;
import entity.Gene;
import entity.GeneGraph;
import entity.GeneInteraction;
import entity.User;
import interface_adapter.visualize_genes.GeneGraphViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.AccountTestData;
import use_case.visualize_genes.GeneGraphCacheInterface;
import use_case.visualize_genes.GeneGraphDataAccessInterface;
import use_case.visualize_genes.GeneGraphStorageException;
import view.GeneGraphView;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import static org.junit.jupiter.api.Assertions.*;

/** Exercises graph navigation, session isolation, and honest cache/error presentation. */
class GeneGraphFlowTest {
    @TempDir Path directory;
    private JPanel root;

    @Test
    void teammateDaoPreservesParallelLabelsAndDirectionWhenAGeneIsReplacedById() throws Exception {
        GeneDataAccessObject genes = new GeneDataAccessObject();
        Gene left = new Gene("left", "Original gene", Set.of());
        Gene right = new Gene("right", "Other gene", Set.of());
        genes.save(left);
        genes.save(right);
        GeneInteractionDataAccessObject relationships = new GeneInteractionDataAccessObject();
        relationships.save(new GeneInteraction("one", left, right, "First relationship", true, ""));
        relationships.save(new GeneInteraction("two", left, right, "Second relationship", false, ""));
        TeamGeneGraphDataAccessObject source = new TeamGeneGraphDataAccessObject(
                username -> genes.getAllGenes(), username -> relationships.getAllInteractions());
        FileGeneGraphCache cache = new FileGeneGraphCache(directory.resolve("team-graph.json"));
        ui(() -> {
            GeneGraphView graph = GeneGraphModule.create(source, cache, () -> "Alice");
            root = graph;
            graph.sessionChanged("Alice");
            graph.activate();
        });
        GeneGraph before = cache.load("Alice");
        genes.save(new Gene(left.getId(), "Renamed gene", Set.of()));
        click("graph.refresh");
        ui(() -> {
            for (int i = 0; i < selector().getItemCount(); i++) {
                GeneGraphViewModel.Node node = (GeneGraphViewModel.Node) selector().getItemAt(i);
                if (node.getId().equals("left")) { selector().setSelectedItem(node); break; }
            }
            assertTrue(text("graph.details").contains("Renamed gene → Other gene\nFirst relationship"));
            assertTrue(text("graph.details").contains("Renamed gene — Other gene\nSecond relationship"));
        });
        GeneGraph after = cache.load("Alice");
        assertEquals(2, after.getNodes().size());
        assertEquals(2, after.getEdges().size());
        for (GeneGraph.Edge edge : after.getEdges()) {
            assertEquals("left", edge.getSourceId());
            assertEquals("right", edge.getTargetId());
            assertEquals(edge.getLabel().equals("First relationship") ? "one" : "two", edge.getId());
            assertEquals(edge.getId().equals("one"), edge.isDirected());
        }
        assertTrue(before.getNodes().stream().anyMatch(node -> node.getId().equals("left")
                && node.getLabel().equals("Original gene")), "Earlier snapshots must remain unchanged.");
        assertEquals("Original gene", left.getName(), "Visualization must not rewrite source entities.");
    }

    @Test
    void graphTabLoadsCurrentAccountAndLogoutClearsItsSelectionAndDetails() throws Exception {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        users.save(new User("Alice", AccountTestData.PASSWORDS.hash("example-password")));
        users.save(new User("Bob", AccountTestData.PASSWORDS.hash("example-password")));
        FileCommentDataAccessObject comments = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        FileGeneGraphCache cache = new FileGeneGraphCache(directory.resolve("graph.json"));
        GeneGraphDataAccessInterface source = username -> "Alice".equals(username)
                ? new DemoGeneGraphDataAccessObject().loadForUser(username) : singleGene("Bob's gene");
        AtomicReference<List<String>> paperRequest = new AtomicReference<>();
        ui(() -> root = new AccountAppBuilder(users, AccountTestData.PASSWORDS, comments, source, cache,
                (id, name) -> paperRequest.set(List.of(users.getCurrentUsername(), id, name))).buildPanel());

        login("Alice");
        AtomicReference<Color> commentWorkspaceBackground = new AtomicReference<>();
        AtomicReference<Object> commentTabsUI = new AtomicReference<>();
        AtomicReference<Color> commentUsernameColor = new AtomicReference<>();
        ui(() -> {
            ((JTextComponent) find("comments.text")).setText("An unfinished paper note.");
            commentWorkspaceBackground.set(find("screen.session").getBackground());
            commentTabsUI.set(((JTabbedPane) find("workspace.tabs")).getUI());
            commentUsernameColor.set(find("session.username").getForeground());
        });
        assertNull(cache.load("Alice"), "Loading comments should not load the unopened graph tab.");
        openGraphTab();
        ui(() -> {
            assertEquals("6 genes · 5 relationships", label("graph.count"));
            assertNull(selector().getSelectedItem());
            assertFalse(find("graph.detailCard").isVisible());
            assertFalse(((JButton) find("graph.relatedPapers")).isEnabled());
            assertNotSame(commentTabsUI.get(), ((JTabbedPane) find("workspace.tabs")).getUI());
        });
        snapshot("workspace-graph-overview");
        ui(() -> {
            selector().setSelectedIndex(0);
            assertTrue(text("graph.details").contains("DEMO-A"));
            assertTrue(text("graph.details").contains("Gene B"));
            assertTrue(find("graph.detailCard").isVisible());
        });
        assertEquals(6, cache.load("Alice").getNodes().size());
        click("graph.relatedPapers");
        assertEquals(List.of("Alice", "DEMO-A", "Gene A"), paperRequest.get());
        snapshot("workspace-graph");
        click("graph.closeDetails");
        ui(() -> {
            assertNull(selector().getSelectedItem());
            assertFalse(find("graph.detailCard").isVisible());
            assertFalse(text("graph.details").contains("DEMO-A"));
            assertFalse(((JButton) find("graph.relatedPapers")).isEnabled());
            JTabbedPane tabs = (JTabbedPane) find("workspace.tabs");
            tabs.setSelectedIndex(tabs.indexOfTab("Paper comments"));
        });
        // Theme installation waits until the tab-selection listeners have finished.
        ui(() -> {
            JTabbedPane tabs = (JTabbedPane) find("workspace.tabs");
            assertEquals("An unfinished paper note.", text("comments.text"));
            assertSame(commentTabsUI.get(), tabs.getUI());
            assertEquals(commentWorkspaceBackground.get(), find("screen.session").getBackground());
            assertEquals(commentUsernameColor.get(), find("session.username").getForeground());
        });
        openGraphTab();
        ui(() -> selector().setSelectedIndex(0));
        click("session.logout");
        ui(() -> {
            assertEquals(0, selector().getItemCount());
            assertNull(selector().getSelectedItem());
            assertFalse(text("graph.details").contains("DEMO-A"));
            assertFalse(((JButton) find("graph.refresh")).isEnabled());
            assertFalse(((JButton) find("graph.relatedPapers")).isEnabled());
        });
        assertNull(users.getCurrentUsername());

        login("Bob");
        ui(() -> assertEquals(0, ((JTabbedPane) find("workspace.tabs")).getSelectedIndex()));
        openGraphTab();
        ui(() -> {
            assertEquals(1, selector().getItemCount());
            selector().setSelectedIndex(0);
            assertTrue(text("graph.details").contains("Bob's gene"));
            assertFalse(text("graph.details").contains("DEMO-A"));
            assertTrue(text("graph.details").contains("No recorded connections."));
        });
        assertEquals(6, cache.load("Alice").getNodes().size());
        assertEquals("Bob's gene", cache.load("Bob").getNodes().get(0).getLabel());
        click("graph.relatedPapers");
        assertEquals(List.of("Bob", "test:single", "Bob's gene"), paperRequest.get());
    }

    @Test
    void failedRefreshWithoutCacheRemovesPreviouslyDisplayedGenes() throws Exception {
        AtomicBoolean failSource = new AtomicBoolean();
        GeneGraphDataAccessInterface source = username -> {
            if (failSource.get()) { throw new GeneGraphStorageException("Unavailable", null); }
            return singleGene("A previously visible gene");
        };
        GeneGraphCacheInterface unavailableCache = new GeneGraphCacheInterface() {
            public void save(String username, GeneGraph graph) { }
            public GeneGraph load(String username) { return null; }
        };
        ui(() -> {
            GeneGraphView graph = GeneGraphModule.create(source, unavailableCache, () -> "Alice");
            root = graph;
            graph.sessionChanged("Alice");
            graph.activate();
            selector().setSelectedIndex(0);
            assertTrue(text("graph.details").contains("A previously visible gene"));
        });
        failSource.set(true);
        click("graph.refresh");
        ui(() -> {
            assertEquals(0, selector().getItemCount());
            assertFalse(text("graph.details").contains("A previously visible gene"));
            assertTrue(text("graph.status").contains("no saved snapshot"));
            assertFalse(((JButton) find("graph.fit")).isEnabled());
            assertTrue(((JButton) find("graph.refresh")).isEnabled());
        });
    }

    @Test
    void cachedFallbackAfterReopeningIsLabeledAndNeverCrossesAccounts() throws Exception {
        Path cacheFile = directory.resolve("graph.json");
        new FileGeneGraphCache(cacheFile).save("Alice", singleGene("Alice's saved gene"));
        AtomicReference<String> currentUser = new AtomicReference<>("Alice");
        GeneGraphDataAccessInterface offline = username -> {
            throw new GeneGraphStorageException("Unavailable", null);
        };
        ui(() -> {
            GeneGraphView graph = GeneGraphModule.create(offline, new FileGeneGraphCache(cacheFile), currentUser::get);
            root = graph;
            graph.sessionChanged("Alice");
            graph.activate();
            assertEquals(1, selector().getItemCount());
            selector().setSelectedIndex(0);
            assertTrue(text("graph.details").contains("Alice's saved gene"));
            assertTrue(text("graph.status").contains("saved snapshot"));
            assertTrue(text("graph.status").contains("out of date"));

            currentUser.set("Bob");
            graph.sessionChanged("Bob");
            graph.activate();
            assertEquals(0, selector().getItemCount());
            assertFalse(text("graph.details").contains("Alice's saved gene"));
            assertTrue(text("graph.status").contains("no saved snapshot"));
        });
    }

    @Test
    void anEmptyLibraryIsAnEmptyGraphRatherThanAStorageFailure() throws Exception {
        GeneGraph empty = new GeneGraph("Empty gene collection", "No genes saved yet.", false, List.of(), List.of());
        ui(() -> {
            GeneGraphView graph = GeneGraphModule.create(username -> empty,
                    new FileGeneGraphCache(directory.resolve("empty.json")), () -> "Alice");
            root = graph;
            graph.sessionChanged("Alice");
            graph.activate();
            assertEquals("0 genes · 0 relationships", label("graph.count"));
            assertEquals(0, selector().getItemCount());
            assertFalse(selector().isEnabled());
            assertFalse(((JButton) find("graph.reset")).isEnabled());
            assertFalse(((JButton) find("graph.zoomIn")).isEnabled());
            assertTrue(((JButton) find("graph.refresh")).isEnabled());
            assertTrue(text("graph.status").startsWith("Graph loaded."));
        });
        snapshot("empty-graph");
    }

    private static GeneGraph singleGene(String label) {
        return new GeneGraph("Test collection", "A fictional test collection.", true,
                List.of(new GeneGraph.Node("test:single", label, "Test gene details.")), List.of());
    }

    private void login(String username) throws Exception {
        ui(() -> {
            ((JTextComponent) find("login.username")).setText(username);
            ((JTextComponent) find("login.password")).setText("example-password");
        });
        click("login.submit");
        await(() -> find("screen.session").isVisible()
                && ((JButton) find("comments.add")).isEnabled());
    }

    private void openGraphTab() throws Exception {
        ui(() -> {
            JTabbedPane tabs = (JTabbedPane) find("workspace.tabs");
            tabs.setSelectedIndex(tabs.indexOfTab("Gene graph"));
        });
    }

    private JComboBox<?> selector() { return (JComboBox<?>) find("graph.selection"); }
    private String text(String name) { return ((JTextComponent) find(name)).getText(); }
    private String label(String name) { return ((JLabel) find(name)).getText(); }

    private void click(String name) throws Exception {
        await(() -> ((JButton) find(name)).isEnabled());
        ui(() -> ((JButton) find(name)).doClick());
    }

    private void await(BooleanSupplier condition) throws Exception {
        long end = System.nanoTime() + 10_000_000_000L;
        while (System.nanoTime() < end) {
            AtomicBoolean done = new AtomicBoolean();
            ui(() -> done.set(condition.getAsBoolean()));
            if (done.get()) { return; }
            Thread.sleep(20);
        }
        fail("The account/graph screen did not update.");
    }

    private Component find(String name) {
        Component result = find(root, name);
        assertNotNull(result, name);
        return result;
    }

    private Component find(Component parent, String name) {
        if (name.equals(parent.getName())) { return parent; }
        if (parent instanceof Container) {
            for (Component child : ((Container) parent).getComponents()) {
                Component result = find(child, name);
                if (result != null) { return result; }
            }
        }
        return null;
    }

    private void ui(Runnable runnable) throws Exception { SwingUtilities.invokeAndWait(runnable); }

    private void layout(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container) { layout((Container) child); }
        }
    }

    private void snapshot(String name) throws Exception {
        BufferedImage image = new BufferedImage(850, 790, BufferedImage.TYPE_INT_RGB);
        ui(() -> {
            root.setSize(850, 790);
            layout(root);
        });
        // Let queued resize/validation events settle before capturing the rendered workspace.
        ui(() -> {
            layout(root);
            ((view.GeneGraphPanel) find("graph.canvas")).fitToView();
            Graphics2D graphics = image.createGraphics();
            root.printAll(graphics);
            graphics.dispose();
        });
        Path folder = Path.of("target", "graph-previews");
        Files.createDirectories(folder);
        ImageIO.write(image, "png", folder.resolve(name + ".png").toFile());
    }
}
