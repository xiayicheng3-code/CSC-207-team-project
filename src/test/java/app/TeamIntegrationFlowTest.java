package app;

import data_access.FileCommentDataAccessObject;
import data_access.FileUserDataAccessObject;
import entity.CommentVisibility;
import entity.SearchedPaper;
import entity.User;
import interface_adapter.search_paper.SearchPaperController;
import interface_adapter.search_paper.SearchPaperPresenter;
import interface_adapter.search_paper.SearchPaperState;
import interface_adapter.search_paper.SearchPaperViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.AccountTestData;
import use_case.search_paper.SearchPaperInteractor;
import view.SearchPaperView;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises actual account, search, and comments layers with deterministic paper sources. */
class TeamIntegrationFlowTest {
    private static final String PAPER_A = "https://example.org/paper-a";
    private static final String PAPER_B = "https://example.org/paper-b";
    private static final String ABSTRACT_A = "A long abstract supplied by a search result. "
            + "This fixture checks that the full abstract can be read without hiding the comment editor. ".repeat(25).trim();
    @TempDir Path directory;
    private JPanel root;
    private final List<SearchPaperViewModel> searchModels = new ArrayList<>();

    @Test
    void searchResultsOpenPersistentCommentsAndLogoutIsolatesTheNextSession() throws Exception {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        for (String name : List.of("Alice", "Bob")) {
            users.save(new User(name, AccountTestData.PASSWORDS.hash("example-password")));
        }
        Path commentsFile = directory.resolve("comments.json");
        FileCommentDataAccessObject comments = new FileCommentDataAccessObject(commentsFile);
        ui(() -> root = new AccountAppBuilder(users, AccountTestData.PASSWORDS, comments,
                null, null, null, this::searchModule).buildPanel());

        login("Alice");
        ui(() -> {
            assertEquals(0, ((JComboBox<?>) find("comments.paper")).getItemCount());
            assertFalse(((JButton) find("comments.add")).isEnabled());
        });
        search();
        snapshot("search-results");
        click("search.comments");
        ui(() -> {
            assertEquals(find("comments.panel"), tabs().getSelectedComponent());
            assertEquals(ABSTRACT_A, ((JTextComponent) find("comments.abstract")).getText());
        });
        write("comments.text", "Alice's private note for paper A.");
        click("comments.add");
        assertEquals(1, comments.findByPaper(PAPER_A).size());
        snapshot("paper-comments");
        ui(() -> {
            JScrollPane abstractScroll = (JScrollPane) find("comments.abstractScroll");
            assertTrue(abstractScroll.getVerticalScrollBar().isVisible());
            assertTrue(find("comments.text").getHeight() > 0);
        });

        // A second result must not inherit the first paper's comments.
        ui(() -> {
            tabs().setSelectedIndex(0);
            ((JTable) find("search.table")).setRowSelectionInterval(1, 1);
        });
        click("search.comments");
        ui(() -> {
            assertEquals("Abstract B", ((JTextComponent) find("comments.abstract")).getText());
            assertEquals(0, list().getModel().getSize());
            tabs().setSelectedIndex(0);
            ((JTable) find("search.table")).setRowSelectionInterval(0, 0);
        });
        click("search.comments");
        ui(() -> assertEquals(1, list().getModel().getSize()));
        mode(CommentVisibility.SHARED);
        write("comments.text", "A shared note for paper A.");
        click("comments.add");
        SearchPaperViewModel oldSearch = searchModels.get(0);
        SearchPaperState oldResults = new SearchPaperState(oldSearch.getState());
        click("session.logout");
        assertNull(users.getCurrentUsername());
        ui(() -> {
            assertEquals(0, ((JComboBox<?>) find("comments.paper")).getItemCount());
            assertEquals(0, list().getModel().getSize());
            assertEquals("", ((JTextComponent) find("comments.text")).getText());
        });

        login("Bob");
        // An old worker finishing after logout updates only its detached search module.
        ui(() -> {
            oldSearch.setState(oldResults);
            oldSearch.firePropertyChanged();
            assertEquals(0, ((JTable) find("search.table")).getRowCount());
            assertEquals(0, ((JComboBox<?>) find("comments.paper")).getItemCount());
        });
        search();
        click("search.comments");
        ui(() -> assertEquals(0, list().getModel().getSize()));
        mode(CommentVisibility.SHARED);
        ui(() -> {
            assertEquals(1, list().getModel().getSize());
            list().setSelectedIndex(0);
            assertFalse(((JButton) find("comments.edit")).isEnabled());
            assertFalse(((JButton) find("comments.delete")).isEnabled());
        });
        click("session.logout");
        FileCommentDataAccessObject reloaded = new FileCommentDataAccessObject(commentsFile);
        assertEquals(2, reloaded.findByPaper(PAPER_A).size());
        assertTrue(reloaded.findByPaper(PAPER_B).isEmpty());
    }

