package view;

import app.CommentsModule;
import data_access.FileCommentDataAccessObject;
import entity.CommentVisibility;
import interface_adapter.comments.PaperDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class CommentsPaperNavigationTest {
    @TempDir Path directory;
    private static final PaperDetails FIRST = new PaperDetails("https://example.org/first", "First paper", "First abstract");
    private static final PaperDetails SECOND = new PaperDetails("https://example.org/second", "Second paper", "Second abstract");
    private final AtomicReference<String> user = new AtomicReference<>("Alice");
    private final AtomicBoolean confirm = new AtomicBoolean(true);
    private final AtomicInteger prompts = new AtomicInteger();
    private FileCommentDataAccessObject comments;
    private CommentsView view;

    private void setup() {
        comments = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        view = CommentsModule.create(comments, user::get, List.of(), message -> {
            prompts.incrementAndGet();
            return confirm.get();
        });
    }

    @Test
    void signedInUserCanOpenActualPaperAndRevisitItsSavedComments() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            setup();
            assertFalse(view.openPaper(FIRST));
            assertEquals(0, choices().getItemCount());
            view.sessionChanged("Alice");
            assertTrue(view.openPaper(FIRST));
            assertEquals("First abstract", ((JTextArea) find("comments.abstract")).getText());
            editor().setText("A note attached to the actual result.");
            button("add").doClick();
            assertEquals(1, comments.findByPaper(FIRST.getId()).size());

            assertTrue(view.openPaper(SECOND));
            assertEquals(0, rows().getModel().getSize());
            assertEquals("", editor().getText());
            assertTrue(view.openPaper(FIRST));
            assertEquals(1, rows().getModel().getSize());
            assertEquals(2, choices().getItemCount());
            assertTrue(comments.findByPaper(SECOND.getId()).isEmpty());
        });
    }

    @Test
    void cancelledNavigationDoesNotChangeChoicesSelectionOrUnsavedDraft() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            setup();
            view.sessionChanged("Alice");
            assertTrue(view.openPaper(FIRST));
            editor().setText("Keep this draft.");
            confirm.set(false);
            assertFalse(view.openPaper(SECOND));
            assertEquals(1, prompts.get());
            assertEquals(1, choices().getItemCount());
            assertSame(FIRST, choices().getSelectedItem());
            assertEquals("Keep this draft.", editor().getText());

            confirm.set(true);
            assertTrue(view.openPaper(SECOND));
            assertEquals(2, choices().getItemCount());
            assertSame(SECOND, choices().getSelectedItem());
            assertEquals("", editor().getText());
        });
    }

    @Test
    void samePaperRefreshesMetadataWithoutDuplicatingItOrDiscardingDraft() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            setup();
            view.sessionChanged("Alice");
            view.openPaper(FIRST);
            editor().setText("An ongoing draft.");
            confirm.set(false);
            PaperDetails revised = new PaperDetails(FIRST.getId(), "Updated title", "Updated abstract");
            assertTrue(view.openPaper(revised));
            assertEquals(0, prompts.get());
            assertEquals(1, choices().getItemCount());
            assertSame(revised, choices().getSelectedItem());
            assertEquals("Updated abstract", ((JTextArea) find("comments.abstract")).getText());
            assertEquals("An ongoing draft.", editor().getText());
            button("add").doClick();
            assertEquals("An ongoing draft.", comments.findByPaper(FIRST.getId()).get(0).getText());
        });
    }

    @Test
    void sessionResetClearsVisibleContextAndDraftWithoutDeletingStoredComments() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            setup();
            view.sessionChanged("Alice");
            view.openPaper(FIRST);
            editor().setText("Saved private note.");
            button("add").doClick();
            ((JComboBox<?>) find("comments.visibility")).setSelectedItem(CommentVisibility.SHARED);
            editor().setText("Unsaved shared draft.");
            confirm.set(false);
            view.clearPaperChoices();
            assertEquals(0, prompts.get());
            assertEquals(0, choices().getItemCount());
            assertEquals(0, rows().getModel().getSize());
            assertEquals("", editor().getText());
            assertFalse(editor().isEditable());
            assertFalse(button("add").isEnabled());
            assertEquals(CommentVisibility.PRIVATE,
                    ((JComboBox<?>) find("comments.visibility")).getSelectedItem());
            assertEquals(1, comments.findByPaper(FIRST.getId()).size());

            user.set(null);
            view.sessionChanged(null);
            assertFalse(view.openPaper(FIRST));
            user.set("Bob");
            view.sessionChanged("Bob");
            assertTrue(view.openPaper(FIRST));
            assertEquals(0, rows().getModel().getSize());
        });
    }

    private JComboBox<?> choices() { return (JComboBox<?>) find("comments.paper"); }
    private JTextArea editor() { return (JTextArea) find("comments.text"); }
    private JList<?> rows() { return (JList<?>) find("comments.list"); }
    private JButton button(String name) { return (JButton) find("comments." + name); }
    private Component find(String name) {
        Component found = find(view, name);
        assertNotNull(found, name);
        return found;
    }
    private static Component find(Component component, String name) {
        if (name.equals(component.getName())) { return component; }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                Component found = find(child, name);
                if (found != null) { return found; }
            }
        }
        return null;
    }
}
