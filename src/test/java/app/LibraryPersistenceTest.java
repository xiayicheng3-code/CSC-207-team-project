package app;

import data_access.*;
import entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static app.SwingTestComponents.find;

class LibraryPersistenceTest {
    @TempDir Path directory;
    private static final String URL = "https://example.org/paper?x=1&y=2";
    private static final String TITLE = "论文 title & special\tcharacters";

    @Test
    void realLoginLogoutAccountSwitchAndRestartKeepPapersAndTitles() throws Exception {
        String password = "test-password";
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        String hash = new Pbkdf2PasswordService().hash(password);
        users.save(new User("Alice", hash));
        users.save(new User("Bob", hash));
        FilePaperLibraryDataAccess papers = new FilePaperLibraryDataAccess(directory.resolve("papers"));
        PaperLibrary library = papers.loadLibrary("Alice");
        library.savePaper(URL, TITLE);
        library.addGeneTag(URL, "gene-1");
        papers.saveLibrary("Alice", library);
        JPanel[] root = {null};
        SwingUtilities.invokeAndWait(() -> root[0] = TeamIntegrationMain.createWorkspace(directory).buildPanel());
        login(root[0], "Alice", password);
        assertLibrary(root[0], List.of(URL));
        logout(root[0]);
        login(root[0], "Bob", password);
        assertLibrary(root[0], List.of());
        logout(root[0]);
        login(root[0], "Alice", password);
        assertLibrary(root[0], List.of(URL));
        logout(root[0]);
        // Rebuild the production application and all DAOs, as a fresh process would.
        SwingUtilities.invokeAndWait(() -> root[0] = TeamIntegrationMain.createWorkspace(directory).buildPanel());
        login(root[0], "Alice", password);
        assertLibrary(root[0], List.of(URL));
        PaperLibrary restored = new FilePaperLibraryDataAccess(directory.resolve("papers")).loadLibrary("Alice");
        assertEquals(TITLE, restored.getPaperTitles().get(URL));
        assertEquals(List.of("gene-1"), restored.getGeneTags(URL));
        restored.removePaper(URL);
        papers = new FilePaperLibraryDataAccess(directory.resolve("papers"));
        papers.saveLibrary("Alice", restored);
        assertTrue(new FilePaperLibraryDataAccess(directory.resolve("papers")).loadLibrary("Alice").getSavedUrls().isEmpty());
    }

    @Test
    void legacyPaperAndTagRecordsLoadAndSurviveTitleAwareSave() throws Exception {
        Path path = directory.resolve("papers");
        Files.createDirectories(path);
        Files.writeString(path.resolve("paper-library.txt"), "PAPER\tAlice\told-link\nTAG\tAlice\told-link\tgene-1\n");
        FilePaperLibraryDataAccess dao = new FilePaperLibraryDataAccess(path);
        PaperLibrary library = dao.loadLibrary("Alice");
        assertEquals(List.of("old-link"), library.getSavedUrls());
        assertEquals(List.of("gene-1"), library.getGeneTags("old-link"));
        library.savePaper(URL, TITLE);
        dao.saveLibrary("Alice", library);
        PaperLibrary restored = new FilePaperLibraryDataAccess(path).loadLibrary("Alice");
        assertEquals(List.of("old-link", URL), restored.getSavedUrls());
        assertEquals(List.of("gene-1"), restored.getGeneTags("old-link"));
        assertEquals(TITLE, restored.getPaperTitles().get(URL));
    }

    @Test
    void pdfCopyAndPaperAssociationSurviveRestart() throws Exception {
        FilePaperLibraryDataAccess papers = new FilePaperLibraryDataAccess(directory.resolve("papers"));
        PaperLibrary library = papers.loadLibrary("Alice");
        library.savePaper(URL, TITLE);
        papers.saveLibrary("Alice", library);
        FilePdfLibraryDataAccess pdfs = new FilePdfLibraryDataAccess(directory.resolve("pdfs"), papers);
        Path source = directory.resolve("original.pdf");
        Files.writeString(source, "%PDF-1.4 test content");
        pdfs.storeFile("pdf-1", source.toString());
        PdfLibrary pdfLibrary = pdfs.loadPdfLibrary("Alice");
        pdfLibrary.addPdf(new PdfFile("pdf-1", "Alice", "original.pdf", Files.size(source), LocalDateTime.now()));
        pdfLibrary.attachToPaper(URL, "pdf-1");
        pdfs.savePdfLibrary("Alice", pdfLibrary);
        Files.delete(source);
        FilePdfLibraryDataAccess restored = new FilePdfLibraryDataAccess(directory.resolve("pdfs"),
                new FilePaperLibraryDataAccess(directory.resolve("papers")));
        assertEquals("pdf-1", restored.loadPdfLibrary("Alice").getPdfIdForPaper(URL));
        assertEquals("%PDF-1.4 test content", Files.readString(Path.of(restored.getFilePath("pdf-1"))));
        assertTrue(restored.loadPdfLibrary("Bob").getPdfs().isEmpty());
        assertEquals(TITLE, restored.loadLibrary("Alice").getPaperTitles().get(URL));
    }

    private void login(JPanel root, String username, String password) throws Exception {
        // The screen can change before the previous login worker re-enables its controls.
        long readyDeadline = System.nanoTime() + 20_000_000_000L;
        boolean[] ready = {false};
        while (System.nanoTime() < readyDeadline) {
            SwingUtilities.invokeAndWait(() -> ready[0] = find(root, JButton.class,
                    c -> "login.submit".equals(c.getName())).isEnabled());
            if (ready[0]) { break; }
            Thread.sleep(20);
        }
        assertTrue(ready[0], "Login controls did not become ready");
        SwingUtilities.invokeAndWait(() -> {
            find(root, JTextField.class, c -> "login.username".equals(c.getName())).setText(username);
            find(root, JPasswordField.class, c -> "login.password".equals(c.getName())).setText(password);
            find(root, JButton.class, c -> "login.submit".equals(c.getName())).doClick(0);
        });
        long deadline = System.nanoTime() + 20_000_000_000L;
        boolean[] visible = {false};
        while (System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> visible[0] = find(root, JPanel.class,
                    c -> "screen.session".equals(c.getName())).isVisible());
            if (visible[0]) { return; }
            Thread.sleep(20);
        }
        fail("Login did not complete");
    }

    private void logout(JPanel root) throws Exception {
        SwingUtilities.invokeAndWait(() -> find(root, JButton.class,
                c -> "session.logout".equals(c.getName())).doClick(0));
    }

    private void assertLibrary(JPanel root, List<String> expected) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            view.ViewSavedPapersView saved = find(root, view.ViewSavedPapersView.class, c -> true);
            JList<?> list = find(saved, JList.class, c -> true);
            assertEquals(expected.size(), list.getModel().getSize());
            for (int i = 0; i < expected.size(); i++) { assertEquals(expected.get(i), list.getModel().getElementAt(i)); }
        });
    }
}