    private SearchPaperView searchModule() {
        SearchPaperViewModel model = new SearchPaperViewModel();
        searchModels.add(model);
        SearchPaperInteractor search = new SearchPaperInteractor(new SearchPaperPresenter(model),
                List.of((query, count) -> new ArrayList<>(List.of(
                        paper("Paper A", ABSTRACT_A, PAPER_A), paper("Paper B", "Abstract B", PAPER_B)))));
        SearchPaperView view = new SearchPaperView(model, new SearchPaperController(search));
        view.setAsyncExecution(false);
        return view;
    }

    private SearchedPaper paper(String title, String abstractText, String url) {
        return new SearchedPaper("", title, "Test author", abstractText, new ArrayList<>(), url);
    }

    private void login(String name) throws Exception {
        write("login.username", name);
        write("login.password", "example-password");
        click("login.submit");
        await(() -> find("screen.session").isVisible()
                && findOrNull(root, "search.table") != null);
    }

    private void search() throws Exception {
        ui(() -> tabs().setSelectedIndex(0));
        write("search.query", "paper");
        click("search.button");
        ui(() -> assertEquals(2, ((JTable) find("search.table")).getRowCount()));
    }

    private JTabbedPane tabs() { return (JTabbedPane) find("workspace.tabs"); }
    private JList<?> list() { return (JList<?>) find("comments.list"); }
    private void mode(CommentVisibility value) throws Exception {
        ui(() -> ((JComboBox<?>) find("comments.visibility")).setSelectedItem(value));
    }
    private void write(String name, String value) throws Exception {
        ui(() -> ((JTextComponent) find(name)).setText(value));
    }
    private void click(String name) throws Exception {
        await(() -> ((JButton) find(name)).isEnabled());
        ui(() -> ((JButton) find(name)).doClick());
    }
    private void await(BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + 10_000_000_000L;
        while (System.nanoTime() < deadline) {
            AtomicBoolean ready = new AtomicBoolean();
            ui(() -> ready.set(condition.getAsBoolean()));
            if (ready.get()) { return; }
            Thread.sleep(20);
        }
        fail("Integrated workspace did not update.");
    }
    private Component find(String name) {
        Component component = findOrNull(root, name);
        assertNotNull(component, name);
        return component;
    }
    private Component findOrNull(Component parent, String name) {
        if (name.equals(parent.getName())) { return parent; }
        if (parent instanceof Container) {
            for (Component child : ((Container) parent).getComponents()) {
                Component found = findOrNull(child, name);
                if (found != null) { return found; }
            }
        }
        return null;
    }
    private void ui(Runnable action) throws Exception { SwingUtilities.invokeAndWait(action); }
    private void layout(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container) { layout((Container) child); }
        }
    }
    private void snapshot(String name) throws Exception {
        BufferedImage image = new BufferedImage(1120, 820, BufferedImage.TYPE_INT_RGB);
        ui(() -> {
            root.setSize(1120, 820);
            layout(root);
            Graphics2D graphics = image.createGraphics();
            root.printAll(graphics);
            graphics.dispose();
        });
        Path output = Path.of("target", "integration-previews");
        Files.createDirectories(output);
        ImageIO.write(image, "png", output.resolve(name + ".png").toFile());
    }
}
