package use_case.save_paper;

import app.PersonalLibraryAppBuilder;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Manual demo launching the search and saved papers views to exercise saving and removing papers.
 */
public class SavePaperSearchResultsDemo {
    /**
     * Launches the search-and-library save/remove demo window on the Swing event dispatch thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame application = new PersonalLibraryAppBuilder("demo-user")
                    .addSearchPaperView()
                    .addViewSavedPapersView()
                    .addViewSavedPapersUseCase()
                    .addLibraryRemovalUseCase()
                    .build();
            application.setTitle("Search and My Library — Save / Remove demo");
            application.setSize(1100, 750);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
