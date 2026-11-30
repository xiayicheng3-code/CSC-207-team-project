package app;

import data_access.FileCommentDataAccessObject;
import data_access.FileUserDataAccessObject;
import entity.CommentVisibility;
import entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.AccountTestData;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import static org.junit.jupiter.api.Assertions.*;

/** Verifies the actual login-to-comments wiring and logout cleanup together. */
class AccountCommentsFlowTest {
    @TempDir Path directory;
    private JPanel root;

    @Test
    void loginCommentsLogoutAndOtherUserLoginPreserveTheVisibilityBoundary() throws Exception {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        users.save(new User("Alice", AccountTestData.PASSWORDS.hash("example-password")));
        users.save(new User("Bob", AccountTestData.PASSWORDS.hash("example-password")));
        Path commentsFile = directory.resolve("comments.json");
        FileCommentDataAccessObject comments = new FileCommentDataAccessObject(commentsFile);
        ui(() -> root = new AccountAppBuilder(users, AccountTestData.PASSWORDS, comments).buildPanel());
        login("Alice");
        write("comments.text", "Alice's private research note.");
        click("comments.add");
        snapshot("workspace-private");
        mode(CommentVisibility.SHARED);
        write("comments.text", "A shared observation for this example paper.");
        click("comments.add");
        click("session.logout");
        ui(() -> {
            assertEquals(0, list().getModel().getSize());
            assertEquals("", ((JTextComponent) find("comments.text")).getText());
            assertFalse(((JButton) find("comments.add")).isEnabled());
        });
        assertNull(users.getCurrentUsername());

        login("Bob");
        ui(() -> assertEquals(0, list().getModel().getSize()));
        mode(CommentVisibility.SHARED);
        ui(() -> {
            assertEquals(1, list().getModel().getSize());
            list().setSelectedIndex(0);
            assertFalse(((JButton) find("comments.edit")).isEnabled());
            assertFalse(((JButton) find("comments.delete")).isEnabled());
        });
        click("comments.new");
        write("comments.text", "Bob's response to the shared observation.");
        click("comments.add");
        snapshot("workspace-shared");
        click("session.logout");

        FileCommentDataAccessObject reloaded = new FileCommentDataAccessObject(commentsFile);
        ui(() -> root = new AccountAppBuilder(users, AccountTestData.PASSWORDS, reloaded).buildPanel());
        login("Alice");
        ui(() -> {
            assertEquals(1, list().getModel().getSize());
            list().setSelectedIndex(0);
            assertEquals("Alice's private research note.", ((JTextComponent) find("comments.text")).getText());
        });
        mode(CommentVisibility.SHARED);
        ui(() -> assertEquals(2, list().getModel().getSize()));
        click("session.logout");
    }

    private void login(String name) throws Exception {
        write("login.username", name);
        write("login.password", "example-password");
        click("login.submit");
        await(() -> find("screen.session").isVisible()
                && ((JButton) find("comments.add")).isEnabled());
    }
    private void mode(CommentVisibility visibility) throws Exception {
        ui(() -> ((JComboBox<?>) find("comments.visibility")).setSelectedItem(visibility));
    }
    private JList<?> list() { return (JList<?>) find("comments.list"); }
    private void write(String name, String text) throws Exception {
        ui(() -> ((JTextComponent) find(name)).setText(text));
    }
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
        fail("The account/comment screen did not update.");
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
            Graphics2D graphics = image.createGraphics();
            root.printAll(graphics);
            graphics.dispose();
        });
        Path folder = Path.of("target", "comment-previews");
        Files.createDirectories(folder);
        ImageIO.write(image, "png", folder.resolve(name + ".png").toFile());
    }
}
