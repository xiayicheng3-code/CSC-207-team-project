package view;

import app.CommentsModule;
import data_access.FileCommentDataAccessObject;
import entity.CommentVisibility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class CommentsViewTest {
    @TempDir Path directory;
    private final AtomicReference<String> user = new AtomicReference<>("Alice");
    private final AtomicBoolean confirm = new AtomicBoolean(true);
    private CommentsView view;
    private FileCommentDataAccessObject comments;

    private void setup() throws Exception {
        comments = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        ui(() -> {
            view = CommentsModule.create(comments, user::get, CommentsModule.demoPapers(), message -> confirm.get());
            view.sessionChanged("Alice");
        });
    }

    @Test
    void addEditDeleteAndPaperIsolationWorkThroughTheButtons() throws Exception {
        setup();
        write("My first finding.");
        click("add");
        ui(() -> {
            assertEquals(1, rows().getModel().getSize());
            assertEquals("My first finding.", text().getText());
            assertTrue(button("edit").isEnabled());
        });
        write("A revised finding.");
        click("edit");
        assertEquals("A revised finding.", comments.findByPaper("demo:brca1").get(0).getText());
        snapshot("private-notes");
        paper(1);
        ui(() -> assertEquals(0, rows().getModel().getSize()));
        paper(0);
        ui(() -> rows().setSelectedIndex(0));
        confirm.set(false);
        click("delete");
        assertEquals(1, comments.findByPaper("demo:brca1").size());
        confirm.set(true);
        click("delete");
        assertTrue(comments.findByPaper("demo:brca1").isEmpty());
        assertTrue(new FileCommentDataAccessObject(directory.resolve("comments.json"))
                .findByPaper("demo:brca1").isEmpty());
    }

    @Test
    void twoUsersHaveSeparatePrivateNotesButCanReadSharedComments() throws Exception {
        setup();
        write("Alice's private note.");
        click("add");
        mode(CommentVisibility.SHARED);
        ui(() -> assertEquals(0, rows().getModel().getSize()));
        write("Alice's shared comment.");
        click("add");

        switchUser("Bob");
        ui(() -> assertEquals(0, rows().getModel().getSize()));
        write("Bob's private note.");
        click("add");
        mode(CommentVisibility.SHARED);
        ui(() -> {
            assertEquals(1, rows().getModel().getSize());
            rows().setSelectedIndex(0);
            assertFalse(button("edit").isEnabled());
            assertFalse(button("delete").isEnabled());
            assertFalse(text().isEditable());
            assertEquals("Alice's shared comment.", text().getText());
        });
        snapshot("shared-read-only");
        click("new");
        write("Bob's shared response.");
        click("add");
        ui(() -> assertEquals(2, rows().getModel().getSize()));
        snapshot("shared-comments");
        switchUser(null);
        ui(() -> {
            assertEquals(0, rows().getModel().getSize());
            assertEquals("", text().getText());
            assertFalse(button("add").isEnabled());
            assertFalse(button("delete").isEnabled());
        });
        switchUser("Alice");
        ui(() -> {
            assertEquals(1, rows().getModel().getSize());
            rows().setSelectedIndex(0);
            assertEquals("Alice's private note.", text().getText());
        });
    }

    @Test
    void cancellingAContextSwitchPreservesTheDraft() throws Exception {
        setup();
        write("An unsaved draft.");
        confirm.set(false);
        mode(CommentVisibility.SHARED);
        ui(() -> {
            assertEquals(CommentVisibility.PRIVATE, ((JComboBox<?>) find("comments.visibility")).getSelectedItem());
            assertEquals("An unsaved draft.", text().getText());
        });
        assertTrue(comments.findByPaper("demo:brca1").isEmpty());
        confirm.set(true);
        mode(CommentVisibility.SHARED);
        ui(() -> assertEquals("", text().getText()));
    }

    @Test
    void emptyInputReportsAnErrorWithoutCreatingAComment() throws Exception {
        setup();
        click("add");
        ui(() -> assertTrue(((JLabel) find("comments.status")).getText().contains("Write a comment")));
        assertTrue(comments.findByPaper("demo:brca1").isEmpty());
    }

    private void switchUser(String name) throws Exception {
        user.set(name);
        ui(() -> view.sessionChanged(name));
    }
    private void paper(int index) throws Exception {
        ui(() -> ((JComboBox<?>) find("comments.paper")).setSelectedIndex(index));
    }
    private void mode(CommentVisibility value) throws Exception {
        ui(() -> ((JComboBox<?>) find("comments.visibility")).setSelectedItem(value));
    }
    private void write(String value) throws Exception { ui(() -> text().setText(value)); }
    private void click(String name) throws Exception {
        ui(() -> {
            assertTrue(button(name).isEnabled(), name + " should be enabled");
            button(name).doClick();
        });
    }
    private JButton button(String name) { return (JButton) find("comments." + name); }
    private JTextArea text() { return (JTextArea) find("comments.text"); }
    private JList<?> rows() { return (JList<?>) find("comments.list"); }

    private Component find(String name) {
        Component result = find(view, name);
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
        BufferedImage image = new BufferedImage(800, 710, BufferedImage.TYPE_INT_RGB);
        ui(() -> {
            view.setSize(800, 710);
            layout(view);
            Graphics2D graphics = image.createGraphics();
            view.printAll(graphics);
            graphics.dispose();
        });
        Path folder = Path.of("target", "comment-previews");
        Files.createDirectories(folder);
        ImageIO.write(image, "png", folder.resolve(name + ".png").toFile());
    }
}
