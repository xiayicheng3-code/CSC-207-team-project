package app;

import data_access.FileCommentDataAccessObject;
import data_access.FileGeneGraphCache;
import data_access.FileUserDataAccessObject;
import data_access.GeneDataAccessObject;
import data_access.GeneInteractionDataAccessObject;
import data_access.Pbkdf2PasswordService;
import data_access.TeamGeneGraphDataAccessObject;
import interface_adapter.gene.GeneController;
import interface_adapter.gene.GenePresenter;
import interface_adapter.gene.GeneViewModel;
import use_case.AccountStorageException;
import use_case.comments.CommentStorageException;
import use_case.gene.GeneFactory;
import use_case.gene.GeneInteractor;
import view.GeneManagementView;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/** Connects paper search, comments, gene management, and the graph to the account workspace. */
public final class TeamIntegrationMain {
    private TeamIntegrationMain() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                createWorkspace(
                        Path.of(System.getProperty("csc207.accounts.file", "data/accounts.properties")),
                        Path.of(System.getProperty("csc207.comments.file", "data/comments.json")),
                        Path.of(System.getProperty("csc207.team.graph.cache", "data/team-gene-graphs.json")))
                        .build().setVisible(true);
            }
            catch (AccountStorageException | CommentStorageException exception) {
                JOptionPane.showMessageDialog(null,
                        "Saved accounts or comments could not be opened. Check the files and try again.",
                        "Could not open saved data", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    static AccountAppBuilder createWorkspace(Path accountsFile, Path commentsFile, Path graphCacheFile) {
        Map<String, GeneCollection> collections = new HashMap<>();
        Function<String, GeneCollection> forUser =
                username -> collections.computeIfAbsent(username, key -> new GeneCollection());
        TeamGeneGraphDataAccessObject graph = new TeamGeneGraphDataAccessObject(
                username -> forUser.apply(username).genes.getAllGenes(),
                username -> forUser.apply(username).interactions.getAllInteractions());
        return new AccountAppBuilder(new FileUserDataAccessObject(accountsFile), new Pbkdf2PasswordService(),
                new FileCommentDataAccessObject(commentsFile), graph, new FileGeneGraphCache(graphCacheFile),
                null, SearchPaperApp::createSearchPaperUseCaseView,
                username -> forUser.apply(username).createManagementView());
    }

    /** One pair of in-memory DAOs per account, shared by both gene screens. */
    private static final class GeneCollection {
        private final GeneDataAccessObject genes = new GeneDataAccessObject();
        private final GeneInteractionDataAccessObject interactions = new GeneInteractionDataAccessObject();

        private GeneManagementView createManagementView() {
            GeneViewModel model = new GeneViewModel();
            // The integrated workspace has no saved-paper links to genes yet.
            GeneInteractor interactor = new GeneInteractor(genes, interactions, id -> false,
                    new GeneFactory(), new GenePresenter(model));
            return new GeneManagementView(new GeneController(interactor), model);
        }
    }
}
