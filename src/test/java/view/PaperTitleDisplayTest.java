package view;

import data_access.InMemoryPaperLibraryDataAccess;
import entity.PaperLibrary;
import interface_adapter.save_paper.SavePaperController;
import interface_adapter.view_saved_papers.*;
import interface_adapter.view_papers_by_gene.*;
import interface_adapter.organize_paper.*;
import use_case.save_paper.*;
import use_case.view_saved_papers.ViewSavedPapersInteractor;
import use_case.view_papers_by_gene.ViewPapersByGeneOutputData;
import use_case.organize_paper.OrganizePaperOutputData;
import org.junit.jupiter.api.Test;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class PaperTitleDisplayTest {
    private static final String URL = "https://example.org/paper";
    private static final String TITLE = "A paper's actual title";

    @Test
    void savingRetainsTitleWithoutChangingUrlIdentityOrDuplicateRules() {
        InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
        int[] successes = {0};
        SavePaperController controller = new SavePaperController(new SavePaperInteractor(libraries,
                new SavePaperOutputBoundary() {
                    public void prepareSuccessView() { successes[0]++; }
                    public void prepareFailView(String message) { }
                }, "user"));
        controller.execute(URL, TITLE);
        PaperLibrary library = libraries.loadLibrary("user");
        assertEquals(List.of(URL), library.getSavedUrls());
        assertEquals(TITLE, library.getPaperTitles().get(URL));
        controller.execute(URL, "Another title");
        assertEquals(1, successes[0]);
        assertEquals(TITLE, library.getPaperTitles().get(URL));
        assertTrue(libraries.loadLibrary("other-user").getPaperTitles().isEmpty());
        library.addGeneTag(URL, "g1");
        assertEquals(List.of("g1"), library.getGeneTags(URL));
        library.removePaper(URL);
        assertTrue(library.getPaperTitles().isEmpty());
        assertTrue(library.getGeneTags(URL).isEmpty());
    }

    @Test
    void allThreeListsDisplayTitleWhileSelectionStillReturnsUrl() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
            PaperLibrary library = new PaperLibrary();
            library.savePaper(URL, TITLE);
            libraries.saveLibrary("user", library);
            ViewSavedPapersViewModel saved = new ViewSavedPapersViewModel();
            ViewSavedPapersView savedView = new ViewSavedPapersView(saved);
            new ViewSavedPapersInteractor(libraries, new ViewSavedPapersPresenter(saved), "user").execute();
            assertTitleAndUrl(savedView, TITLE);

            ViewPapersByGeneViewModel gene = new ViewPapersByGeneViewModel();
            ViewPapersByGeneView geneView = new ViewPapersByGeneView(gene);
            new ViewPapersByGenePresenter(gene).prepareSuccessView(
                    new ViewPapersByGeneOutputData(List.of(URL), library.getPaperTitles()));
            assertTitleAndUrl(geneView, TITLE);
            assertEquals(URL, geneView.getSelectedUrl());

            OrganizePaperViewModel organize = new OrganizePaperViewModel();
            OrganizePaperView organizeView = new OrganizePaperView(organize);
            new OrganizePaperPresenter(organize).prepareLibraryView(new OrganizePaperOutputData(
                    Map.of(URL, List.of()), Map.of(), library.getPaperTitles()));
            assertTitleAndUrl(organizeView, TITLE);

            // Legacy URL-only saves still display and remain selectable.
            new ViewPapersByGenePresenter(gene).prepareSuccessView(
                    new ViewPapersByGeneOutputData(List.of(URL)));
            assertTitleAndUrl(geneView, URL);
        });
    }

    @SuppressWarnings("unchecked")
    private static void assertTitleAndUrl(Container view, String expected) {
        JList<String> list = (JList<String>) findList(view);
        assertNotNull(list);
        list.setSelectedIndex(0);
        assertEquals(URL, list.getSelectedValue());
        Component rendered = list.getCellRenderer().getListCellRendererComponent(list, URL, 0, true, false);
        assertTrue(hasLabel(rendered, expected), "Renderer must show paper title");
    }

    private static JList<?> findList(Container parent) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JList) { return (JList<?>) child; }
            if (child instanceof Container) {
                JList<?> found = findList((Container) child);
                if (found != null) { return found; }
            }
        }
        return null;
    }

    private static boolean hasLabel(Component component, String text) {
        if (component instanceof JLabel && text.equals(((JLabel) component).getText().trim())) { return true; }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                if (hasLabel(child, text)) { return true; }
            }
        }
        return false;
    }
}
